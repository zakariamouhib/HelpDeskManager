package helpdesk.app;

import helpdesk.controller.MainController;
import helpdesk.service.DonneesDemo;
import helpdesk.service.IncidentService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        IncidentService service = new IncidentService();
        DonneesDemo.charger(service);

        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/view/MainView.fxml"));
        Parent root = loader.load();
        MainController controller = loader.getController();
        controller.setService(service);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(Main.class.getResource("/view/style.css").toExternalForm());

        stage.setTitle("HelpDesk Manager");
        stage.setMinWidth(900);
        stage.setMinHeight(450);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}