package cl.duoc.reMusic;
import cl.duoc.reMusic.Repository.DiscoRepository;
import cl.duoc.reMusic.controller.MainController;
import cl.duoc.reMusic.dao.MySQLDiscoDAO;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DiscoRepository repositorio = new DiscoRepository(new MySQLDiscoDAO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/reMusic/view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(repositorio));

        Scene scene = new Scene(loader.load());
        stage.setTitle("Tienda CDS Re-Music — Registro de cds");
        stage.setScene(scene);
        stage.show();
    }
}
