package foodsharesystem.view

import javafx.scene.control.Label
import foodsharesystem.model.FoodItem

trait Base_FoodController:
  var foodName: Label
  var foodCategory: Label
  var foodPrice: Label
  var foodDescription: Label
  var foodExpiredDate: Label
  var foodManufacturedDate: Label
  var nutrition: Label
  var foodQuantity: Label

  //Method showItemInfo populates all labels with a FoodItem.
  //Uses .toString for non-string fields
  def showItemInfo(item: FoodItem): Unit =
    foodName.setText(item.name)
    foodCategory.setText(item.category)
    foodPrice.setText(item.price.toString)
    foodDescription.setText(item.description)
    foodExpiredDate.setText(item.expiredDate.toString)
    foodManufacturedDate.setText(item.manufacturedDate.toString)
    nutrition.setText(item.nutrition)
    foodQuantity.setText(item.quantity.toString)


