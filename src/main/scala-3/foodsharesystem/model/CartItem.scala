package foodsharesystem.model

import scalikejdbc.*

case class CartItem(
                     id: Option[Long] = None,
                     foodId: Long,
                     quantity: Int,
                     name: String = "",
                     category: String = "",
                     price: Double = 0.0
                   ) {
  def totalPrice: Double = price * quantity
}

object CartItem extends SQLSyntaxSupport[CartItem] {
  override val tableName = "cart_items"
  override val columns = Seq("ID", "FOOD_ID", "QUANTITY", "NAME", "CATEGORY", "PRICE")

  def apply(rs: WrappedResultSet): CartItem = CartItem(
    id = rs.longOpt("ID"),
    foodId = rs.long("FOOD_ID"),
    quantity = rs.int("QUANTITY"),
    name = rs.string("NAME"),
    category = rs.string("CATEGORY"),
    price = rs.double("PRICE")
  )

  //function to find an item in the cart using id
  def findById(id: Long)(using session: DBSession = AutoSession): Option[CartItem] =
    sql"SELECT * FROM cart_items WHERE ID = $id"
      .map(apply).single.apply()

  //function to delete an item from the cart using id
  def delete(id: Long)(using session: DBSession = AutoSession): Boolean =
    sql"DELETE FROM cart_items WHERE id = $id"
      .update
      .apply() > 0

  // Save item into cart
  def save(cart: CartItem)(using session: DBSession = AutoSession): Long =
    sql"""
    INSERT INTO cart_items (food_id, quantity, name, category, price)
    VALUES (${cart.foodId}, ${cart.quantity}, ${cart.name}, ${cart.category}, ${cart.price})
    """.updateAndReturnGeneratedKey.apply()

  // Update cart quantity  if there is already existing item in cart
  // for incrementing when pressing Add to Cart again.
  def updateCartQuantity(foodId: Long, addedQuantity: Int)(using session: DBSession = AutoSession): Int =
    sql"""
      UPDATE cart_items
      SET quantity = quantity + $addedQuantity
      WHERE food_id = $foodId
    """.update.apply()

  //Function to update quantity of an item in the cart (using edit button)
  //for manual edits in the cart (user changes quantity directly)
  def editQuantity(id: Long, newQuantity: Int)(using session: DBSession = AutoSession): Int =
    sql"UPDATE cart_items SET quantity = $newQuantity WHERE id = $id".update.apply()

  //function to find an item in the cart using foodId
  //used to check if the food is already in the cart
  def findByFoodId(foodId: Long)(using session: DBSession = AutoSession): Option[CartItem] =
    sql"SELECT * FROM cart_items WHERE food_id = $foodId"
      .map(apply).single.apply()

  // Clear the whole cart
  def clearAll()(using session: DBSession = AutoSession): Int =
    sql"DELETE FROM cart_items".update.apply()

  // For displaying cart with enriched food details
  def findAllItemsInCart()(using session: DBSession = AutoSession): Seq[CartItem] =
    sql"""
        SELECT
         c.id,
         c.food_id,
         c.quantity,
         c.name,
         c.category,
         c.price
        FROM cart_items c
      """
      .map(apply).list.apply()

}
