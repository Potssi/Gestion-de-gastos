package launcher;

import controlador.Controlador;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import modelo.Categoria;
import modelo.Gasto;

public class App extends Application {
    
    @Override
    public void start(Stage primaryStage) throws Exception {
    	
    	//////////////////// cuando este la persistencia esto se quita
    	Controlador controlador = Controlador.getInstancia();
    	//controlador.inicializarDatosDemo(); // Una sola llamada
    	////////////////////////
    	///
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/VentanaLogin.fxml"));
        Parent root = loader.load();
        
        Scene scene = new Scene(root);
        primaryStage.setTitle("Login");
        primaryStage.setScene(scene);
        primaryStage.show();
        
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}