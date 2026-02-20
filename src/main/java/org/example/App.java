package org.example;
import javafx.scene.image.Image;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/main-view.fxml"));
        Image icon = new Image(getClass().getResourceAsStream("/org/example/expenseTrackerIcon.png"));
        stage.getIcons().add(icon);
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/org/example/styles.css").toExternalForm());
        stage.setTitle("Expense Tracker");
        stage.setWidth(1400);
        stage.setHeight(720);
        stage.show();
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch();
    }
}