package com.electronicsstore.client;

import com.electronicsstore.common.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;


public class ClientApplication extends Application {
    
    private StoreClient client;
    private Stage primaryStage;
    
    private BorderPane mainLayout;
    private VBox sidebar;
    private Label statusLabel;
    private Label userLabel;
    
    private ObservableList<ProductDTO> products = FXCollections.observableArrayList();
    private ObservableList<ProductDTO> sellerProducts = FXCollections.observableArrayList();
    private ObservableList<CategoryDTO> categories = FXCollections.observableArrayList();
    private ObservableList<CartItemDTO> cartItems = FXCollections.observableArrayList();
    private ObservableList<OrderDTO> orders = FXCollections.observableArrayList();
    private ObservableList<OrderDTO> sellerOrders = FXCollections.observableArrayList();
    private ObservableList<OrderDTO> allOrders = FXCollections.observableArrayList();
    private ObservableList<UserDTO> allUsers = FXCollections.observableArrayList();
    private ObservableList<UserDTO> clients = FXCollections.observableArrayList();
    private ObservableList<UserDTO> sellers = FXCollections.observableArrayList();
    
    public static void main(String[] args) {
        launch(args);
    }
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Electronics Store - OCSF Client");
        showConnectionDialog();
    }
    
    private void showConnectionDialog() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Connect to Server");
        dialog.setHeaderText("Enter server connection details");
        
        ButtonType connectButtonType = new ButtonType("Connect", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(connectButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField hostField = new TextField("localhost");
        TextField portField = new TextField("5555");
        
        grid.add(new Label("Host:"), 0, 0);
        grid.add(hostField, 1, 0);
        grid.add(new Label("Port:"), 0, 1);
        grid.add(portField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == connectButtonType) {
                return new String[]{hostField.getText(), portField.getText()};
            }
            return null;
        });
        
        Optional<String[]> result = dialog.showAndWait();
        
        result.ifPresentOrElse(
            hostPort -> {
                try {
                    int port = Integer.parseInt(hostPort[1]);
                    client = StoreClient.getInstance(hostPort[0], port);
                    client.connect();
                    setupMainUI();
                    registerMessageHandlers();
                    loadInitialData();
                } catch (Exception e) {
                    showError("Connection Failed", "Could not connect to server: " + e.getMessage());
                    showConnectionDialog();
                }
            },
            () -> Platform.exit()
        );
    }
    
    private void setupMainUI() {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f5f5f5;");
        
        HBox header = createHeader();
        mainLayout.setTop(header);
        
        sidebar = createSidebar();
        mainLayout.setLeft(sidebar);
        
        showProductsView();
        
        HBox statusBar = createStatusBar();
        mainLayout.setBottom(statusBar);
        
        Scene scene = new Scene(mainLayout, 1400, 900);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        primaryStage.setOnCloseRequest(e -> {
            try {
                if (client != null) 
                    client.disconnect();
            } catch (IOException ex) {}
            Platform.exit();
        });
    }
    
    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setPadding(new Insets(15));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #1976D2;");
        
        Label title = new Label("🛒 Electronics Store");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setStyle("-fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        userLabel = new Label("Guest");
        userLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        
        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        loginBtn.setOnAction(e -> showLoginDialog());
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        logoutBtn.setOnAction(e -> handleLogout());
        logoutBtn.setVisible(false);
        
        loginBtn.setId("loginBtn");
        logoutBtn.setId("logoutBtn");
        
        header.getChildren().addAll(title, spacer, userLabel, loginBtn, logoutBtn);
        return header;
    }
    
    private VBox createSidebar() {
        sidebar = new VBox(5);
        sidebar.setPadding(new Insets(10));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #263238;");
        
        Label menuLabel = new Label("MENU");
        menuLabel.setStyle("-fx-text-fill: #90A4AE; -fx-font-size: 12px; -fx-font-weight: bold;");
        menuLabel.setPadding(new Insets(10, 0, 10, 10));
        sidebar.getChildren().add(menuLabel);
        
        addSidebarButton("Browse Products", e -> showProductsView());
        addSidebarButton("Shopping Cart", e -> showCartView());
        
        return sidebar;
    }
    
    private void updateSidebarForRole(String userType) {
        sidebar.getChildren().clear();
        
        Label menuLabel = new Label("MENU");
        menuLabel.setStyle("-fx-text-fill: #90A4AE; -fx-font-size: 12px; -fx-font-weight: bold;");
        menuLabel.setPadding(new Insets(10, 0, 10, 10));
        sidebar.getChildren().add(menuLabel);
        
        if (userType == null || "CLIENT".equals(userType)) {
            addSidebarButton("Browse Products", e -> showProductsView());
            addSidebarButton("Shopping Cart", e -> showCartView());
            
            if ("CLIENT".equals(userType)) {
                addSidebarButton("My Orders", e -> showMyOrdersView());
            }
        }
        
        if ("SELLER".equals(userType)) {
            Label sellerLabel = new Label("SELLER DASHBOARD");
            sellerLabel.setStyle("-fx-text-fill: #90A4AE; -fx-font-size: 12px; -fx-font-weight: bold;");
            sellerLabel.setPadding(new Insets(20, 0, 10, 10));
            sidebar.getChildren().add(sellerLabel);
            
            addSidebarButton("Browse Products", e -> showProductsView());
            addSidebarButton("My Products", e -> showSellerProductsView());
            addSidebarButton("Add Product", e -> showAddProductDialog());
            addSidebarButton("Customer Orders", e -> showSellerOrdersView());
        }
        
        if ("ADMIN".equals(userType)) {
            Label adminLabel = new Label("ADMIN DASHBOARD");
            adminLabel.setStyle("-fx-text-fill: #90A4AE; -fx-font-size: 12px; -fx-font-weight: bold;");
            adminLabel.setPadding(new Insets(20, 0, 10, 10));
            sidebar.getChildren().add(adminLabel);
            
            addSidebarButton("Browse Products", e -> showProductsView());
            addSidebarButton("Manage Users", e -> showManageUsersView());
            addSidebarButton("Manage Sellers", e -> showManageSellersView());
            addSidebarButton("Manage Clients", e -> showManageClientsView());
            addSidebarButton("All Orders", e -> showAllOrdersView());
            addSidebarButton("Manage Categories", e -> showManageCategoriesView());
        }
    }
    
    private void addSidebarButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 15;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #37474F; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 15;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 15;"));
        btn.setOnAction(handler);
        sidebar.getChildren().add(btn);
    }
    
    private HBox createStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #e0e0e0;");
        
        statusLabel = new Label("Connected to server");
        statusLabel.setStyle("-fx-text-fill: #666;");
        statusBar.getChildren().add(statusLabel);
        
        return statusBar;
    }
    
    private void registerMessageHandlers() {
        client.registerHandler(Message.MessageType.GET_ALL_PRODUCTS_RESPONSE, msg -> {
            ProductMessages.GetAllProductsResponse response = (ProductMessages.GetAllProductsResponse) msg;
            Platform.runLater(() -> {
                products.clear();
                products.addAll(response.getProducts());
                statusLabel.setText("Loaded " + products.size() + " products");
            });
        });
        
        client.registerHandler(Message.MessageType.GET_SELLER_PRODUCTS_RESPONSE, msg -> {
            ProductMessages.GetSellerProductsResponse response = (ProductMessages.GetSellerProductsResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    sellerProducts.clear();
                    sellerProducts.addAll(response.getProducts());
                } else {
                    showError("Error", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.ADD_PRODUCT_RESPONSE, msg -> {
            ProductMessages.AddProductResponse response = (ProductMessages.AddProductResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", "Product added successfully!");
                    refreshSellerProducts();
                    refreshProducts();
                } else {
                    showError("Error", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.REMOVE_PRODUCT_RESPONSE, msg -> {
            ProductMessages.RemoveProductResponse response = (ProductMessages.RemoveProductResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", response.getMessage());
                    refreshSellerProducts();
                    refreshProducts();
                } else {
                    showError("Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_ALL_CATEGORIES_RESPONSE, msg -> {
            CategoryMessages.GetAllCategoriesResponse response = (CategoryMessages.GetAllCategoriesResponse) msg;
            Platform.runLater(() -> {
                categories.clear();
                categories.addAll(response.getCategories());
            });
        });
        
        client.registerHandler(Message.MessageType.ADD_CATEGORY_RESPONSE, msg -> {
            CategoryMessages.AddCategoryResponse response = (CategoryMessages.AddCategoryResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", "Category added successfully!");
                    refreshCategories();
                } else {
                    showError("Error", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.DELETE_CATEGORY_RESPONSE, msg -> {
            CategoryMessages.DeleteCategoryResponse response = (CategoryMessages.DeleteCategoryResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", response.getMessage());
                    refreshCategories();
                } else {
                    showError("Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_CART_RESPONSE, msg -> {
            CartMessages.GetCartResponse response = (CartMessages.GetCartResponse) msg;
            Platform.runLater(() -> {
                cartItems.clear();
                cartItems.addAll(response.getItems());
            });
        });
        
        client.registerHandler(Message.MessageType.ADD_TO_CART_RESPONSE, msg -> {
            CartMessages.AddToCartResponse response = (CartMessages.AddToCartResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    statusLabel.setText(response.getMessage());
                    refreshCart();
                } else {
                    showError("Cart Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.REMOVE_FROM_CART_RESPONSE, msg -> {
            CartMessages.RemoveFromCartResponse response = (CartMessages.RemoveFromCartResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    statusLabel.setText(response.getMessage());
                    refreshCart();
                } else {
                    showError("Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_MY_ORDERS_RESPONSE, msg -> {
            OrderMessages.GetMyOrdersResponse response = (OrderMessages.GetMyOrdersResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    orders.clear();
                    orders.addAll(response.getOrders());
                } else {
                    showError("Error", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_SELLER_ORDERS_RESPONSE, msg -> {
            OrderMessages.GetSellerOrdersResponse response = (OrderMessages.GetSellerOrdersResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    sellerOrders.clear();
                    sellerOrders.addAll(response.getOrders());
                } else {
                    showError("Error", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_ALL_ORDERS_RESPONSE, msg -> {
            OrderMessages.GetAllOrdersResponse response = (OrderMessages.GetAllOrdersResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    allOrders.clear();
                    allOrders.addAll(response.getOrders());
                } else {
                    showError("Error", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.PLACE_ORDER_RESPONSE, msg -> {
            OrderMessages.PlaceOrderResponse response = (OrderMessages.PlaceOrderResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Order Placed", response.getMessage());
                    refreshCart();
                    refreshMyOrders();
                } else {
                    showError("Order Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.CANCEL_ORDER_RESPONSE, msg -> {
            OrderMessages.CancelOrderResponse response = (OrderMessages.CancelOrderResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", response.getMessage());
                    refreshMyOrders();
                } else {
                    showError("Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.UPDATE_ORDER_STATUS_RESPONSE, msg -> {
            OrderMessages.UpdateOrderStatusResponse response = (OrderMessages.UpdateOrderStatusResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", response.getMessage());
                    refreshSellerOrders();
                } else {
                    showError("Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_ALL_USERS_RESPONSE, msg -> {
            UserMessages.GetAllUsersResponse response = (UserMessages.GetAllUsersResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    allUsers.clear();
                    allUsers.addAll(response.getUsers());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_ALL_CLIENTS_RESPONSE, msg -> {
            UserMessages.GetAllClientsResponse response = (UserMessages.GetAllClientsResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    clients.clear();
                    clients.addAll(response.getClients());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.GET_ALL_SELLERS_RESPONSE, msg -> {
            UserMessages.GetAllSellersResponse response = (UserMessages.GetAllSellersResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    sellers.clear();
                    sellers.addAll(response.getSellers());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.CREATE_SELLER_RESPONSE, msg -> {
            UserMessages.CreateSellerResponse response = (UserMessages.CreateSellerResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", response.getMessage());
                    refreshSellers();
                } else {
                    showError("Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.DELETE_USER_RESPONSE, msg -> {
            UserMessages.DeleteUserResponse response = (UserMessages.DeleteUserResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showInfo("Success", response.getMessage());
                    refreshAllUsers();
                    refreshClients();
                    refreshSellers();
                } else {
                    showError("Error", response.getMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.LOGIN_RESPONSE, msg -> {
            AuthMessages.LoginResponse response = (AuthMessages.LoginResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    updateUIForUser(response.getUser());
                    statusLabel.setText("Logged in as " + response.getUser().getUsername());
                    refreshCart();
                } else {
                    showError("Login Failed", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.REGISTER_RESPONSE, msg -> {
            AuthMessages.RegisterResponse response = (AuthMessages.RegisterResponse) msg;
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    updateUIForUser(response.getUser());
                    statusLabel.setText("Registered and logged in");
                    refreshCart();
                } else {
                    showError("Registration Failed", response.getErrorMessage());
                }
            });
        });
        
        client.registerHandler(Message.MessageType.LOGOUT_RESPONSE, msg -> {
            Platform.runLater(() -> {
                updateUIForUser(null);
                statusLabel.setText("Logged out");
                showProductsView();
                refreshCart();
            });
        });
        
        client.registerHandler(Message.MessageType.ERROR_RESPONSE, msg -> {
            ErrorResponse error = (ErrorResponse) msg;
            Platform.runLater(() -> showError("Server Error", error.getErrorMessage()));
        });
    }
    
    private void loadInitialData() {
        try {
            client.getAllProducts();
            client.getAllCategories();
            client.getCart();
        } catch (IOException e) {
            showError("Load Error", "Failed to load data: " + e.getMessage());
        }
    }
    
    private void showProductsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("Browse Products");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        HBox filterBar = new HBox(15);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(10));
        filterBar.setStyle("-fx-background-color: white; -fx-background-radius: 5;");
        
        ComboBox<CategoryDTO> categoryFilter = new ComboBox<>(categories);
        categoryFilter.setPromptText("All Categories");
        categoryFilter.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(CategoryDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        categoryFilter.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(CategoryDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "All Categories" : item.getName());
            }
        });
        
        ComboBox<String> sortOrder = new ComboBox<>();
        sortOrder.getItems().addAll("Default", "Price: Low to High", "Price: High to Low");
        sortOrder.setValue("Default");
        
        Button applyFilter = new Button("Apply Filters");
        applyFilter.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white;");
        applyFilter.setOnAction(e -> {
            try {
                CategoryDTO cat = categoryFilter.getValue();
                String sort = sortOrder.getValue();
                Long categoryId = cat != null ? cat.getId() : null;
                String sortStr = null;
                if ("Price: Low to High".equals(sort)) sortStr = "price_asc";
                else if ("Price: High to Low".equals(sort)) sortStr = "price_desc";
                client.getAllProducts(sortStr, categoryId);
            } catch (IOException ex) {
                showError("Error", ex.getMessage());
            }
        });
        
        Button clearFilter = new Button("Clear");
        clearFilter.setOnAction(e -> {
            categoryFilter.setValue(null);
            sortOrder.setValue("Default");
            refreshProducts();
        });
        
        filterBar.getChildren().addAll(
            new Label("Category:"), categoryFilter,
            new Label("Sort:"), sortOrder,
            applyFilter, clearFilter
        );
        
        TableView<ProductDTO> table = createProductTable(true);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, filterBar, table);
        mainLayout.setCenter(view);
    }
    
    private TableView<ProductDTO> createProductTable(boolean showAddToCart) {
        TableView<ProductDTO> table = new TableView<>(products);
        table.setStyle("-fx-background-color: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        
        TableColumn<ProductDTO, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);
        
        TableColumn<ProductDTO, String> imageCol = new TableColumn<>("Image");
        imageCol.setCellValueFactory(new PropertyValueFactory<>("imageUrl"));
        imageCol.setPrefWidth(70);
        imageCol.setCellFactory(col -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitWidth(50);
                imageView.setFitHeight(50);
                imageView.setPreserveRatio(true);
            }
            @Override
            protected void updateItem(String url, boolean empty) {
                super.updateItem(url, empty);
                if (empty || url == null || url.trim().isEmpty()) {
                    setGraphic(null);
                } else {
                    try {
                        Image image = new Image(url, 50, 50, true, true, true);
                        imageView.setImage(image);
                        setGraphic(imageView);
                    } catch (Exception e) {
                        setGraphic(null); 
                    }
                }
            }
        });
        
        TableColumn<ProductDTO, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);
        
        TableColumn<ProductDTO, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(250);
        
        TableColumn<ProductDTO, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        categoryCol.setPrefWidth(120);
        
        TableColumn<ProductDTO, BigDecimal> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "$" + item.toString());
            }
        });
        priceCol.setPrefWidth(100);
        
        TableColumn<ProductDTO, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        stockCol.setPrefWidth(80);
        
        TableColumn<ProductDTO, String> sellerCol = new TableColumn<>("Seller");
        sellerCol.setCellValueFactory(new PropertyValueFactory<>("sellerName"));
        sellerCol.setPrefWidth(120);
        
        table.getColumns().add(idCol);
        table.getColumns().add(imageCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(descCol);
        table.getColumns().add(categoryCol);
        table.getColumns().add(priceCol);
        table.getColumns().add(stockCol);
        table.getColumns().add(sellerCol);
        
        if (showAddToCart) {
            UserDTO currentUser = client.getCurrentUserDTO();
            boolean canAddToCart = currentUser == null || "CLIENT".equals(currentUser.getUserType());
            
            if (canAddToCart) {
                TableColumn<ProductDTO, Void> actionCol = new TableColumn<>("Action");
                actionCol.setPrefWidth(120);
                actionCol.setCellFactory(col -> new TableCell<>() {
                    private final Button addBtn = new Button("Add to Cart");
                    {
                        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                        addBtn.setOnAction(e -> {
                            ProductDTO product = getTableView().getItems().get(getIndex());
                            showAddToCartDialog(product);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            ProductDTO product = getTableView().getItems().get(getIndex());
                            addBtn.setDisable(product.getStockQuantity() <= 0);
                            setGraphic(addBtn);
                        }
                    }
                });
                table.getColumns().add(actionCol);
            }
        }
        
        return table;
    }
    
    
    private void showSellerProductsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("My Products");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        HBox toolbar = new HBox(10);
        Button addBtn = new Button("Add New Product");
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        addBtn.setOnAction(e -> showAddProductDialog());
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshSellerProducts());
        
        toolbar.getChildren().addAll(addBtn, refreshBtn);
        
        TableView<ProductDTO> table = new TableView<>(sellerProducts);
        table.setStyle("-fx-background-color: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        
        TableColumn<ProductDTO, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<ProductDTO, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        
        TableColumn<ProductDTO, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        
        TableColumn<ProductDTO, BigDecimal> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "$" + item.toString());
            }
        });
        
        TableColumn<ProductDTO, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        
        TableColumn<ProductDTO, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("🗑 Delete");
            {
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                deleteBtn.setOnAction(e -> {
                    ProductDTO product = getTableView().getItems().get(getIndex());
                    confirmAndDeleteProduct(product);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
        
        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(categoryCol);
        table.getColumns().add(priceCol);
        table.getColumns().add(stockCol);
        table.getColumns().add(actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, toolbar, table);
        mainLayout.setCenter(view);
        
        refreshSellerProducts();
    }
    
    private void showAddProductDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Product");
        dialog.setHeaderText("Enter product details");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nameField = new TextField();
        TextArea descField = new TextArea();
        descField.setPrefRowCount(3);
        TextField priceField = new TextField();
        TextField stockField = new TextField();
        ComboBox<CategoryDTO> categoryBox = new ComboBox<>(categories);
        categoryBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(CategoryDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        categoryBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(CategoryDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        TextField imageUrlField = new TextField();
        
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Price:"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Stock:"), 0, 3);
        grid.add(stockField, 1, 3);
        grid.add(new Label("Category:"), 0, 4);
        grid.add(categoryBox, 1, 4);
        grid.add(new Label("Image URL:"), 0, 5);
        grid.add(imageUrlField, 1, 5);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType addButton = new ButtonType("Add Product", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);
        
        dialog.setResultConverter(btn -> {
            if (btn == addButton) {
                try {
                    BigDecimal price = new BigDecimal(priceField.getText());
                    Integer stock = Integer.parseInt(stockField.getText());
                    CategoryDTO category = categoryBox.getValue();
                    
                    if (category == null) {
                        showError("Validation Error", "Please select a category");
                        return null;
                    }
                    
                    client.addProduct(
                        nameField.getText(),
                        descField.getText(),
                        price,
                        stock,
                        category.getId(),
                        imageUrlField.getText()
                    );
                } catch (NumberFormatException ex) {
                    showError("Validation Error", "Invalid price or stock value");
                } catch (IOException ex) {
                    showError("Error", ex.getMessage());
                }
            }
            return null;
        });
        
        dialog.showAndWait();
    }
    
    private void confirmAndDeleteProduct(ProductDTO product) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Product");
        confirm.setContentText("Are you sure you want to delete '" + product.getName() + "'?");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    client.removeProduct(product.getId());
                } catch (IOException e) {
                    showError("Error", e.getMessage());
                }
            }
        });
    }
    
    private void showSellerOrdersView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("Customer Orders (for my products)");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshSellerOrders());
        
        TableView<OrderDTO> table = createSellerOrderTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, refreshBtn, table);
        mainLayout.setCenter(view);
        
        refreshSellerOrders();
    }
    
    private TableView<OrderDTO> createSellerOrderTable() {
        TableView<OrderDTO> table = new TableView<>(sellerOrders);
        table.setStyle("-fx-background-color: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        
        TableColumn<OrderDTO, Long> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<OrderDTO, String> userCol = new TableColumn<>("Customer");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        
        TableColumn<OrderDTO, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        
        TableColumn<OrderDTO, BigDecimal> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        totalCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "$" + item.toString());
            }
        });
        
        TableColumn<OrderDTO, String> statusCol = new TableColumn<>("Current Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "PENDING" -> setStyle("-fx-text-fill: #FF9800; -fx-font-weight: bold;");
                        case "CONFIRMED" -> setStyle("-fx-text-fill: #2196F3; -fx-font-weight: bold;");
                        case "DELIVERED" -> setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
                        case "CANCELLED" -> setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });
        
        TableColumn<OrderDTO, Void> actionCol = new TableColumn<>("Update Status");
        actionCol.setPrefWidth(200);
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final ComboBox<String> statusCombo = new ComboBox<>();
            private final Button updateBtn = new Button("Update");
            private final HBox container = new HBox(5);
            
            {
                statusCombo.getItems().addAll("PENDING", "CONFIRMED", "DELIVERED", "CANCELLED");
                statusCombo.setPrefWidth(100);
                updateBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white;");
                updateBtn.setOnAction(e -> {
                    OrderDTO order = getTableView().getItems().get(getIndex());
                    String newStatus = statusCombo.getValue();
                    if (newStatus != null && !newStatus.equals(order.getStatus())) {
                        try {
                            client.updateOrderStatus(order.getId(), newStatus);
                        } catch (IOException ex) {
                            showError("Error", ex.getMessage());
                        }
                    }
                });
                container.setAlignment(Pos.CENTER);
                container.getChildren().addAll(statusCombo, updateBtn);
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    OrderDTO order = getTableView().getItems().get(getIndex());
                    boolean canUpdate = !"CANCELLED".equals(order.getStatus()) && !"DELIVERED".equals(order.getStatus());
                    statusCombo.setValue(order.getStatus());
                    statusCombo.setDisable(!canUpdate);
                    updateBtn.setDisable(!canUpdate);
                    setGraphic(container);
                }
            }
        });
        
        table.getColumns().add(idCol);
        table.getColumns().add(userCol);
        table.getColumns().add(dateCol);
        table.getColumns().add(totalCol);
        table.getColumns().add(statusCol);
        table.getColumns().add(actionCol);
        return table;
    }
    
    private void showCartView() {
        UserDTO currentUser = client.getCurrentUserDTO();
        if (currentUser != null && !"CLIENT".equals(currentUser.getUserType())) {
            showError("Access Denied", "Only guests and clients can use the shopping cart.");
            return;
        }
        
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("Shopping Cart");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        TableView<CartItemDTO> table = new TableView<>(cartItems);
        table.setStyle("-fx-background-color: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        
        TableColumn<CartItemDTO, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        nameCol.setPrefWidth(250);
        
        TableColumn<CartItemDTO, BigDecimal> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("productPrice"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "$" + item.toString());
            }
        });
        
        TableColumn<CartItemDTO, Integer> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        
        TableColumn<CartItemDTO, BigDecimal> subtotalCol = new TableColumn<>("Subtotal");
        subtotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        subtotalCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "$" + item.toString());
            }
        });
        
        TableColumn<CartItemDTO, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button removeBtn = new Button("🗑 Remove");
            {
                removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                removeBtn.setOnAction(e -> {
                    CartItemDTO item = getTableView().getItems().get(getIndex());
                    try {
                        client.removeFromCart(item.getId());
                    } catch (IOException ex) {
                        showError("Error", ex.getMessage());
                    }
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : removeBtn);
            }
        });
        
        table.getColumns().add(nameCol);
        table.getColumns().add(priceCol);
        table.getColumns().add(qtyCol);
        table.getColumns().add(subtotalCol);
        table.getColumns().add(actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        HBox bottomBar = new HBox(20);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setPadding(new Insets(15));
        bottomBar.setStyle("-fx-background-color: white; -fx-background-radius: 5;");
        
        BigDecimal total = cartItems.stream()
            .map(CartItemDTO::getSubtotal)
            .filter(s -> s != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Label totalLabel = new Label("Total: $" + total);
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        Button checkoutBtn = new Button("Checkout");
        checkoutBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20;");
        checkoutBtn.setOnAction(e -> handleCheckout());
        checkoutBtn.setDisable(cartItems.isEmpty());
        
        bottomBar.getChildren().addAll(totalLabel, checkoutBtn);
        
        view.getChildren().addAll(title, table, bottomBar);
        mainLayout.setCenter(view);
        
        refreshCart();
    }
    
    private void showMyOrdersView() {
        if (!client.isLoggedIn()) {
            showError("Login Required", "Please login to view your orders.");
            return;
        }
        
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("My Orders");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> refreshMyOrders());
        
        TableView<OrderDTO> table = createOrderTable(orders, true);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, refreshBtn, table);
        mainLayout.setCenter(view);
        
        refreshMyOrders();
    }
    
    private TableView<OrderDTO> createOrderTable(ObservableList<OrderDTO> orderList, boolean showCancel) {
        TableView<OrderDTO> table = new TableView<>(orderList);
        table.setStyle("-fx-background-color: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        
        TableColumn<OrderDTO, Long> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<OrderDTO, String> userCol = new TableColumn<>("Customer");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        
        TableColumn<OrderDTO, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        
        TableColumn<OrderDTO, BigDecimal> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        totalCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "$" + item.toString());
            }
        });
        
        TableColumn<OrderDTO, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "PENDING" -> setStyle("-fx-text-fill: #FF9800;");
                        case "CONFIRMED" -> setStyle("-fx-text-fill: #2196F3;");
                        case "DELIVERED" -> setStyle("-fx-text-fill: #4CAF50;");
                        case "CANCELLED" -> setStyle("-fx-text-fill: #f44336;");
                        default -> setStyle("");
                    }
                }
            }
        });
        
        table.getColumns().add(idCol);
        table.getColumns().add(userCol);
        table.getColumns().add(dateCol);
        table.getColumns().add(totalCol);
        table.getColumns().add(statusCol);
        
        if (showCancel) {
            TableColumn<OrderDTO, Void> actionCol = new TableColumn<>("Action");
            actionCol.setCellFactory(col -> new TableCell<>() {
                private final Button cancelBtn = new Button("Cancel");
                {
                    cancelBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                    cancelBtn.setOnAction(e -> {
                        OrderDTO order = getTableView().getItems().get(getIndex());
                        try {
                            client.cancelOrder(order.getId());
                        } catch (IOException ex) {
                            showError("Error", ex.getMessage());
                        }
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        OrderDTO order = getTableView().getItems().get(getIndex());
                        cancelBtn.setDisable(!"PENDING".equals(order.getStatus()));
                        setGraphic(cancelBtn);
                    }
                }
            });
            table.getColumns().add(actionCol);
        }
        
        return table;
    }
    
    private void showManageUsersView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("Manage All Users");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshAllUsers());
        
        TableView<UserDTO> table = createUserTable(allUsers);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, refreshBtn, table);
        mainLayout.setCenter(view);
        
        refreshAllUsers();
    }
    
    private void showManageClientsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("Manage Clients");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshClients());
        
        TableView<UserDTO> table = createUserTable(clients);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, refreshBtn, table);
        mainLayout.setCenter(view);
        
        refreshClients();
    }
    
    private void showManageSellersView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("Manage Sellers");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        HBox toolbar = new HBox(10);
        Button addBtn = new Button("Create Seller Account");
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        addBtn.setOnAction(e -> showCreateSellerDialog());
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshSellers());
        
        toolbar.getChildren().addAll(addBtn, refreshBtn);
        
        TableView<UserDTO> table = createUserTable(sellers);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, toolbar, table);
        mainLayout.setCenter(view);
        
        refreshSellers();
    }
    
    private TableView<UserDTO> createUserTable(ObservableList<UserDTO> userList) {
        TableView<UserDTO> table = new TableView<>(userList);
        table.setStyle("-fx-background-color: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        
        TableColumn<UserDTO, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<UserDTO, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        
        TableColumn<UserDTO, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        TableColumn<UserDTO, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("userType"));
        
        TableColumn<UserDTO, String> createdCol = new TableColumn<>("Created");
        createdCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        
        TableColumn<UserDTO, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("🗑 Delete");
            {
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                deleteBtn.setOnAction(e -> {
                    UserDTO user = getTableView().getItems().get(getIndex());
                    confirmAndDeleteUser(user);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    UserDTO user = getTableView().getItems().get(getIndex());
                    UserDTO currentUser = client.getCurrentUserDTO();
                    deleteBtn.setDisable(
                        "ADMIN".equals(user.getUserType()) || 
                        (currentUser != null && currentUser.getId().equals(user.getId()))
                    );
                    setGraphic(deleteBtn);
                }
            }
        });
        
        table.getColumns().add(idCol);
        table.getColumns().add(usernameCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(createdCol);
        table.getColumns().add(actionCol);
        return table;
    }
    
    private void showCreateSellerDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Create Seller Account");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField usernameField = new TextField();
        TextField emailField = new TextField();
        PasswordField passwordField = new PasswordField();
        
        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Password:"), 0, 2);
        grid.add(passwordField, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType createBtn = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createBtn, ButtonType.CANCEL);
        
        dialog.setResultConverter(btn -> {
            if (btn == createBtn) {
                try {
                    client.createSeller(usernameField.getText(), emailField.getText(), passwordField.getText());
                } catch (IOException ex) {
                    showError("Error", ex.getMessage());
                }
            }
            return null;
        });
        
        dialog.showAndWait();
    }
    
    private void confirmAndDeleteUser(UserDTO user) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete User");
        confirm.setContentText("Are you sure you want to delete user '" + user.getUsername() + "'?");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    client.deleteUser(user.getId());
                } catch (IOException e) {
                    showError("Error", e.getMessage());
                }
            }
        });
    }
    
    private void showAllOrdersView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("All Orders");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshAllOrders());
        
        TableView<OrderDTO> table = createOrderTable(allOrders, false);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, refreshBtn, table);
        mainLayout.setCenter(view);
        
        refreshAllOrders();
    }
    
    private void showManageCategoriesView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(20));
        
        Label title = new Label("Manage Categories");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        
        HBox toolbar = new HBox(10);
        Button addBtn = new Button("Add Category");
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        addBtn.setOnAction(e -> showAddCategoryDialog());
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshCategories());
        
        toolbar.getChildren().addAll(addBtn, refreshBtn);
        
        TableView<CategoryDTO> table = new TableView<>(categories);
        table.setStyle("-fx-background-color: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        
        TableColumn<CategoryDTO, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<CategoryDTO, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        
        TableColumn<CategoryDTO, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        
        TableColumn<CategoryDTO, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("🗑 Delete");
            {
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                deleteBtn.setOnAction(e -> {
                    CategoryDTO category = getTableView().getItems().get(getIndex());
                    confirmAndDeleteCategory(category);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
        
        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(descCol);
        table.getColumns().add(actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);
        
        view.getChildren().addAll(title, toolbar, table);
        mainLayout.setCenter(view);
        
        refreshCategories();
    }
    
    private void confirmAndDeleteCategory(CategoryDTO category) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Category");
        confirm.setContentText("Are you sure you want to delete category '" + category.getName() + "'?\n\nNote: This will fail if products are assigned to this category.");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    client.deleteCategory(category.getId());
                } catch (IOException e) {
                    showError("Error", e.getMessage());
                }
            }
        });
    }
    
    private void showAddCategoryDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add Category");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField nameField = new TextField();
        TextArea descField = new TextArea();
        descField.setPrefRowCount(3);
        
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType addBtn = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtn, ButtonType.CANCEL);
        
        dialog.setResultConverter(btn -> {
            if (btn == addBtn) {
                try {
                    client.addCategory(nameField.getText(), descField.getText());
                } catch (IOException ex) {
                    showError("Error", ex.getMessage());
                }
            }
            return null;
        });
        
        dialog.showAndWait();
    }
    
    private void showLoginDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Login / Register");
        
        TabPane tabPane = new TabPane();
        
        Tab loginTab = new Tab("Login");
        loginTab.setClosable(false);
        GridPane loginGrid = new GridPane();
        loginGrid.setHgap(10);
        loginGrid.setVgap(10);
        loginGrid.setPadding(new Insets(20));
        
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #1976D2; -fx-text-fill: white;");
        
        loginGrid.add(new Label("Username:"), 0, 0);
        loginGrid.add(usernameField, 1, 0);
        loginGrid.add(new Label("Password:"), 0, 1);
        loginGrid.add(passwordField, 1, 1);
        loginGrid.add(loginBtn, 1, 2);
        
        loginBtn.setOnAction(e -> {
            try {
                client.login(usernameField.getText(), passwordField.getText());
                dialog.close();
            } catch (IOException ex) {
                showError("Login Error", ex.getMessage());
            }
        });
        
        loginTab.setContent(loginGrid);
        
        Tab registerTab = new Tab("Register");
        registerTab.setClosable(false);
        GridPane registerGrid = new GridPane();
        registerGrid.setHgap(10);
        registerGrid.setVgap(10);
        registerGrid.setPadding(new Insets(20));
        
        TextField regUsernameField = new TextField();
        TextField regEmailField = new TextField();
        PasswordField regPasswordField = new PasswordField();
        Button registerBtn = new Button("Register");
        registerBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        
        registerGrid.add(new Label("Username:"), 0, 0);
        registerGrid.add(regUsernameField, 1, 0);
        registerGrid.add(new Label("Email:"), 0, 1);
        registerGrid.add(regEmailField, 1, 1);
        registerGrid.add(new Label("Password:"), 0, 2);
        registerGrid.add(regPasswordField, 1, 2);
        registerGrid.add(registerBtn, 1, 3);
        
        registerBtn.setOnAction(e -> {
            try {
                client.register(regUsernameField.getText(), regEmailField.getText(), regPasswordField.getText());
                dialog.close();
            } catch (IOException ex) {
                showError("Register Error", ex.getMessage());
            }
        });
        
        registerTab.setContent(registerGrid);
        
        tabPane.getTabs().addAll(loginTab, registerTab);
        
        dialog.getDialogPane().setContent(tabPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);
        
        dialog.showAndWait();
    }
    
    private void showAddToCartDialog(ProductDTO product) {
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Add to Cart");
        dialog.setHeaderText("Add " + product.getName() + " to cart");
        dialog.setContentText("Quantity (max " + product.getStockQuantity() + "):");
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(qtyStr -> {
            try {
                int quantity = Integer.parseInt(qtyStr);
                if (quantity > 0 && quantity <= product.getStockQuantity()) {
                    client.addToCart(product.getId(), quantity);
                } else {
                    showError("Invalid Quantity", "Please enter a quantity between 1 and " + product.getStockQuantity());
                }
            } catch (NumberFormatException e) {
                showError("Invalid Input", "Please enter a valid number");
            } catch (IOException e) {
                showError("Cart Error", e.getMessage());
            }
        });
    }
    
    private void handleCheckout() {
        if (!client.isLoggedIn()) {
            showError("Login Required", "Please login to place an order");
            showLoginDialog();
            return;
        }
        
        UserDTO currentUser = client.getCurrentUserDTO();
        if (!"CLIENT".equals(currentUser.getUserType())) {
            showError("Access Denied", "Only clients can place orders");
            return;
        }
        
        try {
            client.placeOrder("Default Address");
        } catch (IOException e) {
            showError("Checkout Error", e.getMessage());
        }
    }
    
    private void handleLogout() {
        try {
            client.logout();
        } catch (IOException e) {
            showError("Logout Error", e.getMessage());
        }
    }
    
    private void updateUIForUser(UserDTO user) {
        HBox header = (HBox) mainLayout.getTop();
        Button loginBtn = (Button) header.lookup("#loginBtn");
        Button logoutBtn = (Button) header.lookup("#logoutBtn");
        
        if (user != null) {
            userLabel.setText(user.getUsername() + " (" + user.getUserType() + ")");
            if (loginBtn != null) loginBtn.setVisible(false);
            if (logoutBtn != null) logoutBtn.setVisible(true);
            updateSidebarForRole(user.getUserType());
        } else {
            userLabel.setText("Guest");
            if (loginBtn != null) loginBtn.setVisible(true);
            if (logoutBtn != null) logoutBtn.setVisible(false);
            updateSidebarForRole(null);
        }
        
        showProductsView();
    }
    
    private void refreshProducts() {
        try { client.getAllProducts(); } catch (IOException e) {}
    }
    
    private void refreshSellerProducts() {
        try { client.getSellerProducts(); } catch (IOException e) {}
    }
    
    private void refreshCategories() {
        try { client.getAllCategories(); } catch (IOException e) {}
    }
    
    private void refreshCart() {
        try { client.getCart(); } catch (IOException e) {}
    }
    
    private void refreshMyOrders() {
        if (client.isLoggedIn()) {
            try { client.getMyOrders(); } catch (IOException e) {}
        }
    }
    
    private void refreshSellerOrders() {
        try { client.getSellerOrders(); } catch (IOException e) {}
    }
    
    private void refreshAllOrders() {
        try { client.getAllOrders(); } catch (IOException e) {}
    }
    
    private void refreshAllUsers() {
        try { client.getAllUsers(); } catch (IOException e) {}
    }
    
    private void refreshClients() {
        try { client.getAllClients(); } catch (IOException e) {}
    }
    
    private void refreshSellers() {
        try { client.getAllSellers(); } catch (IOException e) {}
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
