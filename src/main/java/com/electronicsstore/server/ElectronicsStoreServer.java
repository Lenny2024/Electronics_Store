package com.electronicsstore.server;

import com.electronicsstore.common.*;
import com.electronicsstore.model.*;
import com.electronicsstore.ocsf.AbstractServer;
import com.electronicsstore.ocsf.ConnectionToClient;
import com.electronicsstore.service.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ElectronicsStoreServer extends AbstractServer {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private UserService userService;
    
    
    public ElectronicsStoreServer(@Value("${ocsf.server.port:5555}") int port) {
        super(port);
    }
    
    @PostConstruct
    public void startServer() {
        try {
            listen();
            System.out.println("OCSF Server started on port " + getPort());
        } catch (IOException e) {
            System.err.println("Failed to start OCSF server: " + e.getMessage());
        }
    }
    
    @PreDestroy
    public void stopServer() {
        try {
            close();
            System.out.println("OCSF Server stopped");
        } catch (IOException e) {
            System.err.println("Error stopping OCSF server: " + e.getMessage());
        }
    }
    
    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        System.out.println("Received message from " + client + ": " + msg.getClass().getSimpleName());
        
        if (!(msg instanceof Message)) {
            sendError(client, "Invalid message format");
            return;
        }
        
        Message message = (Message) msg;
        
        try {
            switch (message.getType()) {
                case LOGIN_REQUEST:
                    handleLogin((AuthMessages.LoginRequest) msg, client);
                    break;
                case REGISTER_REQUEST:
                    handleRegister((AuthMessages.RegisterRequest) msg, client);
                    break;
                case LOGOUT_REQUEST:
                    handleLogout((AuthMessages.LogoutRequest) msg, client);
                    break;
                case GET_CURRENT_USER_REQUEST:
                    handleGetCurrentUser((AuthMessages.GetCurrentUserRequest) msg, client);
                    break;
                    
                case GET_ALL_PRODUCTS_REQUEST:
                    handleGetAllProducts((ProductMessages.GetAllProductsRequest) msg, client);
                    break;
                case GET_PRODUCT_REQUEST:
                    handleGetProduct((ProductMessages.GetProductRequest) msg, client);
                    break;
                case ADD_PRODUCT_REQUEST:
                    handleAddProduct((ProductMessages.AddProductRequest) msg, client);
                    break;
                case REMOVE_PRODUCT_REQUEST:
                    handleRemoveProduct((ProductMessages.RemoveProductRequest) msg, client);
                    break;
                case GET_SELLER_PRODUCTS_REQUEST:
                    handleGetSellerProducts((ProductMessages.GetSellerProductsRequest) msg, client);
                    break;
                    
                case GET_ALL_CATEGORIES_REQUEST:
                    handleGetAllCategories((CategoryMessages.GetAllCategoriesRequest) msg, client);
                    break;
                case ADD_CATEGORY_REQUEST:
                    handleAddCategory((CategoryMessages.AddCategoryRequest) msg, client);
                    break;
                case DELETE_CATEGORY_REQUEST:
                    handleDeleteCategory((CategoryMessages.DeleteCategoryRequest) msg, client);
                    break;
                    
                case GET_CART_REQUEST:
                    handleGetCart((CartMessages.GetCartRequest) msg, client);
                    break;
                case ADD_TO_CART_REQUEST:
                    handleAddToCart((CartMessages.AddToCartRequest) msg, client);
                    break;
                case UPDATE_CART_ITEM_REQUEST:
                    handleUpdateCartItem((CartMessages.UpdateCartItemRequest) msg, client);
                    break;
                case REMOVE_FROM_CART_REQUEST:
                    handleRemoveFromCart((CartMessages.RemoveFromCartRequest) msg, client);
                    break;
                    
                case PLACE_ORDER_REQUEST:
                    handlePlaceOrder((OrderMessages.PlaceOrderRequest) msg, client);
                    break;
                case GET_MY_ORDERS_REQUEST:
                    handleGetMyOrders((OrderMessages.GetMyOrdersRequest) msg, client);
                    break;
                case CANCEL_ORDER_REQUEST:
                    handleCancelOrder((OrderMessages.CancelOrderRequest) msg, client);
                    break;
                case GET_SELLER_ORDERS_REQUEST:
                    handleGetSellerOrders((OrderMessages.GetSellerOrdersRequest) msg, client);
                    break;
                case GET_ALL_ORDERS_REQUEST:
                    handleGetAllOrders((OrderMessages.GetAllOrdersRequest) msg, client);
                    break;
                case UPDATE_ORDER_STATUS_REQUEST:
                    handleUpdateOrderStatus((OrderMessages.UpdateOrderStatusRequest) msg, client);
                    break;
                    
                case GET_ALL_USERS_REQUEST:
                    handleGetAllUsers((UserMessages.GetAllUsersRequest) msg, client);
                    break;
                case GET_ALL_CLIENTS_REQUEST:
                    handleGetAllClients((UserMessages.GetAllClientsRequest) msg, client);
                    break;
                case GET_ALL_SELLERS_REQUEST:
                    handleGetAllSellers((UserMessages.GetAllSellersRequest) msg, client);
                    break;
                case CREATE_SELLER_REQUEST:
                    handleCreateSeller((UserMessages.CreateSellerRequest) msg, client);
                    break;
                case DELETE_USER_REQUEST:
                    handleDeleteUser((UserMessages.DeleteUserRequest) msg, client);
                    break;
                    
                default:
                    sendError(client, "Unknown message type: " + message.getType());
            }
        } catch (Exception e) {
            System.err.println("Error handling message: " + e.getMessage());
            e.printStackTrace();
            sendError(client, e.getMessage());
        }
    }
    
    
    private void handleLogin(AuthMessages.LoginRequest request, ConnectionToClient client) {
        try {
            String sessionId = authService.login(request.getUsername(), request.getPassword());
            User user = authService.getUserBySession(sessionId);
            UserDTO userDTO = convertToUserDTO(user);
            
            client.setInfo("sessionId", sessionId);
            client.setInfo("userId", user.getId());
            
            sendToClient(client, new AuthMessages.LoginResponse(true, sessionId, userDTO));
        } catch (Exception e) {
            sendToClient(client, new AuthMessages.LoginResponse(e.getMessage()));
        }
    }
    
    private void handleRegister(AuthMessages.RegisterRequest request, ConnectionToClient client) {
        try {
            String sessionId = authService.register(
                request.getUsername(), 
                request.getEmail(), 
                request.getPassword()
            );
            User user = authService.getUserBySession(sessionId);
            UserDTO userDTO = convertToUserDTO(user);
            
            client.setInfo("sessionId", sessionId);
            client.setInfo("userId", user.getId());
            
            sendToClient(client, new AuthMessages.RegisterResponse(true, sessionId, userDTO));
        } catch (Exception e) {
            sendToClient(client, new AuthMessages.RegisterResponse(e.getMessage()));
        }
    }
    
    private void handleLogout(AuthMessages.LogoutRequest request, ConnectionToClient client) {
        String sessionId = request.getSessionId();
        if (sessionId != null) {
            authService.logout(sessionId);
        }
        client.setInfo("sessionId", null);
        client.setInfo("userId", null);
        sendToClient(client, new AuthMessages.LogoutResponse(true));
    }
    
    private void handleGetCurrentUser(AuthMessages.GetCurrentUserRequest request, ConnectionToClient client) {
        String sessionId = request.getSessionId();
        if (sessionId == null || !authService.isAuthenticated(sessionId)) {
            sendToClient(client, new AuthMessages.GetCurrentUserResponse(false, null));
            return;
        }
        
        User user = authService.getUserBySession(sessionId);
        UserDTO userDTO = convertToUserDTO(user);
        sendToClient(client, new AuthMessages.GetCurrentUserResponse(true, userDTO));
    }
    
    
    private void handleGetAllProducts(ProductMessages.GetAllProductsRequest request, ConnectionToClient client) {
        List<Product> products = productService.getAllProducts();
        
        if (request.getCategoryId() != null) {
            products = productService.getProductsByCategory(request.getCategoryId());
        }
        
        if ("price_asc".equals(request.getSort())) {
            products = products.stream()
                .sorted((p1, p2) -> p1.getPrice().compareTo(p2.getPrice()))
                .collect(Collectors.toList());
        } else if ("price_desc".equals(request.getSort())) {
            products = products.stream()
                .sorted((p1, p2) -> p2.getPrice().compareTo(p1.getPrice()))
                .collect(Collectors.toList());
        }
        
        List<ProductDTO> productDTOs = products.stream()
            .map(this::convertToProductDTO)
            .collect(Collectors.toList());
        
        sendToClient(client, new ProductMessages.GetAllProductsResponse(productDTOs));
    }
    
    private void handleGetProduct(ProductMessages.GetProductRequest request, ConnectionToClient client) {
        try {
            Product product = productService.getProductById(request.getProductId());
            ProductDTO productDTO = convertToProductDTO(product);
            sendToClient(client, new ProductMessages.GetProductResponse(productDTO));
        } catch (Exception e) {
            sendToClient(client, new ProductMessages.GetProductResponse(null));
        }
    }
    
    private void handleAddProduct(ProductMessages.AddProductRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.SELLER) {
                sendToClient(client, new ProductMessages.AddProductResponse("Unauthorized: Seller login required"));
                return;
            }
            
            Product product = productService.addProduct(
                user.getId(),
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStockQuantity(),
                request.getCategoryId(),
                request.getImageUrl()
            );
            
            ProductDTO productDTO = convertToProductDTO(product);
            sendToClient(client, new ProductMessages.AddProductResponse(productDTO));
        } catch (Exception e) {
            sendToClient(client, new ProductMessages.AddProductResponse(e.getMessage()));
        }
    }
    
    private void handleRemoveProduct(ProductMessages.RemoveProductRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.SELLER) {
                sendToClient(client, new ProductMessages.RemoveProductResponse(false, "Unauthorized: Seller login required"));
                return;
            }
            
            productService.removeProduct(request.getProductId(), user.getId());
            sendToClient(client, new ProductMessages.RemoveProductResponse(true, "Product removed successfully"));
        } catch (Exception e) {
            sendToClient(client, new ProductMessages.RemoveProductResponse(false, e.getMessage()));
        }
    }
    
    private void handleGetSellerProducts(ProductMessages.GetSellerProductsRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.SELLER) {
                sendToClient(client, new ProductMessages.GetSellerProductsResponse("Unauthorized: Seller login required"));
                return;
            }
            
            List<Product> products = productService.getProductsBySeller(user.getId());
            List<ProductDTO> productDTOs = products.stream()
                .map(this::convertToProductDTO)
                .collect(Collectors.toList());
            
            sendToClient(client, new ProductMessages.GetSellerProductsResponse(productDTOs));
        } catch (Exception e) {
            sendToClient(client, new ProductMessages.GetSellerProductsResponse(e.getMessage()));
        }
    }
    
    private void handleGetAllCategories(CategoryMessages.GetAllCategoriesRequest request, ConnectionToClient client) {
        List<Category> categories = categoryService.getAllCategories();
        List<CategoryDTO> categoryDTOs = categories.stream()
            .map(this::convertToCategoryDTO)
            .collect(Collectors.toList());
        
        sendToClient(client, new CategoryMessages.GetAllCategoriesResponse(categoryDTOs));
    }
    
    private void handleAddCategory(CategoryMessages.AddCategoryRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new CategoryMessages.AddCategoryResponse("Unauthorized: Admin login required"));
                return;
            }
            
            Category category = categoryService.addCategory(request.getName(), request.getDescription());
            CategoryDTO categoryDTO = convertToCategoryDTO(category);
            sendToClient(client, new CategoryMessages.AddCategoryResponse(categoryDTO));
        } catch (Exception e) {
            sendToClient(client, new CategoryMessages.AddCategoryResponse(e.getMessage()));
        }
    }
    
    private void handleDeleteCategory(CategoryMessages.DeleteCategoryRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new CategoryMessages.DeleteCategoryResponse(false, "Unauthorized: Admin login required"));
                return;
            }
            
            categoryService.deleteCategory(request.getCategoryId());
            sendToClient(client, new CategoryMessages.DeleteCategoryResponse(true, "Category deleted successfully"));
        } catch (Exception e) {
            sendToClient(client, new CategoryMessages.DeleteCategoryResponse(false, e.getMessage()));
        }
    }
    
    private void handleGetCart(CartMessages.GetCartRequest request, ConnectionToClient client) {
        Long userId = null;
        if (request.getSessionId() != null) {
            User user = validateSession(request.getSessionId());
            if (user != null) {
                userId = user.getId();
            }
        }
        
        String guestId = request.getGuestId();
        List<CartItem> items = cartService.getCartItems(guestId, userId);
        List<CartItemDTO> itemDTOs = items.stream()
            .map(this::convertToCartItemDTO)
            .collect(Collectors.toList());
        
        sendToClient(client, new CartMessages.GetCartResponse(itemDTOs));
    }
    
    private void handleAddToCart(CartMessages.AddToCartRequest request, ConnectionToClient client) {
        try {
            Long userId = null;
            if (request.getSessionId() != null) {
                User user = validateSession(request.getSessionId());
                if (user != null) {
                    userId = user.getId();
                }
            }
            
            CartItem cartItem = cartService.addToCart(
                request.getGuestId(),
                userId,
                request.getProductId(),
                request.getQuantity()
            );
            
            CartItemDTO cartItemDTO = convertToCartItemDTO(cartItem);
            sendToClient(client, new CartMessages.AddToCartResponse(cartItemDTO, "Item added to cart"));
        } catch (Exception e) {
            sendToClient(client, new CartMessages.AddToCartResponse(e.getMessage()));
        }
    }
    
    private void handleUpdateCartItem(CartMessages.UpdateCartItemRequest request, ConnectionToClient client) {
        try {
            cartService.updateCartItemQuantity(request.getCartItemId(), request.getQuantity());
            sendToClient(client, new CartMessages.UpdateCartItemResponse((CartItemDTO) null));
        } catch (Exception e) {
            sendToClient(client, new CartMessages.UpdateCartItemResponse(e.getMessage()));
        }
    }
    
    private void handleRemoveFromCart(CartMessages.RemoveFromCartRequest request, ConnectionToClient client) {
        try {
            cartService.removeFromCart(request.getCartItemId());
            sendToClient(client, new CartMessages.RemoveFromCartResponse(true, "Item removed from cart"));
        } catch (Exception e) {
            sendToClient(client, new CartMessages.RemoveFromCartResponse(false, e.getMessage()));
        }
    }
    
    private void handlePlaceOrder(OrderMessages.PlaceOrderRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null) {
                sendToClient(client, new OrderMessages.PlaceOrderResponse("Login required to place order"));
                return;
            }
            
            Order order = orderService.placeOrder(user.getId(), request.getGuestId());
            OrderDTO orderDTO = convertToOrderDTO(order);
            sendToClient(client, new OrderMessages.PlaceOrderResponse(orderDTO, "Order placed successfully"));
        } catch (Exception e) {
            sendToClient(client, new OrderMessages.PlaceOrderResponse(e.getMessage()));
        }
    }
    
    private void handleGetMyOrders(OrderMessages.GetMyOrdersRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null) {
                sendToClient(client, new OrderMessages.GetMyOrdersResponse("Login required"));
                return;
            }
            
            List<Order> orders = orderService.getUserOrders(user.getId());
            List<OrderDTO> orderDTOs = orders.stream()
                .map(this::convertToOrderDTO)
                .collect(Collectors.toList());
            
            sendToClient(client, new OrderMessages.GetMyOrdersResponse(orderDTOs));
        } catch (Exception e) {
            sendToClient(client, new OrderMessages.GetMyOrdersResponse(e.getMessage()));
        }
    }
    
    private void handleCancelOrder(OrderMessages.CancelOrderRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null) {
                sendToClient(client, new OrderMessages.CancelOrderResponse(false, "Login required"));
                return;
            }
            
            orderService.cancelOrder(request.getOrderId(), user.getId());
            sendToClient(client, new OrderMessages.CancelOrderResponse(true, "Order cancelled successfully"));
        } catch (Exception e) {
            sendToClient(client, new OrderMessages.CancelOrderResponse(false, e.getMessage()));
        }
    }
    
    private void handleGetSellerOrders(OrderMessages.GetSellerOrdersRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.SELLER) {
                sendToClient(client, new OrderMessages.GetSellerOrdersResponse("Unauthorized: Seller login required"));
                return;
            }
            
            List<Order> orders = orderService.getSellerOrders(user.getId());
            List<OrderDTO> orderDTOs = orders.stream()
                .map(this::convertToOrderDTO)
                .collect(Collectors.toList());
            
            sendToClient(client, new OrderMessages.GetSellerOrdersResponse(orderDTOs));
        } catch (Exception e) {
            sendToClient(client, new OrderMessages.GetSellerOrdersResponse(e.getMessage()));
        }
    }
    
    private void handleGetAllOrders(OrderMessages.GetAllOrdersRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new OrderMessages.GetAllOrdersResponse("Unauthorized: Admin login required"));
                return;
            }
            
            List<Order> orders = orderService.getAllOrders();
            List<OrderDTO> orderDTOs = orders.stream()
                .map(this::convertToOrderDTO)
                .collect(Collectors.toList());
            
            sendToClient(client, new OrderMessages.GetAllOrdersResponse(orderDTOs));
        } catch (Exception e) {
            sendToClient(client, new OrderMessages.GetAllOrdersResponse(e.getMessage()));
        }
    }
    
    private void handleUpdateOrderStatus(OrderMessages.UpdateOrderStatusRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null) {
                sendToClient(client, new OrderMessages.UpdateOrderStatusResponse("Login required"));
                return;
            }
            
            if (user.getUserType() != User.UserType.SELLER && user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new OrderMessages.UpdateOrderStatusResponse("Unauthorized: Seller or Admin login required"));
                return;
            }
            
            Order.OrderStatus newStatus;
            try {
                newStatus = Order.OrderStatus.valueOf(request.getNewStatus());
            } catch (IllegalArgumentException e) {
                sendToClient(client, new OrderMessages.UpdateOrderStatusResponse("Invalid status: " + request.getNewStatus()));
                return;
            }
            
            Order order = orderService.updateOrderStatus(request.getOrderId(), newStatus);
            OrderDTO orderDTO = convertToOrderDTO(order);
            sendToClient(client, new OrderMessages.UpdateOrderStatusResponse(true, "Order status updated to " + newStatus, orderDTO));
        } catch (Exception e) {
            sendToClient(client, new OrderMessages.UpdateOrderStatusResponse(e.getMessage()));
        }
    }
    
    private void handleGetAllUsers(UserMessages.GetAllUsersRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new UserMessages.GetAllUsersResponse("Unauthorized: Admin login required"));
                return;
            }
            
            List<User> users = userService.getAllUsers();
            List<UserDTO> userDTOs = users.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
            
            sendToClient(client, new UserMessages.GetAllUsersResponse(userDTOs));
        } catch (Exception e) {
            sendToClient(client, new UserMessages.GetAllUsersResponse(e.getMessage()));
        }
    }
    
    private void handleGetAllClients(UserMessages.GetAllClientsRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new UserMessages.GetAllClientsResponse("Unauthorized: Admin login required"));
                return;
            }
            
            List<User> clients = userService.getClients();
            List<UserDTO> clientDTOs = clients.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
            
            sendToClient(client, new UserMessages.GetAllClientsResponse(clientDTOs));
        } catch (Exception e) {
            sendToClient(client, new UserMessages.GetAllClientsResponse(e.getMessage()));
        }
    }
    
    private void handleGetAllSellers(UserMessages.GetAllSellersRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new UserMessages.GetAllSellersResponse("Unauthorized: Admin login required"));
                return;
            }
            
            List<User> sellers = userService.getSellers();
            List<UserDTO> sellerDTOs = sellers.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
            
            sendToClient(client, new UserMessages.GetAllSellersResponse(sellerDTOs));
        } catch (Exception e) {
            sendToClient(client, new UserMessages.GetAllSellersResponse(e.getMessage()));
        }
    }
    
    private void handleCreateSeller(UserMessages.CreateSellerRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new UserMessages.CreateSellerResponse("Unauthorized: Admin login required"));
                return;
            }
            
            User seller = userService.createSeller(
                request.getUsername(),
                request.getEmail(),
                request.getPassword()
            );
            
            UserDTO sellerDTO = convertToUserDTO(seller);
            sendToClient(client, new UserMessages.CreateSellerResponse(sellerDTO, "Seller created successfully"));
        } catch (Exception e) {
            sendToClient(client, new UserMessages.CreateSellerResponse(e.getMessage()));
        }
    }
    
    private void handleDeleteUser(UserMessages.DeleteUserRequest request, ConnectionToClient client) {
        try {
            User user = validateSession(request.getSessionId());
            if (user == null || user.getUserType() != User.UserType.ADMIN) {
                sendToClient(client, new UserMessages.DeleteUserResponse(false, "Unauthorized: Admin login required"));
                return;
            }
            
            userService.deleteUser(request.getUserId());
            sendToClient(client, new UserMessages.DeleteUserResponse(true, "User deleted successfully"));
        } catch (Exception e) {
            sendToClient(client, new UserMessages.DeleteUserResponse(false, e.getMessage()));
        }
    }
    
    // ==================== Helper Methods ====================
    
    private User validateSession(String sessionId) {
        if (sessionId == null) 
            return null;
        return authService.getUserBySession(sessionId);
    }
    
    private void sendToClient(ConnectionToClient client, Object msg) {
        try {
            client.sendToClient(msg);
        } catch (IOException e) {
            System.err.println("Error sending message to client: " + e.getMessage());
        }
    }
    
    private void sendError(ConnectionToClient client, String message) {
        sendToClient(client, new ErrorResponse(message));
    }
    
    private UserDTO convertToUserDTO(User user) {
        if (user == null) return null;
        return new UserDTO(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getUserType().name(),
            user.getCreatedAt() != null ? user.getCreatedAt().toString() : null
        );
    }
    
    private ProductDTO convertToProductDTO(Product product) {
        if (product == null) return null;
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setImageUrl(product.getImageUrl());
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }
        if (product.getSeller() != null) {
            dto.setSellerId(product.getSeller().getId());
            dto.setSellerName(product.getSeller().getUsername());
        }
        dto.setCreatedAt(product.getCreatedAt() != null ? product.getCreatedAt().toString() : null);
        return dto;
    }
    
    private CategoryDTO convertToCategoryDTO(Category category) {
        if (category == null) return null;
        return new CategoryDTO(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }
    
    private CartItemDTO convertToCartItemDTO(CartItem cartItem) {
        if (cartItem == null) return null;
        CartItemDTO dto = new CartItemDTO();
        dto.setId(cartItem.getId());
        if (cartItem.getProduct() != null) {
            dto.setProductId(cartItem.getProduct().getId());
            dto.setProductName(cartItem.getProduct().getName());
            dto.setProductPrice(cartItem.getProduct().getPrice());
            dto.setProductImageUrl(cartItem.getProduct().getImageUrl());
        }
        dto.setQuantity(cartItem.getQuantity());
        if (cartItem.getProduct() != null && cartItem.getProduct().getPrice() != null) {
            dto.setSubtotal(cartItem.getProduct().getPrice().multiply(
                java.math.BigDecimal.valueOf(cartItem.getQuantity())
            ));
        }
        return dto;
    }
    
    private OrderDTO convertToOrderDTO(Order order) {
        if (order == null) return null;
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            dto.setUsername(order.getUser().getUsername());
        }
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus() != null ? order.getStatus().name() : null);
        dto.setCreatedAt(order.getOrderDate() != null ? order.getOrderDate().toString() : null);
        
        if (order.getOrderItems() != null) {
            List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                .map(this::convertToOrderItemDTO)
                .collect(Collectors.toList());
            dto.setItems(itemDTOs);
        }
        return dto;
    }
    
    private OrderItemDTO convertToOrderItemDTO(OrderItem item) {
        if (item == null) return null;
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        if (item.getProduct() != null) {
            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
        }
        dto.setQuantity(item.getQuantity());
        dto.setPriceAtPurchase(item.getPrice());
        if (item.getPrice() != null && item.getQuantity() != null) {
            dto.setSubtotal(item.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())));
        }
        return dto;
    }
    
    
    @Override
    protected void clientConnected(ConnectionToClient client) {
        System.out.println("Client connected: " + client);
    }
    
    @Override
    protected void clientDisconnected(ConnectionToClient client, Throwable exception) {
        System.out.println("Client disconnected: " + client);
        String sessionId = (String) client.getInfo("sessionId");
        if (sessionId != null) {
            authService.logout(sessionId);
        }
    }
    
    @Override
    protected void serverStarted() {
        System.out.println("OCSF Server is now listening for connections on port " + getPort());
    }
    
    @Override
    protected void serverStopped() {
        System.out.println("OCSF Server has stopped listening for connections");
    }
    
    @Override
    protected void listeningException(Throwable exception) {
        System.err.println("Listening exception: " + exception.getMessage());
    }
}
