package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ResourceBundle;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.ComboBox;

public class MainController implements Initializable {

    @FXML private Label balanceLabel;
    @FXML private Label incomeLabel;
    @FXML private Label expenseLabel;

    @FXML private TableView<Transactions> transactionTable;
    @FXML private TableColumn<Transactions, String> dateColumn;
    @FXML private TableColumn<Transactions, String> descriptionColumn;
    @FXML private TableColumn<Transactions, String> categoryColumn;
    @FXML private TableColumn<Transactions, Double> amountColumn;
    @FXML private TableColumn<Transactions, String> typeColumn;

    @FXML private TextField amountField;
    @FXML private TextField descriptionField;
    @FXML private ComboBox<String> categoryField;
    @FXML private TextField dateField;
    @FXML private ChoiceBox<String> typeChoice;

    @FXML private PieChart spendingChart;

    private ObservableList<Transactions> transactions = FXCollections.observableArrayList();
    private DatabaseHandler  databaseHandler = new DatabaseHandler();





    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        typeChoice.setItems(FXCollections.observableArrayList("Income", "Expense"));
        transactionTable.setItems(transactions);
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        typeColumn.setCellValueFactory(cellData -> {
            boolean income = cellData.getValue().isIncome();
            return new javafx.beans.property.SimpleStringProperty(income ? "Income" : "Expense");
        });


        descriptionColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTooltip(new Tooltip(item));
                }
            }
        });

        categoryColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTooltip(new Tooltip(item));
                }
            }
        });


        TableColumn<Transactions, Void> deleteColumn = new TableColumn<>("Action");
        deleteColumn.setCellFactory(col -> new TableCell<Transactions, Void>() {
            private final Button deleteButton = new Button("Delete");

            {
                deleteButton.getStyleClass().add("delete-button");
                deleteColumn.setPrefWidth(120);
                deleteButton.setOnAction(e -> {
                    Transactions t = getTableView().getItems().get(getIndex());
                    transactions.remove(t);
                    databaseHandler.deleteTransaction(t.getId());
                    updateSummary();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });

        transactionTable.getColumns().add(deleteColumn);

        transactions.addAll(databaseHandler.loadTransactions());
        updateSummary();
        updateChart();
        updateCategoryDropdown();
    }





    @FXML
    private void handleAddTransaction() {
        try {
            String amountInText = amountField.getText();
            String description = descriptionField.getText();
            String category = categoryField.getValue();
            String date = dateField.getText();
            String type = typeChoice.getValue();

            if (amountInText.isEmpty() || description.isEmpty() || category.isEmpty() || date.isEmpty() || type == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid Or Empty Fields");
                alert.setHeaderText(null);
                alert.setContentText("Enter All Fields");
                alert.showAndWait();

                return;
            }
            boolean isIncome = type.equals("Income");
            Double amount = Double.parseDouble(amountInText);


            Transactions transaction = new Transactions(amount, description, date, category, isIncome);

            transactions.add(transaction);
            databaseHandler.saveTransaction(transaction);

            amountField.setText("");
            descriptionField.setText("");
            categoryField.setValue("");
            dateField.setText("");
            typeChoice.setValue(null);

            updateSummary();
            updateCategoryDropdown();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }




    private void updateSummary(){
        double totalIncome = 0;
        double totalExpenses = 0;

        for (Transactions t : transactions){
            if(t.isIncome()){
                totalIncome += t.getAmount();
            }else{
                totalExpenses += t.getAmount();
            }
        }

        double balance =  totalIncome - totalExpenses;

        balanceLabel.setText(String.format("Balance: %.2f/-", balance));
        incomeLabel.setText(String.format("Income: %.2f/-", totalIncome));
        expenseLabel.setText(String.format("Expenses: %.2f/-", totalExpenses));
        updateChart();
    }

    private void updateChart(){
        HashMap<String, Double> categoryTotals = new HashMap<>();
        for (Transactions t : transactions){
            if(!t.isIncome()){
                double current = categoryTotals.getOrDefault(t.getCategory(), 0.0);
                categoryTotals.put(t.getCategory(), current + t.getAmount());
            }
        }

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        for (HashMap.Entry<String, Double> entry : categoryTotals.entrySet()) {
            chartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
        spendingChart.setData(chartData);
    }

    private void updateCategoryDropdown(){
        HashSet<String> categories = new HashSet<>();
        for (Transactions t : transactions){
            categories.add(t.getCategory());
        }
        categoryField.setItems(FXCollections.observableArrayList(categories));
    }
}