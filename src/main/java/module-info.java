module ru.demo.sessia13 {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.desktop;
    requires java.naming;

    opens ru.demo.sessia13 to javafx.fxml;
    exports ru.demo.sessia13;
    opens ru.demo.sessia13.model to org.hibernate.orm.core, javafx.base;
}