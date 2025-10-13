package foodsharesystem.model

import scalikejdbc.*

case class User(
             username: String,
             email: String,
             password: String)

object User:
    def register(user: User): Boolean = {
      try {
        DB.autoCommit { implicit session =>
          sql"""
            INSERT INTO users (username, email, password)
            VALUES (${user.username}, ${user.email}, ${user.password})
          """.update.apply()
        }
        true
      } catch {
        case e: Exception =>
          println(s"[Register] Failed: ${e.getMessage}")
          false
      }
    }

    def validateLogin(username: String, password: String): Boolean = {
      DB.readOnly { implicit session =>
        sql"""
          SELECT * FROM users WHERE username = $username AND password = $password
        """.map(rs => rs.string("username")).single.apply().isDefined
      }
    }
  
