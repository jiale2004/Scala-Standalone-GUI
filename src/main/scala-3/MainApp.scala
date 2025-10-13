package foodsharesystem

import foodsharesystem.util.Database
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.Includes.*
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene
import javafx.scene.image.Image

object MainApp extends JFXApp3 {
  override def start(): Unit =
    // Initialize the database
    Database.init()

    // Load the FXML file
    val resource = getClass.getResource("/foodsharesystem/view/MainView.fxml")
    val loader = new FXMLLoader(resource)
    val rootPane: Parent = loader.load()

    // Use the built-in PrimaryStage from JFXApp3
    stage = new JFXApp3.PrimaryStage {
      title = "ShareBites"
      icons += new Image(getClass.getResource("/images/Food_Icon.png").toExternalForm)
      scene = new Scene {
        root = rootPane
      }
    }
  }
