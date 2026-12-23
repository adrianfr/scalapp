val scala213 = "2.13.18"
val scala3 = "3.10.1"

lazy val root = (project in file("."))
  .settings(
    name := "scala-pp",
    organization := "af",
    version := "2.0",
    startYear := Some(2015),
    scalaVersion := scala3,
    crossScalaVersions := Seq(scala213, scala3),
    scalacOptions ++= Seq("-deprecation", "-feature", "-unchecked"),
    libraryDependencies ++= Seq(
      "junit" % "junit" % "4.13.2" % Test,
      "com.github.sbt" % "junit-interface" % "0.13.3" % Test
    )
  )
