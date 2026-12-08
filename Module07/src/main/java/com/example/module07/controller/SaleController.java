package com.example.module07.controller;

import com.example.module07.model.Book;
import com.example.module07.model.Customer;
import com.example.module07.model.Sale;
import com.example.module07.service.BookService;
import com.example.module07.service.CustomerService;
import com.example.module07.service.SaleService;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class SaleController {

    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private ComboBox<Book> bookComboBox;
    @FXML private TextField quantityField;
    @FXML private DatePicker saleDatePicker;

    @FXML private TableView<Sale> saleTable;
    @FXML private TableColumn<Sale, String> customerColumn;
    @FXML private TableColumn<Sale, String> bookColumn;
    @FXML private TableColumn<Sale, Integer> quantityColumn;
    @FXML private TableColumn<Sale, Double> totalPriceColumn;
    @FXML private TableColumn<Sale, LocalDate> dateColumn;

    private final SaleService saleService = new SaleService();
    private final CustomerService customerService = new CustomerService();
    private final BookService bookService = new BookService();

    @FXML
    public void initialize() {
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        bookColumn.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("saleDate"));

        // Agar ComboBox menampilkan nama pelanggan dan judul buku
        customerComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Customer customer) {
                return customer == null ? "" : customer.getName();
            }

            @Override
            public Customer fromString(String string) {
                return null;
            }
        });

        bookComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Book book) {
                return book == null ? "" : book.getTitle();
            }

            @Override
            public Book fromString(String string) {
                return null;
            }
        });

        refreshData();

        saleTable.getSelectionModel().selectedItemProperty().addListener(
                (ObservableValue<? extends Sale> obs, Sale oldSelection, Sale selectedSale) -> {
                    if (selectedSale != null) {
                        customerComboBox.getItems().stream()
                                .filter(c -> c.getCustomerId() == selectedSale.getCustomerId())
                                .findFirst()
                                .ifPresent(customerComboBox::setValue);

                        bookComboBox.getItems().stream()
                                .filter(b -> b.getBookId() == selectedSale.getBookId())
                                .findFirst()
                                .ifPresent(bookComboBox::setValue);

                        quantityField.setText(String.valueOf(selectedSale.getQuantity()));
                        saleDatePicker.setValue(selectedSale.getSaleDate());
                    }
                }
        );
    }

    // Dipanggil MainController saat tab Penjualan dibuka, agar data pelanggan dan buku selalu terbaru
    public void refreshData() {
        customerComboBox.setItems(customerService.findAllCustomers());
        bookComboBox.setItems(bookService.findAllBooks());
        loadSales();
    }

    private void loadSales() {
        saleTable.setItems(saleService.findAllSales());
    }

    private void clearFields() {
        customerComboBox.setValue(null);
        bookComboBox.setValue(null);
        quantityField.clear();
        saleDatePicker.setValue(null);
        saleTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private int parseQuantity() {
        String text = quantityField.getText().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    @FXML
    private void handleAddSale() {
        try {
            Customer customer = customerComboBox.getValue();
            Book book = bookComboBox.getValue();
            int quantity = parseQuantity();
            double totalPrice = saleService.calculateTotalPrice(book, quantity);

            Sale sale = new Sale(
                    0,
                    quantity,
                    totalPrice,
                    saleDatePicker.getValue(),
                    customer == null ? 0 : customer.getCustomerId(),
                    book.getBookId()
            );

            saleService.addSale(sale);
            loadSales();
            clearFields();

        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Quantity must be a valid number.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleEditSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to edit.");
            return;
        }

        try {
            Customer customer = customerComboBox.getValue();
            Book book = bookComboBox.getValue();
            int quantity = parseQuantity();
            double totalPrice = saleService.calculateTotalPrice(book, quantity);

            Sale updated = new Sale(
                    selected.getSaleId(),
                    quantity,
                    totalPrice,
                    saleDatePicker.getValue(),
                    customer == null ? 0 : customer.getCustomerId(),
                    book.getBookId()
            );

            saleService.updateSale(updated);
            loadSales();
            clearFields();

        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Quantity must be a valid number.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to delete.");
            return;
        }

        saleService.deleteSale(selected.getSaleId());
        loadSales();
        clearFields();
    }
}