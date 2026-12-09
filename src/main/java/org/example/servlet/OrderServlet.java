package org.example.servlet;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.Order;
import org.example.model.Product;
import org.example.repository.OrderRepository;
import org.example.repository.OrderRepositoryImpl;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@WebServlet("/order/*")
public class OrderServlet extends HttpServlet {
    private static final String CONTENT_TYPE = "application/json";
    private static final String CHARACTER_ENCODING = "UTF-8";
    private OrderRepository orderRepository;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public OrderServlet() {
    }

    OrderServlet(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void init(ServletConfig config) throws ServletException {
        if (orderRepository == null) {
            orderRepository = new OrderRepositoryImpl();
        }

        super.init(config);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType(CONTENT_TYPE);
        resp.setCharacterEncoding(CHARACTER_ENCODING);

        String body = req.getReader().lines()
                .collect(Collectors.joining());

        if (body.isBlank()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Request body is empty");
            return;
        }

        Order order;

        try {
            order = objectMapper.readValue(body, Order.class);
        } catch (JsonProcessingException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid JSON format");
            return;
        }
        if (order == null) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order is required");
            return;
        }
        if (order.getDate() == null) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order date is required");
            return;
        }
        if (order.getProducts() == null) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Products are required");
            return;
        }
        if (order.getProducts().isEmpty()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order must contain at least one product");
            return;
        }

        for (Product product : order.getProducts()) {
            if (product == null) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product cannot be null");
                return;
            }
            if (product.getId() == null || product.getId() <= 0) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product ID must be positive");
                return;
            }
            if (product.getName() == null || product.getName().isBlank()) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product name is required");
                return;
            }
            if (product.getCost() <= 0) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product cost must be positive");
                return;
            }
        }

        order.setId(generateOrderId());

        order.setCost(order.calculateCost());

        orderRepository.createOrder(order);

        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), order);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType(CONTENT_TYPE);
        resp.setCharacterEncoding(CHARACTER_ENCODING);
        String pathInfo =  req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Order ID is missing");
            return;
        }
        long id;

        try {
            id = Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid order ID");
            return;
        }

        if (id <= 0) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order ID must be positive");
            return;
        }

        if (orderRepository.getOrder(id).isEmpty()) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND,
                    "Order not found");
            return;
        }

        String body = req.getReader().lines()
                .collect(Collectors.joining());

        if (body.isBlank()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Request body is empty");
            return;
        }

        Order order;

        try {
            order = objectMapper.readValue(body, Order.class);
        } catch (JsonProcessingException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid JSON format");
            return;
        }
        if (order == null) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order is required");
            return;
        }
        if (order.getDate() == null) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order date is required");
            return;
        }
        if (order.getProducts() == null) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Products are required");
            return;
        }
        if (order.getProducts().isEmpty()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order must contain at least one product");
            return;
        }
        for (Product product : order.getProducts()) {

            if (product == null) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product cannot be null");
                return;
            }

            if (product.getId() == null || product.getId() <= 0) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product ID must be positive");
                return;
            }

            if (product.getName() == null || product.getName().isBlank()) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product name is required");
                return;
            }

            if (product.getCost() <= 0) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Product cost must be positive");
                return;
            }
        }
        order.setId(id);
        order.setCost(order.calculateCost());

        orderRepository.updateOrder(order);
        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), order);

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo =  req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Order ID is missing");
            return;
        }
        long id;
        try {
            id = Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID");
            return;
        }

        if (id <= 0) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Order ID must be positive");
            return;
        }

        Optional<Order> order = orderRepository.getOrder(id);



        if (order.isPresent()) {
            resp.setContentType(CONTENT_TYPE);
            resp.setCharacterEncoding(CHARACTER_ENCODING);
            objectMapper.writeValue(resp.getWriter(), order.get());
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType(CONTENT_TYPE);
        resp.setCharacterEncoding(CHARACTER_ENCODING);

        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.length() <= 1) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order ID is missing");
            return;
        }

        long id;

        try {
            id = Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid order ID");
            return;
        }

        if (id <= 0) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Order ID must be positive");
            return;
        }

        Optional<Order> order = orderRepository.getOrder(id);

        if (order.isEmpty()) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND,
                    "Order not found");
            return;
        }

        orderRepository.deleteOrder(id);

        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), order.get());
    }

    private void sendError(HttpServletResponse resp, int status, String message)
            throws IOException {

        resp.setStatus(status);

        objectMapper.writeValue(
                resp.getWriter(),
                Map.of("error", message)
        );
    }
    private Long generateOrderId() {
        return orderRepository.getNextId();
    }
}
