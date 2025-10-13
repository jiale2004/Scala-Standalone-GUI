package foodsharesystem.util

import scalikejdbc.*

/**
 * A trait that defines validation methods for the application.
 */
trait Validation:

  /**Validates that the email string is in a valid format.
   */
  def validEmail(email: String): Boolean =
    val EmailRegex = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$".r
    EmailRegex.matches(email)

  /**Validates that the password string is in a valid format.
  *The password must be at least 8 characters long,
  * contain at least one digit and one letter.
  */
  def validPassword(password: String): Boolean =
    password.length >= 8 &&
      password.exists(_.isDigit) &&
      password.exists(_.isLetter)

  /**Counts how many users with the given email address exist in the database.
   */
  def userCount(email: String)(using session: DBSession): Int =
    sql"SELECT COUNT(*) FROM users WHERE email = $email"
      .map(_.int(1))
      .single
      .apply()
      .getOrElse(0)

  /**Checks if a user with the given email address exists in the database.*/
  def userExists(email: String): Boolean =
    DB.readOnly { implicit session => //Uses DB.readOnly to ensure only run read-only queries
      userCount(email) > 0}

  /**Resets user's password 
  Update in the database the password of the user with the given email address.*/
  def resetUserPassword(email: String, newPassword: String)(using tx: DBSession): Boolean =
    sql"UPDATE users SET password = $newPassword WHERE email = $email"
      .update
      .apply() > 0

  
  
  





