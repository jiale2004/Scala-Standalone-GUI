package foodsharesystem.view

import javafx.animation.{Animation, FadeTransition, KeyFrame, KeyValue, Timeline}
import javafx.fxml.FXML
import javafx.scene.control.{Button, Label}
import javafx.util.Duration
import javafx.fxml.FXMLLoader
import javafx.scene.{Parent, Scene}
import javafx.stage.Stage
import javafx.event.{ActionEvent, Event}
import javafx.scene.layout.AnchorPane
import javafx.scene.shape.Rectangle
import scalafx.scene.control.Alert.AlertType


@FXML class MainViewController :

  //UI elements
  @FXML private var sloganLabel1: Label = _
  @FXML private var sloganLabel2: Label = _
  @FXML private var sloganLabel3: Label = _
  @FXML private var sloganLabel4: Label = _
  @FXML private var main_BGPane: AnchorPane = _
  @FXML private var main_title: Label = _
  @FXML private var getStarted: Button = _


  //Switch screen function
  @FXML
  def switchScreen(stage: Stage, fxmlPath: String, title: String = "Food Share System"): FXMLLoader =
    val loader = new FXMLLoader(getClass.getResource(fxmlPath))
    val root = loader.load[Parent]()
    val fade = new FadeTransition(Duration.millis(500), root)  //Fade in animation
    fade.setFromValue(0.0)
    fade.setToValue(1.0)
    fade.play()

    stage.setScene(new Scene(root))
    stage.setTitle(title)
    stage.show()

    loader


  //Get stage from event function
  @FXML
  def getStageFromEvent(event: Event): Stage =
    event.getSource
      .asInstanceOf[javafx.scene.Node]
      .getScene
      .getWindow
      .asInstanceOf[Stage]

  //Navigate to login screen function
  @FXML
  def goToLogin(event: ActionEvent): Unit =
    val stage = getStageFromEvent(event)
    switchScreen(stage, "/foodsharesystem/view/Login.fxml", "Login")


  //Rounded corner function
  def clipWithRoundedCorners(node: AnchorPane, radius: Double): Unit =
    val clip = new Rectangle()
    clip.widthProperty().bind(node.widthProperty())
    clip.heightProperty().bind(node.heightProperty())
    clip.setArcWidth(radius * 2)
    clip.setArcHeight(radius * 2)
    node.setClip(clip)
  
  //Sliding animation function
  def slidingAnimation(label: Label, fromX: Double, toX: Double, durationSecs: Double): Timeline =
    val timeline = new Timeline(
      new KeyFrame(Duration.ZERO, new KeyValue(label.layoutXProperty(), fromX)),
      new KeyFrame(Duration.seconds(durationSecs), new KeyValue(label.layoutXProperty(), toX))
    )
    timeline.setCycleCount(Animation.INDEFINITE)
    timeline.setAutoReverse(true)
    timeline


  //Alert function
  def showAlert(msg: String, alertType: AlertType): Unit =
    val alert = new scalafx.scene.control.Alert(alertType)
    alert.setContentText(msg)
    alert.showAndWait()

  @FXML
  def initialize(): Unit = 
    //Initialize slogan position 
    sloganLabel1.setLayoutX(-800.0)
    sloganLabel2.setLayoutX(-300.0)
    sloganLabel3.setLayoutX(-800.0)
    sloganLabel4.setLayoutX(-300.0)

    //Initialize sliding animation
    val animation1 = slidingAnimation(sloganLabel1, -400, 100, 10)
    val animation2 = slidingAnimation(sloganLabel2, 100, -400, 10)
    val animation3 = slidingAnimation(sloganLabel3, -400, 100, 10)
    val animation4 = slidingAnimation(sloganLabel4, 100, -400, 10)

    animation1.play()
    animation2.play()
    animation3.play()
    animation4.play()
    
    //Initialize rounded corner
    clipWithRoundedCorners(main_BGPane, 10)
  





