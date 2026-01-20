package com.electronicsstore.client;

import com.electronicsstore.common.*;
import com.electronicsstore.ocsf.AbstractClient;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class StoreClient extends AbstractClient {
    
    private static StoreClient instance;
    private String sessionId;
    private UserDTO currentUser;
    private String guestId;
    
    private ConcurrentHashMap<Message.MessageType, Consumer<Message>> responseHandlers = new ConcurrentHashMap<>();
    
    private Consumer<String> connectionListener;
    private Consumer<String> disconnectionListener;
    
    private StoreClient(String host, int port) {
        super(host, port);
        this.guestId = java.util.UUID.randomUUID().toString();
    }
    
    public static StoreClient getInstance() {
        if (instance == null) {
            instance = new StoreClient("localhost", 5555);
        }
        return instance;
    }
    
    public static StoreClient getInstance(String host, int port) {
        if (instance == null) {
            instance = new StoreClient(host, port);
        }
        return instance;
    }
    
    public static void resetInstance() {
        if (instance != null) {
            try {
                instance.closeConnection();
            } catch (IOException e) {
            }
        }
        instance = null;
    }
    
    public void connect() throws IOException {
        openConnection();
    }
    
    public void disconnect() throws IOException {
        closeConnection();
    }
    
    public void registerHandler(Message.MessageType type, Consumer<Message> handler) {
        responseHandlers.put(type, handler);
    }
    
    public void removeHandler(Message.MessageType type) {
        responseHandlers.remove(type);
    }
    
    public void setConnectionListener(Consumer<String> listener) {
        this.connectionListener = listener;
    }
    
    public void setDisconnectionListener(Consumer<String> listener) {
        this.disconnectionListener = listener;
    }
    
    @Override
    protected void handleMessageFromServer(Object msg) {
        System.out.println("Received from server: " + msg.getClass().getSimpleName());
        
        if (msg instanceof Message) {
            Message message = (Message) msg;
            if (msg instanceof AuthMessages.LoginResponse) {
                AuthMessages.LoginResponse response = (AuthMessages.LoginResponse) msg;
                if (response.isSuccess()) {
                    this.sessionId = response.getSessionId();
                    this.currentUser = response.getUser();
                }
            } else if (msg instanceof AuthMessages.RegisterResponse) {
                AuthMessages.RegisterResponse response = (AuthMessages.RegisterResponse) msg;
                if (response.isSuccess()) {
                    this.sessionId = response.getSessionId();
                    this.currentUser = response.getUser();
                }
            } else if (msg instanceof AuthMessages.LogoutResponse) {
                this.sessionId = null;
                this.currentUser = null;
            } else if (msg instanceof AuthMessages.GetCurrentUserResponse) {
                AuthMessages.GetCurrentUserResponse response = (AuthMessages.GetCurrentUserResponse) msg;
                if (response.isAuthenticated()) {
                    this.currentUser = response.getUser();
                }
            }
            
            Consumer<Message> handler = responseHandlers.get(message.getType());
            if (handler != null) {
                handler.accept(message);
            }
        } else if (msg instanceof ErrorResponse) {
            ErrorResponse error = (ErrorResponse) msg;
            System.err.println("Server error: " + error.getErrorMessage());
            Consumer<Message> handler = responseHandlers.get(Message.MessageType.ERROR_RESPONSE);
            if (handler != null) {
                handler.accept(error);
            }
        }
    }
    
    @Override
    protected void connectionEstablished() {
        System.out.println("Connected to server");
        if (connectionListener != null) {
            connectionListener.accept("Connected to server");
        }
    }
    
    @Override
    protected void connectionClosed() {
        System.out.println("Disconnected from server");
        if (disconnectionListener != null) {
            disconnectionListener.accept("Disconnected from server");
        }
    }
    
    @Override
    protected void connectionException(Exception exception) {
        System.err.println("Connection exception: " + exception.getMessage());
        if (disconnectionListener != null) {
            disconnectionListener.accept("Connection error: " + exception.getMessage());
        }
    }
    
    public void login(String username, String password) throws IOException {
        sendToServer(new AuthMessages.LoginRequest(username, password));
    }
    
    public void register(String username, String email, String password) throws IOException {
        sendToServer(new AuthMessages.RegisterRequest(username, email, password));
    }
    
    public void logout() throws IOException {
        sendToServer(new AuthMessages.LogoutRequest(sessionId));
    }
    
    public void getCurrentUser() throws IOException {
        sendToServer(new AuthMessages.GetCurrentUserRequest(sessionId));
    }
    
    public void getAllProducts() throws IOException {
        sendToServer(new ProductMessages.GetAllProductsRequest());
    }
    
    public void getAllProducts(String sort, Long categoryId) throws IOException {
        sendToServer(new ProductMessages.GetAllProductsRequest(sort, categoryId));
    }
    
    public void getProduct(Long productId) throws IOException {
        sendToServer(new ProductMessages.GetProductRequest(productId));
    }
    
    public void addProduct(String name, String description, java.math.BigDecimal price, 
                          Integer stockQuantity, Long categoryId, String imageUrl) throws IOException {
        sendToServer(new ProductMessages.AddProductRequest(
            sessionId, name, description, price, stockQuantity, categoryId, imageUrl
        ));
    }
    
    public void removeProduct(Long productId) throws IOException {
        sendToServer(new ProductMessages.RemoveProductRequest(sessionId, productId));
    }
    
    public void getSellerProducts() throws IOException {
        sendToServer(new ProductMessages.GetSellerProductsRequest(sessionId));
    }
    
    public void getAllCategories() throws IOException {
        sendToServer(new CategoryMessages.GetAllCategoriesRequest());
    }
    
    public void addCategory(String name, String description) throws IOException {
        sendToServer(new CategoryMessages.AddCategoryRequest(sessionId, name, description));
    }
    
    public void deleteCategory(Long categoryId) throws IOException {
        sendToServer(new CategoryMessages.DeleteCategoryRequest(sessionId, categoryId));
    }
    
    public void getCart() throws IOException {
        sendToServer(new CartMessages.GetCartRequest(sessionId, guestId));
    }
    
    public void addToCart(Long productId, Integer quantity) throws IOException {
        sendToServer(new CartMessages.AddToCartRequest(sessionId, guestId, productId, quantity));
    }
    
    public void updateCartItem(Long cartItemId, Integer quantity) throws IOException {
        sendToServer(new CartMessages.UpdateCartItemRequest(sessionId, guestId, cartItemId, quantity));
    }
    
    public void removeFromCart(Long cartItemId) throws IOException {
        sendToServer(new CartMessages.RemoveFromCartRequest(sessionId, guestId, cartItemId));
    }
    
    public void placeOrder(String shippingAddress) throws IOException {
        sendToServer(new OrderMessages.PlaceOrderRequest(sessionId, guestId, shippingAddress));
    }
    
    public void getMyOrders() throws IOException {
        sendToServer(new OrderMessages.GetMyOrdersRequest(sessionId));
    }
    
    public void cancelOrder(Long orderId) throws IOException {
        sendToServer(new OrderMessages.CancelOrderRequest(sessionId, orderId));
    }
    
    public void getSellerOrders() throws IOException {
        sendToServer(new OrderMessages.GetSellerOrdersRequest(sessionId));
    }
    
    public void getAllOrders() throws IOException {
        sendToServer(new OrderMessages.GetAllOrdersRequest(sessionId));
    }
    
    public void updateOrderStatus(Long orderId, String newStatus) throws IOException {
        sendToServer(new OrderMessages.UpdateOrderStatusRequest(sessionId, orderId, newStatus));
    }
    
    public void getAllUsers() throws IOException {
        sendToServer(new UserMessages.GetAllUsersRequest(sessionId));
    }
    
    public void getAllClients() throws IOException {
        sendToServer(new UserMessages.GetAllClientsRequest(sessionId));
    }
    
    public void getAllSellers() throws IOException {
        sendToServer(new UserMessages.GetAllSellersRequest(sessionId));
    }
    
    public void createSeller(String username, String email, String password) throws IOException {
        sendToServer(new UserMessages.CreateSellerRequest(sessionId, username, email, password));
    }
    
    public void deleteUser(Long userId) throws IOException {
        sendToServer(new UserMessages.DeleteUserRequest(sessionId, userId));
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public UserDTO getCurrentUserDTO() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return sessionId != null && currentUser != null;
    }
    
    public String getGuestId() {
        return guestId;
    }
}
