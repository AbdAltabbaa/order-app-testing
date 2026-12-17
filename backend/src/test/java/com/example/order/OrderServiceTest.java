package com.example.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PaymentGateway gateway;

    @InjectMocks
    private OrderService service;

    @Test
    void successfulCheckoutReturnsPaidAndCorrectTotal() {
        when(gateway.charge("C-1", 90.0)).thenReturn(true);

        Order order = service.checkout("C-1", 3, 30.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(90.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-1", 90.0);
    }

    @Test
    void declinedPaymentReturnsFailed() {
        when(gateway.charge("C-2", 50.0)).thenReturn(false);

        Order order = service.checkout("C-2", 1, 50.0);

        assertEquals("FAILED", order.getStatus());
        verify(gateway).charge("C-2", 50.0);
    }

    @Test
    void missingCustomerIdIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("", 1, 20.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroQuantityIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-3", 0, 20.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantityIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-4", -1, 20.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroOrNegativeUnitPriceIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-5", 1, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-5", 1, -10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalExactly100DoesNotReceiveDiscount() {
        when(gateway.charge("C-6", 100.0)).thenReturn(true);

        Order order = service.checkout("C-6", 2, 50.0);

        assertEquals(100.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-6", 100.0);
    }

    @Test
    void subtotalAbove100ReceivesTenPercentDiscount() {
        when(gateway.charge("C-7", 90.9)).thenReturn(true);

        Order order = service.checkout("C-7", 2, 50.5);

        assertEquals(90.9, order.getTotal(), 0.0001);
        verify(gateway).charge("C-7", 90.9);
    }
}
