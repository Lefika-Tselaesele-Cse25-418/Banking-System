package bw.bac.banking;

import bw.bac.banking.controller.*;
import bw.bac.banking.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

/** JavaFX entry point. */
public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        AppContext ctx = new AppContext();
        stage.setTitle("BAC Banking System");
        new LoginView(stage, new LoginController(ctx), new AccountController(ctx)).show();
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
