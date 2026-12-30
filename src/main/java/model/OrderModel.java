package model;

import java.util.List;

public class OrderModel {
        private final List<String> ingredients;

        public OrderModel(List<String> ingredients) {
                this.ingredients = ingredients;
        }

        public List<String> getIngredients() {
               return ingredients;
        }

}


