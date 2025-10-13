package foodsharesystem.view

import foodsharesystem.MainApp.stage
import foodsharesystem.model.{CartItem, FoodItem}
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, TableColumn, TableView, TextInputDialog, ToolBar}
import javafx.scene.layout.AnchorPane
import javafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper}
import scalafx.collections.ObservableBuffer
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.input.MouseEvent
import foodsharesystem.util.Database.given_AutoSession

//Extends MainViewController to inherit helpers function
class CartController extends MainViewController:

  // UI elements
  @FXML private var cart_BG: AnchorPane= _
  @FXML private var cart_leftPane: AnchorPane = _
  @FXML private var cartTable: TableView[CartItem] = _
  @FXML private var cartTotalPane: AnchorPane = _
  // Table columns
  @FXML private var cart_FoodName: TableColumn[CartItem, String] = _
  @FXML private var cart_FoodCategory: TableColumn[CartItem, String] = _
  @FXML private var cart_FoodPrice: TableColumn[CartItem, Double] = _
  @FXML private var cart_FoodQuantity: TableColumn[CartItem, Int] = _
  @FXML private var cart_FoodTotal: TableColumn[CartItem, Double] = _
  @FXML private var grandTotal: Label = _

  // Buttons
  @FXML private var editButton: Button = _
  @FXML private var removeButton: Button = _
  @FXML private var checkOutButton: Button = _
  @FXML private var backButton: Button = _
  @FXML private var cart: Button = _
  @FXML private var view_More: Label = _
  @FXML private var best_seller: Label = _
  @FXML private var toolBar: ToolBar = _

  //In-memory observable list of cart items.
  private val cartItems = ObservableBuffer[CartItem]()

  //Navigation functions
  def switchToCart(event: ActionEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/Cart.fxml", "Cart")

  def switchToViewMoreFood(event: MouseEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/MainInterface.fxml", "Food List")

  def switchToDashBoard(event: MouseEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/Dashboard.fxml", "Dashboard")

  def backToMainInterface(event: ActionEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/MainInterface.fxml", "Food List")
  

  //Function to remove item from cart.
  def removeFromCart(event: ActionEvent): Unit =
    Option(cartTable.getSelectionModel.getSelectedItem) //Wraps the selected item in an Option monad
      .flatMap(_.id)
      .foreach { id =>
        CartItem.findById(id).foreach { cartItem =>
          // Restore stock
          FoodItem.findById(cartItem.foodId).foreach { food =>
            val restoredQty = food.quantity + cartItem.quantity
            FoodItem.update(food.copy(quantity = restoredQty))
          }

          // Delete from DB
          if CartItem.delete(id) then
            cartItems.remove(cartItem)
            println(s"Deleted cart item: ${cartItem.name}")
            showAlert(s"${cartItem.name} removed from cart.", AlertType.Information)
        }

        // Refresh UI
        loadCartItems()
      }

  //Function to edit cart item quantity.
  def editCartItem(event: ActionEvent): Unit =
    Option(cartTable.getSelectionModel.getSelectedItem).foreach { cart =>
      val dialog = new TextInputDialog(cart.quantity.toString) {
        setTitle("Edit Cart Item")
        setHeaderText(s"Edit quantity for: ${cart.name}")
        setContentText(s"Enter new quantity (current: ${cart.quantity}):")
      }

      val result = dialog.showAndWait()
      result.ifPresent { input =>
        try {
          val newQty = input.trim.toInt

          if newQty < 0 then
            showAlert("Quantity cannot be negative.", AlertType.Warning)

          else if newQty == 0 then
            // If quantity set to 0, treat as "remove from cart".
            // Restores stock and deletes cart row.
            FoodItem.findById(cart.foodId).foreach { food =>
              FoodItem.update(food.copy(quantity = food.quantity + cart.quantity))
            }
            CartItem.delete(cart.id.get)
            showAlert(s"${cart.name} removed from cart.", AlertType.Information)
            loadCartItems()

          else
            FoodItem.findById(cart.foodId).foreach { food =>
              val stockAfterEdit = food.quantity + cart.quantity - newQty

              if stockAfterEdit < 0 then
                showAlert("Not enough stock available.", AlertType.Warning)
              else
                // update stock + cart quantity
                FoodItem.update(food.copy(quantity = stockAfterEdit))
                CartItem.editQuantity(cart.id.get, newQty)
                showAlert(s"Quantity updated to $newQty for ${cart.name}.", AlertType.Information)
                loadCartItems()
            }

        } catch { //Error handling for invalid input.
          case _: NumberFormatException =>
            showAlert("Invalid input. Please enter a valid number.", AlertType.Error)
        }
      }
    }

  //Function to check out cart items.
  def checkOut(event: ActionEvent): Unit =
    val totalPrice = cartItems.map(_.totalPrice).sum
    showAlert(f"Checkout complete! Total price: RM$totalPrice%.2f", AlertType.Information)
    CartItem.clearAll() // clear cart items after checkout
    cartItems.clear()


  //Function to setup table columns.
  //setCellValueFactory tells table how to display each property.
  //ReadOnlyStringWrapper bridges between raw String and JavaFX property system.
  private def setupTableColumns(): Unit =
    cart_FoodName.setCellValueFactory(cellData =>
      new ReadOnlyStringWrapper(cellData.getValue.name)
    )
    cart_FoodCategory.setCellValueFactory(cellData =>
      new ReadOnlyStringWrapper(cellData.getValue.category)
    )
    cart_FoodQuantity.setCellValueFactory(cellData =>
      new ReadOnlyObjectWrapper(cellData.getValue.quantity)
    )
    cart_FoodPrice.setCellValueFactory(cellData =>
      new ReadOnlyObjectWrapper(cellData.getValue.price)
    )
    cart_FoodTotal.setCellValueFactory(cellData =>
      new ReadOnlyObjectWrapper(cellData.getValue.totalPrice)
    )

  //Pulls latest cart from DB
  private def loadCartItems(): Unit =
    val items = CartItem.findAllItemsInCart()
    cartItems.setAll(items*)
    cartTable.setItems(cartItems)
    val totalPrice = cartItems.map(_.totalPrice).sum //sum up all the prices in the cart
    grandTotal.setText(f"RM$totalPrice%.2f") //format the price to 2 decimal places


  override def initialize(): Unit =
    println("Cart loaded successfully.")
    setupTableColumns()
    loadCartItems()
