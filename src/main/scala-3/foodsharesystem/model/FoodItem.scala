package foodsharesystem.model

import scalikejdbc.*
import java.time.LocalDate

case class FoodItem(
                     id: Option[Long] = None,
                     name: String,
                     category: String,
                     price: Double,
                     description: String,
                     expiredDate: LocalDate,
                     manufacturedDate: LocalDate,
                     nutrition: String,
                     quantity: Int
                   )

object FoodItem extends SQLSyntaxSupport[FoodItem] {
  override val tableName = "food_items"
  override val columns = Seq(
    "ID", "NAME", "CATEGORY", "PRICE", "DESCRIPTION",
    "EXPIREDDATE", "MANUFACTUREDDATE", "NUTRITION", "QUANTITY"
  )

  def apply(rs: WrappedResultSet): FoodItem = FoodItem(
    id = rs.longOpt("ID"),
    name = rs.string("NAME"),
    category = rs.string("CATEGORY"),
    price = rs.double("PRICE"),
    description = rs.string("DESCRIPTION"),
    expiredDate = rs.localDate("EXPIREDDATE"),
    manufacturedDate = rs.localDate("MANUFACTUREDDATE"),
    nutrition = rs.string("NUTRITION"),
    quantity = rs.int("QUANTITY")
  )

  // Save food item into food_items table
  def save(item: FoodItem)(using session: DBSession = AutoSession): FoodItem = {
    val id =
      sql"""
      INSERT INTO food_items
      (NAME, CATEGORY, PRICE, DESCRIPTION, EXPIREDDATE, MANUFACTUREDDATE, NUTRITION, QUANTITY)
      VALUES (${item.name}, ${item.category}, ${item.price}, ${item.description},
              ${item.expiredDate}, ${item.manufacturedDate}, ${item.nutrition}, ${item.quantity})
    """
        .updateAndReturnGeneratedKey
        .apply()
    item.copy(id = Some(id))
  }

  //Function to update Food Item info in the database
  def update(item: FoodItem)(using session: DBSession = AutoSession): Option[FoodItem] =
    item.id match {
      case Some(idValue) =>
        val rows =
          sql"""
          UPDATE food_items SET
            NAME = ${item.name}, CATEGORY = ${item.category}, PRICE = ${item.price},
            DESCRIPTION = ${item.description}, EXPIREDDATE = ${item.expiredDate},
            MANUFACTUREDDATE = ${item.manufacturedDate}, NUTRITION = ${item.nutrition},
            QUANTITY = ${item.quantity}
          WHERE ID = $idValue
        """
            .update
            .apply()
        if rows > 0 then
          findById(idValue)
        else None
      case None => None
    }

  //Function to delete a food item from the database
  def delete(id: Long)(using session: DBSession = AutoSession): Boolean =
    sql"DELETE FROM food_items WHERE ID = $id".update.apply() > 0

  //find ALL food items by category
  def findAll(category: String)(using session: DBSession = AutoSession): List[FoodItem] =
    sql"SELECT * FROM food_items WHERE CATEGORY = $category".map(apply).list.apply()

  //find food item by name
  def findByName(name: String)(using session: DBSession = AutoSession): List[FoodItem] =
    sql"SELECT * FROM food_items WHERE NAME = $name".map(apply).list.apply()

  //find all food items
  def findAllItems()(using session: DBSession = AutoSession): List[FoodItem] =
    sql"SELECT * FROM food_items".map(apply).list.apply()

  //find food item by id
  def findById(id: Long)(using session: DBSession = AutoSession): Option[FoodItem] =
    sql"SELECT * FROM food_items WHERE ID = $id".map(apply).single.apply()

  //check if food item exists
  def isExist(name: String)(using session: DBSession = AutoSession): Boolean =
    sql"SELECT 1 FROM food_items WHERE NAME = $name LIMIT 1"
      .map(_ => 1).single.apply().isDefined

}
