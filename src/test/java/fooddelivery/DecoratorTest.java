package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import fooddelivery.decorator.BaconDecorator;
import fooddelivery.decorator.CheeseDecorator;
import fooddelivery.model.Food;

class DecoratorTest {

    @Test
    void decoratorsStackedInAnyOrderGiveTheSamePrice() {
        Food cheeseThenBacon = new BaconDecorator(new CheeseDecorator(TestData.steak()));
        Food baconThenCheese = new CheeseDecorator(new BaconDecorator(TestData.steak()));

        // 13.50 + 2.00 + 3.00 = 18.50 no matter which extra is added first
        assertEquals(0, new BigDecimal("18.50").compareTo(cheeseThenBacon.getPrice()));
        assertEquals(0, new BigDecimal("18.50").compareTo(baconThenCheese.getPrice()));
    }

    @Test
    void decoratorKeepsTheOriginalFoodUnchanged() {
        Food steak = TestData.steak();
        Food deluxe = new BaconDecorator(new CheeseDecorator(steak));

        assertEquals("Steak + cheese + bacon", deluxe.getName());
        // wrapping must not modify the wrapped object
        assertEquals("Steak", steak.getName());
        assertEquals(0, new BigDecimal("13.50").compareTo(steak.getPrice()));
    }

    @Test
    void sameDecoratorCanBeStackedTwiceAtRuntime() {
        Food doubleCheese = new CheeseDecorator(new CheeseDecorator(TestData.steak()));

        assertEquals(0, new BigDecimal("17.50").compareTo(doubleCheese.getPrice()));
    }
}
