package com.example.campusmarket.order;

import com.example.campusmarket.common.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusMachineTest {

    @Test
    void happyPathIsAllowed() {
        assertTrue(OrderStatusMachine.canTransit(OrderStatus.CREATED, OrderStatus.CONFIRMED));
        assertTrue(OrderStatusMachine.canTransit(OrderStatus.CONFIRMED, OrderStatus.COMPLETED));
    }

    @Test
    void cancelIsAllowedBeforeCompletion() {
        assertTrue(OrderStatusMachine.canTransit(OrderStatus.CREATED, OrderStatus.CANCELLED));
        assertTrue(OrderStatusMachine.canTransit(OrderStatus.CONFIRMED, OrderStatus.CANCELLED));
    }

    @Test
    void finalStatesAreLocked() {
        assertFalse(OrderStatusMachine.canTransit(OrderStatus.COMPLETED, OrderStatus.CANCELLED));
        assertFalse(OrderStatusMachine.canTransit(OrderStatus.CANCELLED, OrderStatus.CREATED));
        assertTrue(OrderStatusMachine.isFinal(OrderStatus.COMPLETED));
        assertTrue(OrderStatusMachine.isFinal(OrderStatus.CANCELLED));
    }

    @Test
    void illegalTransitionThrowsConflict() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> OrderStatusMachine.assertCanTransit(OrderStatus.CREATED, OrderStatus.COMPLETED));
        assertEquals(40900, ex.getCode());
    }
}
