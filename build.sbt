ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.4"

lazy val root = (project in file("."))
  .settings(
    name := "OOP_Final_Assignment",

    // Use JavaFX 21.0.2 to match JDK 21
    libraryDependencies ++= {
      val osArch = System.getProperty("os.arch") match {
        case "aarch64" | "arm64" => "mac-aarch64"
        case _                   => "mac" // Defaults to x86_64
      }

      val osName = System.getProperty("os.name") match {
        case n if n.startsWith("Mac")     => osArch
        case n if n.startsWith("Linux")   => "linux"
        case n if n.startsWith("Windows") => "win"
        case _ => throw new Exception("Unknown platform!")
      }

      // Use JavaFX 21.0.2 to be compatible with JDK 21
      Seq("base", "controls", "fxml", "graphics", "media", "swing", "web")
        .map(m => "org.openjfx" % s"javafx-$m" % "21.0.4" classifier osName)
    },

    // ScalaFX version compatible with JavaFX 21
    libraryDependencies ++= Seq (
      "org.scalafx" %% "scalafx" % "21.0.0-R32",
      "org.scalikejdbc" %% "scalikejdbc" % "4.3.0",
      "com.h2database" % "h2" % "2.2.224",
      "org.apache.derby" % "derby" % "10.17.1.0",
      "org.apache.derby" % "derbytools" % "10.17.1.0"
    ))


//enable for sbt-assembly
//assembly / assemblyMergeStrategy := {
//  case PathList("META-INF", xs @ _*) => MergeStrategy.discard // Discard all META-INF files
//  case PathList("reference.conf")    => MergeStrategy.concat  // Concatenate config files
//  case PathList(ps @ _*) if ps.last.endsWith(".class") => MergeStrategy.first // Take the first class file
//  case _ => MergeStrategy.first // Apply first strategy to any other file
//}
