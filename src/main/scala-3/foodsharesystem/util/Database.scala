package foodsharesystem.util

import scalikejdbc.*
import java.sql.SQLException

object Database {
  val derbyDriverClassName = "org.apache.derby.jdbc.EmbeddedDriver"
  val DBUrl = "jdbc:derby:foodsharesystem;create=true"

  // Load Derby driver
  Class.forName(derbyDriverClassName)

  // Set up connection pool
  ConnectionPool.singleton(DBUrl, "me", "mine")

  // Provide implicit session globally
  given AutoSession = AutoSession

  def init(): Unit = {

  //function to drop and create tables
//    dropTableIfExists("cart_items")
//    dropTableIfExists("food_items")
//    dropTableIfExists("users")

    createUsersTable()
    createFoodItemsTable()
    createCartItemsTable()
  }

  //Helper function to drop table if exists
  private def dropTableIfExists(tableName: String): Unit =
    try
      DB.autoCommit { implicit session =>
        SQL(s"DROP TABLE $tableName").execute.apply()
        println(s"Table '$tableName' dropped successfully.")
      }
    catch
      case e: java.sql.SQLException if e.getSQLState == "42Y55" || e.getSQLState == "X0Y32" =>
        println(s"Table '$tableName' does not exist. Skipping drop.")
      case e: java.sql.SQLException =>
        println(s"Failed to drop table '$tableName': ${e.getMessage}")
        throw e

  //User table
  private def createUsersTable(): Unit = {
    try {
      DB.autoCommit { implicit session =>
        sql"""
          CREATE TABLE users (
            id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1) PRIMARY KEY,
            username VARCHAR(64) NOT NULL,
            email VARCHAR(64) NOT NULL UNIQUE,
            password VARCHAR(128) NOT NULL
          )
        """.execute.apply()
        println("Table 'users' created successfully.")
      }
    } catch {
      case e: SQLException if e.getSQLState == "X0Y32" =>
        println("Table 'users' already exists. Skipping creation.")
      case e: SQLException => throw e
    }
  }

  //Food Items table
  private def createFoodItemsTable(): Unit = {
    try {
      DB.autoCommit { implicit session =>
        sql"""
          CREATE TABLE food_items (
          id INTEGER NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1) PRIMARY KEY,
          name VARCHAR(100),
          category VARCHAR(100),
          price DOUBLE,
          manufacturedDate DATE,
          expiredDate DATE,
          quantity INT,
          description VARCHAR(1000),
          nutrition VARCHAR(1000)
        )
        """.execute.apply()
        println("Table 'food_items' created successfully.")
      }
    } catch {
      case e: SQLException if e.getSQLState == "X0Y32" =>
        println("Table 'food_items' already exists. Skipping creation.")
      case e: SQLException => throw e
    }
  }

  //Cart Items table
  private def createCartItemsTable(): Unit = {
    try {
      DB.autoCommit { implicit session =>
        sql"""
          CREATE TABLE cart_items (
            id INT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1) PRIMARY KEY,
            food_id INT NOT NULL,
            quantity INT NOT NULL,
            name VARCHAR(100),
            category VARCHAR(100),
            price DOUBLE,
            CONSTRAINT fk_cart_food FOREIGN KEY (food_id)
              REFERENCES food_items(id)
              ON DELETE CASCADE
          )
        """.execute.apply()

        println("Table 'cart_items' created successfully.")
      }
    } catch {
      case e: SQLException if e.getSQLState == "X0Y32" =>
        println("Table 'cart_items' already exists. Skipping creation.")
      case e: SQLException => throw e
    }
  }
}