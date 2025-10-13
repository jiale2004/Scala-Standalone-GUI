package foodsharesystem.view

import scalikejdbc.*
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, PasswordField, TextField}
import javafx.scene.layout.{AnchorPane, VBox}
import foodsharesystem.util.Validation
import javafx.scene.image.ImageView

//extends MainViewController and validation trait to inherit helper function
class ResetPasswordController extends MainViewController with Validation:

  //UI elements
  @FXML private var reset_Icon: ImageView = _
  @FXML private var reset_Pane: VBox = _
  @FXML private var emailField: TextField = _
  @FXML private var new_passwordField: PasswordField = _
  @FXML private var confirm_passwordField: PasswordField = _
  @FXML private var resetPasswordButton: Button = _
  @FXML private var backToLogin: Button = _
  @FXML private var statusLabel: Label = _

  @FXML private var emailNotFoundMessage: AnchorPane = _
  @FXML private var fillAllFields: AnchorPane = _
  @FXML private var invalidEmail: AnchorPane = _
  @FXML private var invalidPassword: AnchorPane = _
  @FXML private var passwordsDoNotMatch: AnchorPane = _
  @FXML private var success: AnchorPane = _

  @FXML private var close_emailNotFoundMessage: Button = _
  @FXML private var close_fillAllFieldsButton: Button = _
  @FXML private var close_invalidEmailButton: Button = _
  @FXML private var close_invalidPasswordButton: Button = _
  @FXML private var close_passwordsDoNotMatchButton: Button = _
  @FXML private var close_successButton: Button = _


  def close_emailNotFound(event: ActionEvent): Unit =
    emailNotFoundMessage.setVisible(false)

  def close_fillAllFields(event: ActionEvent): Unit =
    fillAllFields.setVisible(false)

  def close_invalidEmail(event: ActionEvent): Unit =
    invalidEmail.setVisible(false)

  def close_invalidPassword(event: ActionEvent): Unit =
    invalidPassword.setVisible(false)

  def close_passwordsDoNotMatch(event: ActionEvent): Unit =
    passwordsDoNotMatch.setVisible(false)

  def close_success(event: ActionEvent): Unit =
    success.setVisible(false)

  @FXML
  def handleResetPassword(event: ActionEvent): Unit =
    val email = emailField.getText.trim
    val newPassword = new_passwordField.getText.trim
    val confirmPassword = confirm_passwordField.getText.trim

    if email.isEmpty || newPassword.isEmpty || confirmPassword.isEmpty then {
      fillAllFields.setVisible(true)
      return
    }
    //check if email is valid
    if !email.contains("@") then {
      invalidEmail.setVisible(true)
      return
    }
    //check if password is valid
    if !validPassword(newPassword) then {
      invalidPassword.setVisible(true)
      return
    }
    //check if password and confirm the password match
    if newPassword != confirmPassword then {
      passwordsDoNotMatch.setVisible(true)
      return
    }
    try
      DB.localTx { implicit tx =>
        if !userExists(email) then {
          emailNotFoundMessage.setVisible(true)
        } else
          resetUserPassword(email, newPassword)
          success.setVisible(true)
      }

  //Navigate to login page if reset password is successful
  @FXML
  def backToLogin (event: ActionEvent): Unit =
    val stage = getStageFromEvent(event)
    switchScreen(stage, "/foodsharesystem/view/Login.fxml", "Login")


  override def initialize(): Unit =
    //Initialize status pane
    emailNotFoundMessage.setVisible(false)
    fillAllFields.setVisible(false)
    invalidEmail.setVisible(false)
    invalidPassword.setVisible(false)
    passwordsDoNotMatch.setVisible(false)
    success.setVisible(false)


