package helpdesk.app;

import helpdesk.utils.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        stage.setMinWidth(900);
        stage.setMinHeight(500);

        SceneManager.init(stage);
        SceneManager.afficherAccueil();

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}