A desktop application built with Scala 3, JavaFX/ScalaFX, and ScalikeJDBC for managing food inventory, adding items to a shopping cart, and processing orders.
The system supports CRUD operations for food items, cart management, and database integration using Apache Derby.

Features:

Food Inventory Management:
Add, edit, delete, and view food items.
Store details such as name, category, price, quantity, description, manufacture date, expiry date, and nutrition info.

Cart Management:
Add selected food items to a cart with quantity validation.
Automatic quantity update in inventory.
Calculate total cost of items in the cart.

Database Integration
Uses Apache Derby embedded database.
Tables:
users
food_items
cart_items

Modern UI:
Built using JavaFX and ScalaFX for responsive and clean interface.
TableView integration for displaying food items and cart items.

Tech Stack
Language: Scala 3
UI Framework: JavaFX & ScalaFX
Database: Apache Derby (Embedded)
ORM / SQL Layer: ScalikeJDBC
Build Tool: sbt
