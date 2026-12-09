
package org.example.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.Order;
import org.example.model.Product;
import org.example.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServletTest {

    private OrderRepository orderRepository;
    private OrderServlet servlet;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        orderRepository = mock(OrderRepository.class);
        servlet = new OrderServlet(orderRepository);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);

        responseWriter = new StringWriter();
        when(response.getWriter()).thenReturn(
                new PrintWriter(responseWriter)
        );
    }

    private void prepareRequest(String json, String pathInfo)
            throws Exception {

        if (json != null) {
            when(request.getReader()).thenReturn(
                    new BufferedReader(new StringReader(json))
            );
        }

        when(request.getPathInfo()).thenReturn(pathInfo);
    }

    private Order createOrder(Long id) {
        Product product = new Product(1L, "Laptop", 1000);
        Order order = new Order(
                id,
                LocalDate.of(2026, 12, 9),
                1000,
                List.of(product)
        );

        return order;
    }

    private String validOrderJson() {
        return """
                {
                    "date": "2026-12-09",
                    "products": [
                        {
                            "id": 1,
                            "name": "Laptop",
                            "cost": 1000
                        }
                    ]
                }
                """;
    }

    // ---------------- POST ----------------

    @Test
    void doPostShouldCreateOrder() throws Exception {
        prepareRequest(validOrderJson(), null);
        when(orderRepository.getNextId()).thenReturn(1L);

        servlet.doPost(request, response);

        verify(orderRepository).createOrder(any(Order.class));
        verify(response).setStatus(
                HttpServletResponse.SC_CREATED
        );
    }

    @Test
    void doPostShouldReturnBadRequestForInvalidJson()
            throws Exception {

        prepareRequest("{invalid json", null);

        servlet.doPost(request, response);

        verify(response).setStatus(
                HttpServletResponse.SC_BAD_REQUEST
        );
        verify(orderRepository, never())
                .createOrder(any(Order.class));
    }

    // ---------------- GET ----------------

    @Test
    void doGetShouldReturnOrder() throws Exception {
        Order order = createOrder(1L);

        prepareRequest(null, "/1");
        when(orderRepository.getOrder(1L))
                .thenReturn(Optional.of(order));

        servlet.doGet(request, response);

        verify(orderRepository).getOrder(1L);
        verify(response).setStatus(
                HttpServletResponse.SC_OK
        );
    }

    @Test
    void doGetShouldReturnNotFoundForMissingOrder()
            throws Exception {

        prepareRequest(null, "/999");
        when(orderRepository.getOrder(999L))
                .thenReturn(Optional.empty());

        servlet.doGet(request, response);

        verify(response).setStatus(
                HttpServletResponse.SC_NOT_FOUND
        );
    }

    @Test
    void doGetShouldReturnBadRequestForInvalidId()
            throws Exception {

        prepareRequest(null, "/abc");

        servlet.doGet(request, response);

        verify(response).setStatus(
                HttpServletResponse.SC_BAD_REQUEST
        );
        verify(orderRepository, never()).getOrder(any());
    }

    // ---------------- PUT ----------------

    @Test
    void doPutShouldUpdateOrder() throws Exception {
        Order existingOrder = createOrder(1L);

        prepareRequest(validOrderJson(), "/1");
        when(orderRepository.getOrder(1L))
                .thenReturn(Optional.of(existingOrder));

        servlet.doPut(request, response);

        verify(orderRepository).updateOrder(any(Order.class));
        verify(response).setStatus(
                HttpServletResponse.SC_OK
        );
    }

    @Test
    void doPutShouldReturnNotFoundForMissingOrder()
            throws Exception {

        prepareRequest(validOrderJson(), "/999");
        when(orderRepository.getOrder(999L))
                .thenReturn(Optional.empty());

        servlet.doPut(request, response);

        verify(response).setStatus(
                HttpServletResponse.SC_NOT_FOUND
        );
        verify(orderRepository, never())
                .updateOrder(any(Order.class));
    }

    // ---------------- DELETE ----------------

    @Test
    void doDeleteShouldDeleteOrder() throws Exception {
        Order order = createOrder(1L);

        prepareRequest(null, "/1");
        when(orderRepository.getOrder(1L))
                .thenReturn(Optional.of(order));

        servlet.doDelete(request, response);

        verify(orderRepository).deleteOrder(1L);
        verify(response).setStatus(
                HttpServletResponse.SC_OK
        );
    }

    @Test
    void doDeleteShouldReturnNotFoundForMissingOrder()
            throws Exception {

        prepareRequest(null, "/999");
        when(orderRepository.getOrder(999L))
                .thenReturn(Optional.empty());

        servlet.doDelete(request, response);

        verify(response).setStatus(
                HttpServletResponse.SC_NOT_FOUND
        );
        verify(orderRepository, never()).deleteOrder(999L);
    }
}
