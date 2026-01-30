module com.fileorganizer {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.fileorganizer to javafx.fxml;
    exports com.fileorganizer;
}
