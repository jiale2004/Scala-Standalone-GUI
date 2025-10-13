package foodsharesystem.view

import foodsharesystem.MainApp.stage
import foodsharesystem.model.FoodItem
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{Button, ComboBox, DatePicker, TextField}
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.control.Alert


//extends MainViewController to inherit helpers function
class AddEditFoodController extends MainViewController:
  @FXML private var foodNameField: TextField = _
  @FXML private var foodCategoryField: ComboBox[String] = _
  @FXML private var foodPriceField: TextField = _
  @FXML private var foodDescriptionArea: TextField = _
  @FXML private var foodExpiredDatePicker: DatePicker = _
  @FXML private var foodManufacturedDatePicker: DatePicker = _
  @FXML private var nutritionField: TextField = _
  @FXML private var foodQuantityField: TextField = _

  @FXML private var saveButton: Button = _
  @FXML private var cancelButton: Button = _

  //Current editing item.
  private var editingItem: Option[FoodItem] = None


  //Fills in all UI fields with values from the selected FoodItem
  @FXML
  def handleEditItem(item: FoodItem): Unit =
    editingItem = Some(item)
    foodNameField.setText(item.name)
    foodCategoryField.setValue(item.category)
    foodPriceField.setText(item.price.toString)
    foodDescriptionArea.setText(item.description)
    foodExpiredDatePicker.setValue(item.expiredDate)
    foodManufacturedDatePicker.setValue(item.manufacturedDate)
    nutritionField.setText(item.nutrition)
    foodQuantityField.setText(item.quantity.toString)

  //Update food item
  //Gathers all user input from UI controls
  @FXML
  def handleSave(event: ActionEvent): Unit =
    try
      val name = foodNameField.getText.trim //use trim to remove extra spaces
      val category = foodCategoryField.getValue
      val price = foodPriceField.getText.toDouble
      val description = foodDescriptionArea.getText.trim
      val expiredDate = foodExpiredDatePicker.getValue //return LocalDate
      val manufacturedDate = foodManufacturedDatePicker.getValue
      val nutrition = nutritionField.getText.trim
      val quantity = foodQuantityField.getText.toInt

      //validate name and category is not empty
      if name.nonEmpty && category != null then
        editingItem match
          case Some(existingItem) =>
            val updatedItem = existingItem.copy(
              name = name,
              category = category,
              price = price,
              description = description,
              expiredDate = expiredDate,
              manufacturedDate = manufacturedDate,
              nutrition = nutrition,
              quantity = quantity
            )
            FoodItem.update(updatedItem)
            showAlert("Updated successfully!", AlertType.Information) //show alert message when succeed

          case None =>
            val newItem = FoodItem(
              name = name,
              category = category,
              price = price,
              description = description,
              expiredDate = expiredDate,
              manufacturedDate = manufacturedDate,
              nutrition = nutrition,
              quantity = quantity
            )
            FoodItem.save(newItem)
            showAlert("Saved successfully!", AlertType.Information)

        //switch back to main interface after saved
        switchScreen(stage, "/foodsharesystem/view/MainInterface.fxml", "Food List")
      else
        showAlert("Please fill in the required fields.", AlertType.Warning) //show alert when the field is empty
    catch
      case _: NumberFormatException =>
        //Error handling for toDouble and toInt
        showAlert("Invalid number format in price or quantity field.", AlertType.Error)


  //Function for cancel button, switch back to main interface
  @FXML
  def handleCancel(event: ActionEvent): Unit =
    switchScreen(stage, "/foodsharesystem/view/MainInterface.fxml", "Food List")


  @FXML
  override def initialize(): Unit =
    //Populates category dropdown with fixed options
    foodCategoryField.getItems.addAll(
      "Fresh Food",
      "Frozen Food",
      "Food Essentials",
      "Snacks",
      "Beverages"
    )
    //set first option as default
    foodCategoryField.getSelectionModel.selectFirst()


