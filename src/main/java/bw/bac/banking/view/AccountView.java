package bw.bac.banking.view;

import bw.bac.banking.controller.*;
import bw.bac.banking.model.BankingException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.Optional;

/** Boundary class: shows the customer's accounts and collects user actions. Delegates everything to controllers. */
public class AccountView {
    private final Stage stage;
    private final LoginController loginController;
    private final AccountController accountController;
    private final TableView<AccountRow> table = new TableView<>();

    public AccountView(Stage stage, LoginController lc, AccountController ac) {
        this.stage = stage;
        this.loginController = lc;
        this.accountController = ac;
    }

    public void show() {
        Label welcome = new Label("Welcome, " + accountController.getCustomerName());
        welcome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        table.getColumns().clear();
        table.getColumns().add(column("Account No.", 120, r -> r.getAccountNumber()));
        table.getColumns().add(column("Type", 150, r -> r.getType()));
        table.getColumns().add(column("Branch", 140, r -> r.getBranch()));
        table.getColumns().add(column("Balance (BWP)", 120, r -> r.getBalance()));
        refresh();

        Button open = new Button("Open account");
        Button deposit = new Button("Deposit");
        Button withdraw = new Button("Withdraw");
        Button statement = new Button("Statement");
        Button interest = new Button("Process interest");
        Button logout = new Button("Logout");

        open.setOnAction(e -> openAccount());
        deposit.setOnAction(e -> moneyAction("Deposit"));
        withdraw.setOnAction(e -> moneyAction("Withdraw"));
        statement.setOnAction(e -> showStatement());
        interest.setOnAction(e -> run(() -> accountController.processInterests()));
        logout.setOnAction(e -> {
            loginController.logout();
            new LoginView(stage, loginController, accountController).show();
        });

        HBox buttons = new HBox(10, open, deposit, withdraw, statement, interest, logout);
        buttons.setPadding(new Insets(10, 0, 0, 0));
        BorderPane root = new BorderPane();
        root.setTop(welcome);
        root.setCenter(table);
        root.setBottom(buttons);
        root.setPadding(new Insets(15));
        BorderPane.setMargin(table, new Insets(10, 0, 0, 0));
        stage.setScene(new Scene(root, 760, 460));
    }

    private void openAccount() {
        ChoiceDialog<String> typeDialog = new ChoiceDialog<>(
                accountController.getAccountTypeNames().get(0), accountController.getAccountTypeNames());
        typeDialog.setHeaderText("Choose the account type");
        Optional<String> type = typeDialog.showAndWait();
        if (!type.isPresent()) return;
        Optional<String> amount = ask("Opening deposit", "Opening deposit amount (BWP)");
        if (!amount.isPresent()) return;
        run(() -> accountController.openAccount(type.get(), amount.get()));
    }

    private void moneyAction(String kind) {
        AccountRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) { error("Select an account first."); return; }
        Optional<String> amount = ask(kind, kind + " amount (BWP)");
        if (!amount.isPresent()) return;
        if (kind.equals("Deposit")) run(() -> accountController.deposit(row.getAccountNumber(), amount.get()));
        else run(() -> accountController.withdraw(row.getAccountNumber(), amount.get()));
    }

    private void showStatement() {
        AccountRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) { error("Select an account first."); return; }
        try {
            TextArea text = new TextArea(accountController.getStatement(row.getAccountNumber()));
            text.setEditable(false);
            text.setPrefWidth(780);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Transaction history");
            alert.setHeaderText(null);
            alert.getDialogPane().setContent(text);
            alert.showAndWait();
        } catch (BankingException ex) { error(ex.getMessage()); }
    }

    /** Runs a controller action, shows its message, refreshes the table. */
    private void run(java.util.function.Supplier<String> action) {
        try {
            String message = action.get();
            refresh();
            new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
        } catch (BankingException ex) { error(ex.getMessage()); }
    }

    private void refresh() { table.setItems(FXCollections.observableArrayList(accountController.getAccountRows())); }

    private Optional<String> ask(String title, String content) {
        TextInputDialog d = new TextInputDialog();
        d.setTitle(title);
        d.setHeaderText(null);
        d.setContentText(content);
        return d.showAndWait();
    }

    private void error(String message) { new Alert(Alert.AlertType.ERROR, message).showAndWait(); }

    private TableColumn<AccountRow, String> column(String title, int width,
                                                   java.util.function.Function<AccountRow, String> getter) {
        TableColumn<AccountRow, String> col = new TableColumn<>(title);
        col.setPrefWidth(width);
        col.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        return col;
    }
}
