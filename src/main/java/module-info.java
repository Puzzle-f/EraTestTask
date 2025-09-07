module EraTestTasc {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.smartcardio;
    requires org.slf4j;
    
    exports org.example.gui;
    exports org.example.interfaces;
    exports org.example.impl;
    
    opens org.example.gui to javafx.fxml;
}
