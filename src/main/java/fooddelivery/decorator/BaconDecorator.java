package fooddelivery.decorator;

import java.math.BigDecimal;

import fooddelivery.model.Food;

public class BaconDecorator extends FoodDecorator {

    public BaconDecorator(Food food) {
        super(food);
    }

    @Override
    public String getName() {
        return food.getName() + " + bacon";
    }

    @Override
    public BigDecimal getPrice() {
        return food.getPrice().add(new BigDecimal("3.00"));
    }
}