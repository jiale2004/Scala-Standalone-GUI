package foodsharesystem.view

import foodsharesystem.MainApp.stage
import foodsharesystem.model.{CartItem, FoodItem}
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, TableColumn, TableView, TextInputDialog, ToolBar, TextField}
import scalafx.collections.ObservableBuffer
import scalafx.Includes.*
import javafx.collections.{FXCollections, ObservableList}
import javafx.scene as jfxs
import javafx.beans.property.{ReadOnlyObjectWrapper, ReadOnlyStringWrapper}
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.SplitPane
import scalafx.scene.input.MouseEvent
import scalafx.scene.layout.AnchorPane
import FXCollections.observableArrayList
import scala.util.{Failure, Success, Try}


//Extends MainViewController and Base_FoodController trait to inherit helpers function
class MainInterfaceController extends MainViewController with Base_FoodController :

  //UI Elements
  @FXML private var mainInterfaceBG: AnchorPane =_
  @FXML private var tableRightPane: AnchorPane = _
  @FXML private var mainSplitPane: SplitPane = _
  //Buttons
  @FXML private var toolBar: ToolBar = _
  @FXML private var cart: Button = _
  @FXML private var back_Dashboard: Button = _

  //Food item table
  @FXML private var itemTable: TableView[FoodItem] = _
  @FXML private var itemColumn: TableColumn[FoodItem, String] = _
  @FXML private var priceColumn: TableColumn[FoodItem, Double] = _
  @FXML private var searchBar: TextField = _

  //Buttons
  @FXML private var addInfo: Button = _
  @FXML private var editInfo: Button = _
  @FXML private var deleteInfo: Button = _
  @FXML private var addtoCart: Button = _

  // UI labels
  @FXML var foodName: Label = _
  @FXML var foodCategory: Label = _
  @FXML var foodPrice: Label = _
  @FXML var foodDescription: Label = _
  @FXML var foodExpiredDate: Label = _
  @FXML var foodManufacturedDate: Label = _
  @FXML var nutrition: Label = _
  @FXML var foodQuantity: Label = _


  private val items: ObservableList[FoodItem] = observableArrayList[FoodItem]()

  //========Functions for switching the main interface, cart, and dashboard=========
  @FXML
  def switchToCart(event: ActionEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/Cart.fxml", "Cart")

  @FXML
  def back_Dashboard(event: ActionEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/Dashboard.fxml", "Dashboard")

  @FXML
  def switch_Dashboard(event: MouseEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/Dashboard.fxml", "Dashboard")

  //Function to add food items, switch to add page.
  @FXML
  def addItem(event: ActionEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/AddEdit.fxml", "Add Edit Food")


  //Function to handle food item selected by user
  private def handleItemSelection(): Unit =
    itemTable.getSelectionModel.selectedItemProperty().addListener { (_, _, selectedItem) =>
      if selectedItem != null then
        println("Selected item: " + selectedItem)
        showItemInfo(selectedItem)
    }

  //Function to delete food items
  @FXML
  def deleteItem(event: ActionEvent): Unit =
    Option(itemTable.getSelectionModel.getSelectedItem)
      .flatMap(item => item.id.map(id => (item, id))) // Ensure item.id exists
      .filter { case (_, id) => Try(FoodItem.delete(id)) match {
        case Success(true) => true
        case _ =>
          showAlert("Error deleting item from database.", AlertType.Error)
          false
      }}// Delete from DB
      .foreach { case (item, _) =>
        items.remove(item) // Remove from UI
        showAlert(s"${item.name} deleted from database.", AlertType.Information)
        println(s"Deleted item: ${item.name}")
      }

  //add to cart function
  @FXML
  def addToCart(event: ActionEvent): Unit =
    Option(itemTable.getSelectionModel.getSelectedItem) //Option monad, if the item is selected, return the item
      .flatMap(item => item.id.map(id => (item, id)))
      .foreach { case (item, id) =>
        val quantityDialog = new TextInputDialog() {
          setTitle("Select Quantity")
          setHeaderText(s"Add to Cart: ${item.name}")
          setContentText(s"Enter quantity (available: ${item.quantity}):")
        }

        val result = quantityDialog.showAndWait()
        result.ifPresent { input =>
          try {
            val requestedQuantity = input.trim.toInt

            if requestedQuantity <= 0 then  //check if the user's input is valid
              showAlert("Quantity must be greater than 0.", AlertType.Warning)
            else if requestedQuantity > item.quantity then
              showAlert("Requested quantity exceeds available stock.", AlertType.Warning)
            else
              // Update stock in food_items
              val updatedQuantity = item.quantity - requestedQuantity
              FoodItem.update(item.copy(quantity = updatedQuantity))

              // Check if this item already exists in cart
              CartItem.findByFoodId(id) match {
                case Some(_) =>
                  // Already in cart → just update quantity
                  CartItem.updateCartQuantity(id, requestedQuantity)
                case None =>
                  // Not in cart → insert new
                  CartItem.save(
                    CartItem(
                      foodId = id,
                      quantity = requestedQuantity,
                      name = item.name,
                      category = item.category,
                      price = item.price
                    )
                  )
              }

              showAlert(s"${item.name} added to cart!", AlertType.Information)
              loadItems()

          } catch
            case _: NumberFormatException =>
              showAlert("Invalid input. Please enter a valid number.", AlertType.Error)
        }
      }


  //Load all food items from DB
  private def loadItems(): Unit =
    items.clear()
    items ++= FoodItem.findAllItems() // all food items
    itemTable.setItems(items)
    println("Loaded items: " + items)


  //Setup table columns using JavaFX property system
  private def setupTable(): Unit =
    itemColumn.setCellValueFactory { cellData =>
      new ReadOnlyStringWrapper(cellData.getValue.name)}
    priceColumn.setCellValueFactory { cellData =>
      new ReadOnlyObjectWrapper(cellData.getValue.price)}


  //function to search for items
  def searchItem(event: ActionEvent): Unit =
    val searchItem = searchBar.getText.trim.toUpperCase()
      if searchItem.nonEmpty then
        val filteredItems = items.filter { item => //filter items based on searchItem
          item.name.toUpperCase.contains(searchItem) || item.category.toUpperCase.contains(searchItem)
        }
        itemTable.setItems(filteredItems) //set filtered items to table
      else
        itemTable.setItems(items) //else set all items to the table

  //function to edit food items, switch to edit page.
  @FXML
  def editItem(event: ActionEvent): Unit =
    Option(itemTable.getSelectionModel.getSelectedItem).foreach { selectedItem =>
      val loader = switchScreen(stage, "/foodsharesystem/view/AddEdit.fxml", "Edit Food")
      val controller = loader.getController[AddEditFoodController]
      controller.handleEditItem(selectedItem)
    }

  override def initialize(): Unit =
    //Initialize table, set items, and load items from DB
    loadItems()
    setupTable()
    itemTable.setItems(items)
    handleItemSelection()
