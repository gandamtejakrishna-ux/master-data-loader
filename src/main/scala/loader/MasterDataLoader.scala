package loader

import org.apache.spark.sql.{SparkSession, DataFrame}
import com.typesafe.config.ConfigFactory
import java.sql.DriverManager

object MasterDataLoader {

  private val config = ConfigFactory.load()

  def main(args: Array[String]): Unit = {

    val spark = SparkSession.builder()
      .appName("MasterDataLoader")
      .master("local[*]")
      .getOrCreate()

    val mysqlUrl  = config.getString("mysql.url")
    val mysqlUser = config.getString("mysql.user")
    val mysqlPass = config.getString("mysql.password")
    val basePath  = config.getString("output.data_dir")

    val truncateEnabled = config.getBoolean("truncate.enabled")

    if (truncateEnabled) {
      println("⚠ Truncate mode enabled → Clearing all master tables safely...")
      truncateTables(mysqlUrl, mysqlUser, mysqlPass)
    }

    // Load master tables
    println("➡ Loading Customers...")
    loadCsv(spark, s"$basePath/customer.csv", "customer", mysqlUrl, mysqlUser, mysqlPass)

    println("➡ Loading Billing Plans...")
    loadCsv(spark, s"$basePath/billing_plan.csv", "billing_plan", mysqlUrl, mysqlUser, mysqlPass)

    println("➡ Loading Households...")
    loadCsv(spark, s"$basePath/household.csv", "household", mysqlUrl, mysqlUser, mysqlPass)

    println("🎉 Master data load completed!")
    spark.stop()
  }

  // ----------------------------------------------------
  // SAFE TRUNCATE (DISABLE FK → TRUNCATE → ENABLE FK)
  // ----------------------------------------------------
  def truncateTables(url: String, user: String, pass: String): Unit = {
    val conn = DriverManager.getConnection(url, user, pass)
    val stmt = conn.createStatement()

    try {
      stmt.execute("SET FOREIGN_KEY_CHECKS = 0")

      stmt.execute("TRUNCATE TABLE household")
      stmt.execute("TRUNCATE TABLE billing_plan")
      stmt.execute("TRUNCATE TABLE customer")

      stmt.execute("SET FOREIGN_KEY_CHECKS = 1")

      println("✔ All tables truncated successfully.")

    } finally {
      stmt.close()
      conn.close()
    }
  }

  // ----------------------------------------------------
  // CSV Loader
  // ----------------------------------------------------
  def loadCsv(spark: SparkSession, path: String, table: String,
              url: String, user: String, pass: String): Unit = {

    val df = spark.read
      .option("header", "true")
      .option("inferSchema", "true")
      .csv(path)

    df.write
      .format("jdbc")
      .option("url", url)
      .option("dbtable", table)
      .option("user", user)
      .option("password", pass)
      .option("driver", "com.mysql.cj.jdbc.Driver")
      .option("batchsize", "50000")
      .option("numPartitions", "4")
      .option("rewriteBatchedStatements", "true")
      .mode("append")
      .save()
  }
}
