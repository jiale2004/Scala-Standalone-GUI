package foodsharesystem.view

import foodsharesystem.MainApp.stage
import javafx.fxml.FXML
import javafx.scene.image.ImageView
import javafx.scene.control.{Button, Label, ScrollPane, ToolBar}
import javafx.scene.layout.AnchorPane
import javafx.event.ActionEvent
import javafx.scene.input.MouseEvent


//Extends MainViewController to inherit helpers function
class DashboardController extends MainViewController :
  
  //UI elements
  @FXML private var sloganPane: AnchorPane = _
  @FXML private var dashboard_BGPane: AnchorPane = _
  @FXML private var toolBar: ToolBar =_
  @FXML private var cart: Button = _
  @FXML private var dashboard_logout: Button = _
  @FXML private var scrollPane: ScrollPane = _
  @FXML private var info: Button = _
  @FXML private var logOut: ImageView = _
  
  //Displays
  @FXML private var display1: AnchorPane = _
  @FXML private var display2: AnchorPane = _
  @FXML private var display3: AnchorPane = _
  @FXML private var display4: AnchorPane = _
  @FXML private var display5: AnchorPane = _
  @FXML private var display6: AnchorPane = _

  //Displays label
  @FXML private var display1_label: Label = _
  @FXML private var display2_label: Label = _
  @FXML private var display3_label: Label = _
  @FXML private var display4_label: Label = _
  @FXML private var display5_label: Label = _
  @FXML private var display6_label: Label = _

  //Navigation
  @FXML private var best_seller: Label = _
  @FXML private var view_More: Label = _

  //Navigation functions
  @FXML
  def switchToBestSeller(event: ActionEvent): Unit = 
    switchScreen(stage, "/foodsharesystem/view/BestSeller.fxml", "Best Seller")

  @FXML
  def switchToViewMoreFood(event: MouseEvent): Unit = 
    switchScreen(stage, "/foodsharesystem/view/MainInterface.fxml", "Food List")
  
  @FXML
  def switchToCart (event: ActionEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/Cart.fxml", "Cart")

  @FXML
  def logOut(event: ActionEvent): Unit = 
    switchScreen(stage, "/foodsharesystem/view/Login.fxml", "Login")

  //main function to get the stage from the event
  @FXML
  override def initialize(): Unit =
    println("Dashboard loaded successfully!")

    //display 1-6 with rounded corners
    clipWithRoundedCorners(display1, 10)
    clipWithRoundedCorners(display2, 10)
    clipWithRoundedCorners(display3, 10)
    clipWithRoundedCorners(display4, 10)
    clipWithRoundedCorners(display5, 10)
    clipWithRoundedCorners(display6, 10)
