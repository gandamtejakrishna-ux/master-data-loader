package generator

import java.io.{BufferedWriter, File, FileWriter}
import scala.util.Random
import com.typesafe.config.ConfigFactory

object DataGenerator {

  private val config = ConfigFactory.load()
  private val outputDir = config.getString("output.data_dir")

  def main(args: Array[String]): Unit = {

    val numCustomers = if (args.nonEmpty) args(0).toInt else 1000
    val maxHouseholds = if (args.length > 1) args(1).toInt else 2

    println(s"Generating sample data: $numCustomers customers, up to $maxHouseholds households each...")
    new File(outputDir).mkdirs()

    generateCustomers(numCustomers)
    generateBillingPlans()
    generateHouseholds(numCustomers, maxHouseholds)

    println(s"Sample data generated in folder: $outputDir")
  }

  def generateCustomers(n: Int): Unit = {
    val file = new File(s"$outputDir/customer.csv")
    val writer = new BufferedWriter(new FileWriter(file))

    writer.write("customer_id,name,email,phone,created_at\n")

    for (id <- 1 to n) {
      val name = s"Customer_$id"
      val email = s"customer$id@example.com"
      val phone = s"9${Random.nextInt(999999999)}"
      val created = "2025-01-01"

      writer.write(s"$id,$name,$email,$phone,$created\n")
    }
    writer.close()
  }

  def generateBillingPlans(): Unit = {
    val file = new File(s"$outputDir/billing_plan.csv")
    val writer = new BufferedWriter(new FileWriter(file))

    writer.write("plan_id,plan_name,rate_per_kwh,fixed_charge,tax_percent,effective_from\n")

    writer.write("1,Residential Standard,6.0,120,18,2025-01-01\n")
    writer.write("2,Commercial Plan A,8.5,350,18,2025-01-01\n")
    writer.write("3,Industrial High Load,12.0,500,18,2025-01-01\n")

    writer.close()
  }

  def generateHouseholds(numCustomers: Int, maxPerCust: Int): Unit = {
    val file = new File(s"$outputDir/household.csv")
    val writer = new BufferedWriter(new FileWriter(file))

    writer.write("household_id,customer_id,address,district,state,pincode,meter_id,billing_plan_id,created_at\n")

    var householdId = 1
    val rnd = new Random()

    for (cust <- 1 to numCustomers) {
      val households = rnd.nextInt(maxPerCust) + 1

      for (_ <- 1 to households) {
        val address = s"${rnd.nextInt(200)} MG Road"
        val district = s"District_${rnd.nextInt(20)}"
        val state = "Karnataka"
        val pincode = 560000 + rnd.nextInt(999)
        val meter = f"MTR-$householdId%06d"
        val billingPlanId = rnd.nextInt(3) + 1   // Random plan 1, 2 or 3
        val created = "2025-01-01"


        writer.write(
          s"$householdId,$cust,$address,$district,$state,$pincode,$meter,$billingPlanId,$created\n"
        )

        householdId += 1
      }
    }

    writer.close()
  }
}
