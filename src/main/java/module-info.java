module com.albertroskiapps.movtomp4_aa {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;

    requires java.desktop;

    opens com.albertroskiapps.movtomp4_aa to javafx.fxml;
    exports com.albertroskiapps.movtomp4_aa;
}