module cl.elprofecarreno.app {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires static lombok;
    requires java.sql; 
    requires com.oracle.database.jdbc;

    opens cl.elprofecarreno.app to javafx.fxml;
    opens cl.elprofecarreno.app.controller to javafx.fxml;
    
    exports cl.elprofecarreno.app;
}