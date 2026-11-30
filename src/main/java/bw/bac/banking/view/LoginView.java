package bw.bac.banking.view;

import bw.bac.banking.controller.*;
import bw.bac.banking.model.BankingException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Boundary class: collects credentials and displays the result. No business logic. */
public class LoginView {
    private final Stage stage;
    private final LoginController loginController;
    private final AccountController accountController;

    public LoginView(Stage stage, LoginController lc, AccountController ac) {
        this.stage = stage;
        this.loginController = lc;
        this.accountController = ac;
    }

    public void show() {
        Label title = new Label("BAC Banking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        Label message = new Label();
        message.setStyle("-fx-text-fill: #b00020;");
        Button login = new Button("Login");
        Button register = new Button("Register new customer");
        login.setDefaultButton(true);

        login.setOnAction(e -> {
            try {
                loginController.login(username.getText(), password.getText());
                new AccountView(stage, loginController, accountController).show();
            } catch (BankingException ex) {
                message.setText(ex.getMessage());
            }
        });
        register.setOnAction(e -> new RegisterView(stage, loginController, accountController).show());

        VBox box = new VBox(12, title, username, password, login, register, message);
        box.setPadding(new Insets(30));
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(320);
        VBox root = new VBox(box);
        root.setAlignment(Pos.CENTER);
        stage.setScene(new Scene(root, 480, 420));
    }
}
