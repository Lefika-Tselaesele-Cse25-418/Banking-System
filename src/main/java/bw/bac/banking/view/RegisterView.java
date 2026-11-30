package bw.bac.banking.view;

import bw.bac.banking.controller.*;
import bw.bac.banking.model.BankingException;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Boundary class: customer registration form. */
public class RegisterView {
    private final Stage stage;
    private final LoginController loginController;
    private final AccountController accountController;

    public RegisterView(Stage stage, LoginController lc, AccountController ac) {
        this.stage = stage;
        this.loginController = lc;
        this.accountController = ac;
    }

    public void show() {
        TextField first = new TextField();
        TextField surname = new TextField();
        TextField address = new TextField();
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        TextField employer = new TextField();
        TextField employerAddress = new TextField();
        employer.setPromptText("Only needed for a Cheque account");
        employerAddress.setPromptText("Only needed for a Cheque account");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        String[] labels = {"First name", "Surname", "Address", "Username", "Password", "Employer name", "Employer address"};
        TextField[] fields = {first, surname, address, username, password, employer, employerAddress};
        for (int i = 0; i < labels.length; i++) {
            grid.add(new Label(labels[i]), 0, i);
            grid.add(fields[i], 1, i);
        }

        Label message = new Label();
        message.setStyle("-fx-text-fill: #b00020;");
        Button submit = new Button("Register");
        Button back = new Button("Back to login");

        submit.setOnAction(e -> {
            try {
                loginController.register(first.getText(), surname.getText(), address.getText(), username.getText(),
                        password.getText(), employer.getText(), employerAddress.getText());
                new Alert(Alert.AlertType.INFORMATION, "Registration successful. You can now log in.").showAndWait();
                new LoginView(stage, loginController, accountController).show();
            } catch (BankingException ex) {
                message.setText(ex.getMessage());
            }
        });
        back.setOnAction(e -> new LoginView(stage, loginController, accountController).show());

        VBox root = new VBox(14, new Label("Register a new customer"), grid, submit, back, message);
        root.setPadding(new Insets(25));
        stage.setScene(new Scene(root, 480, 460));
    }
}
