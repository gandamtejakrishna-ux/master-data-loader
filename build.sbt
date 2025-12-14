name := "master-data-loader"
version := "1.0.0"

ThisBuild / scalaVersion := "2.12.17"

lazy val sparkVersion = "3.2.1"

libraryDependencies ++= Seq(
  // Spark Core
  "org.apache.spark" %% "spark-core" % sparkVersion,
  "org.apache.spark" %% "spark-sql"  % sparkVersion,

  // MySQL JDBC
  "mysql" % "mysql-connector-java" % "8.0.33",

  // Typesafe Config for application.conf
  "com.typesafe" % "config" % "1.4.3"
)

