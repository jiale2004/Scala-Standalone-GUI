package foodsharesystem.view

import foodsharesystem.MainApp.stage
import foodsharesystem.model.User
import foodsharesystem.util.Validation
import javafx.animation.FadeTransition
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{Button, PasswordField, TextField}
import javafx.scene.layout.{AnchorPane, HBox}
import javafx.util.Duration
import scalafx.scene.control.Alert.AlertType

//extends MainViewController to inherit helpers function
class LoginController extends MainViewController with Validation:

  // Login fields
  @FXML private var loginUsername: TextField = _
  @FXML private var loginPassword: PasswordField = _
  @FXML private var loginButton: Button = _
  @FXML private var switchToRegister: Button = _
  @FXML private var forgotPassword: Button = _

  // Register fields
  @FXML private var registerUsername: TextField = _
  @FXML private var registerEmail: TextField = _
  @FXML private var registerPassword: PasswordField = _
  @FXML private var registerButton: Button = _
  @FXML private var switchToLogin: Button = _

  // Status panes
  @FXML private var succeed_registerStatus: AnchorPane = _
  @FXML private var loginFromSuccessRegister: Button = _

  @FXML private var failed_loginStatus: AnchorPane = _
  @FXML private var close_loginStatus: Button = _

  // Layers
  @FXML private var loginLayer: HBox = _
  @FXML private var registerLayer: HBox = _

  //function to switch between login and register layer
  def switchLayer(showRegister: Boolean): Unit =
    val (fadeInNode, fadeOutNode) =
      if (showRegister) (registerLayer, loginLayer)
      else (loginLayer, registerLayer)

    // Prepare fade in
    fadeInNode.setVisible(true)
    val fadeIn = new FadeTransition(Duration.seconds(0.3), fadeInNode)
    fadeIn.setFromValue(0.0)
    fadeIn.setToValue(1.0)

    // Prepare fade out
    val fadeOut = new FadeTransition(Duration.seconds(0.3), fadeOutNode)
    fadeOut.setFromValue(1.0)
    fadeOut.setToValue(0.0)
    fadeOut.setOnFinished(_ => fadeOutNode.setVisible(false))

    fadeOut.play()
    fadeIn.play()

  @FXML
  //function to handle login
  def handleLogin(event: ActionEvent): Unit =
    val username = loginUsername.getText.trim
    val password = loginPassword.getText.trim

    if (User.validateLogin(username, password)) then {
      //Navigate to dashboard
      switchScreen(stage, "/foodsharesystem/view/Dashboard.fxml", "Dashboard")
    } else {
      failed_loginStatus.setVisible(true)
    }

  //function to handle register
  def handleRegister(event: ActionEvent): Unit =
    val username = registerUsername.getText.trim //use trim to remove extra spaces
    val email = registerEmail.getText.trim
    val password = registerPassword.getText.trim

    //check if username, email, and password are empty
    if username.isEmpty || email.isEmpty || password.isEmpty then
      showAlert("Please fill in all the fields", AlertType.Warning)  //show alert if one of the fields is empty
    else if !validEmail(email) then
      showAlert("Invalid email format", AlertType.Warning)
    else if !validPassword(password) then
      showAlert("Password must be at least 8 characters with letters and numbers", AlertType.Warning)
    else
      val success = User.register(User(username, email, password))
        if success then
          succeed_registerStatus.setVisible(true)
          succeed_registerStatus.setOpacity(1.0)
        else
          showAlert("Registration failed. Try again later.", AlertType.Warning)

  //=======Navigation functions=========
  @FXML
  //function to handle forgot password
  def goToForgotPassword(event: ActionEvent): Unit = {
    switchScreen(stage, "/foodsharesystem/view/ForgotPassword.fxml", "Reset Password")
  }
  //function to close status pane
  def closeRegisterStatus(): Unit =
    succeed_registerStatus.setVisible(false)

  //function to close status pane
  def closeLoginStatus(): Unit =
    failed_loginStatus.setVisible(false)

  //function to go back to login page after register success
  def loginFromSuccessRegister(event: ActionEvent): Unit =
    switchLayer(showRegister = false)

  //function to go back to login page after register success
  @FXML
  def switchToLogin(event: ActionEvent): Unit =
    switchLayer(showRegister = false)



  @FXML
  override def initialize(): Unit =
    // Initial state: show login layer only
    loginLayer.setVisible(true)
    loginLayer.setOpacity(1.0)
    registerLayer.setVisible(false)
    registerLayer.setOpacity(0.0)

    succeed_registerStatus.setVisible(false)
//    succeed_registerStatus.setOpacity(1.0)
    failed_loginStatus.setVisible(false)
    
    // Button to switch between login and register layer
    switchToRegister.setOnAction(_ => switchLayer(showRegister = true))
    switchToLogin.setOnAction(_ => switchLayer(showRegister = false))

    // Close buttons
    close_loginStatus.setOnAction(_ => closeLoginStatus())

    // After register success: go back to login
    loginFromSuccessRegister.setOnAction(_ =>
      succeed_registerStatus.setVisible(false)
      switchLayer(showRegister = false))


