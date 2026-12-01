package fooddelivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import fooddelivery.model.Order;
import fooddelivery.observer.OrderEventPublisher;
import fooddelivery.observer.OrderObserver;

class ObserverTest {

    private OrderObserver recorder(String name, List<String> log) {
        return event -> log.add(name + ":" + event.from() + "->" + event.to());
    }

    @Test
    void everySubscriberHearsEveryStateChange() {
        OrderEventPublisher events = new OrderEventPublisher();
        List<String> log = new ArrayList<>();
        events.subscribe(recorder("a", log));
        events.subscribe(recorder("b", log));
        Order order = TestData.orderOf(TestData.steak(), 1, events);

        order.pay();

        assertEquals(List.of("a:CREATED->PAID", "b:CREATED->PAID"), log);
    }

    @Test
    void unsubscribedObserverStopsReceivingEvents() {
        OrderEventPublisher events = new OrderEventPublisher();
        List<String> log = new ArrayList<>();
        OrderObserver sms = recorder("sms", log);
        events.subscribe(recorder("email", log));
        events.subscribe(sms);
        Order order = TestData.orderOf(TestData.steak(), 1, events);

        order.pay();
        events.unsubscribe(sms);
        order.advance();

        assertEquals(List.of("email:CREATED->PAID", "sms:CREATED->PAID", "email:PAID->PREPARING"), log);
    }

    @Test
    void subscribingTwiceDoesNotDuplicateNotifications() {
        OrderEventPublisher events = new OrderEventPublisher();
        List<String> log = new ArrayList<>();
        OrderObserver observer = recorder("x", log);
        events.subscribe(observer);
        events.subscribe(observer);

        TestData.orderOf(TestData.steak(), 1, events).pay();

        assertEquals(1, events.subscriberCount());
        assertEquals(1, log.size());
    }

    @Test
    void refusedTransitionIsNotAnnounced() {
        OrderEventPublisher events = new OrderEventPublisher();
        List<String> log = new ArrayList<>();
        events.subscribe(recorder("x", log));
        Order order = TestData.orderOf(TestData.steak(), 1, events);

        assertThrows(IllegalStateException.class, order::advance); // not allowed before payment

        assertEquals(List.of(), log);
    }
}
