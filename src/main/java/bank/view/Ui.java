package bank.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.function.Function;

/** Small helpers shared by all views (no business logic).
 *  All colours are in styles/app.css - here we only give each control a style class name. */
public class Ui {
    private Ui() { }

    // ---------- text ----------
    public static Label brand() { return styled("ORAPA BANK", "brand"); }
    public static Label title(String text) { return styled(text, "title"); }
    public static Label label(String text) { return styled(text, "field-label"); }
    public static Label hint(String text) { return styled(text, "hint"); }

    private static Label styled(String text, String styleClass) {
        Label l = new Label(text);
        l.getStyleClass().add(styleClass);
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }

    // ---------- buttons ----------
    public static Button primary(String text) { return button(text, "primary"); }
    public static Button secondary(String text) { return button(text, "secondary"); }

    private static Button button(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        b.setCursor(Cursor.HAND);
        return b;
    }

    // ---------- input fields (underlined) ----------
    public static TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        f.getStyleClass().add("underline");
        return f;
    }

    public static PasswordField password(String prompt) {
        PasswordField f = new PasswordField();
        f.setPromptText(prompt);
        f.getStyleClass().add("underline");
        return f;
    }

    public static <T> ComboBox<T> combo(String prompt) {
        ComboBox<T> c = new ComboBox<>();
        c.setPromptText(prompt);
        c.setMaxWidth(Double.MAX_VALUE);
        c.getStyleClass().add("underline");
        return c;
    }

    public static CheckBox showPassword() {
        return new CheckBox("Show password");
    }

    /** Puts a plain text field on top of the password field. The tick box switches between the two. */
    public static StackPane stacked(PasswordField password, CheckBox show) {
        TextField plain = field(password.getPromptText());
        plain.textProperty().bindBidirectional(password.textProperty());
        plain.visibleProperty().bind(show.selectedProperty());
        plain.managedProperty().bind(show.selectedProperty());
        password.visibleProperty().bind(show.selectedProperty().not());
        password.managedProperty().bind(show.selectedProperty().not());
        return new StackPane(password, plain);
    }

    // ---------- messages ----------
    public static Label message() {
        Label l = new Label();
        l.setWrapText(true);
        return l;
    }

    public static void error(Label label, String text) {
        label.getStyleClass().removeAll("success", "error");
        label.getStyleClass().add("error");
        label.setText(text);
    }

    public static void success(Label label, String text) {
        label.getStyleClass().removeAll("success", "error");
        label.getStyleClass().add("success");
        label.setText(text);
    }

    // ---------- pages ----------
    /** Flat page for forms: one column in the middle, the white background fills the whole window. */
    public static Parent centred(double width, Node... children) {
        VBox column = new VBox(10, children);
        column.setMaxWidth(width);
        column.setMaxHeight(Region.USE_PREF_SIZE);
        column.setPadding(new Insets(30));

        StackPane page = new StackPane(column);
        page.getStyleClass().add("page");

        ScrollPane scroll = new ScrollPane(page);   // scrolls only if the window is very small
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        return scroll;
    }

    /** Customer pages: menu on the left, content on the right. Both stretch with the window. */
    public static BorderPane sidebar(Navigator nav, String active, Node... content) {
        Label brand = new Label("ORAPA BANK");
        brand.getStyleClass().add("sidebar-brand");

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);

        VBox menu = new VBox(2, brand,
                menuButton("Accounts", active.equals("accounts"), () -> nav.showDashboard()),
                menuButton("Open Account", active.equals("open"), () -> nav.showOpenAccount()),
                menuButton("Deposit", active.equals("deposit"),
                        () -> nav.showTransaction("DEPOSIT", nav.getSelectedAccount())),
                menuButton("Withdraw", active.equals("withdraw"),
                        () -> nav.showTransaction("WITHDRAW", nav.getSelectedAccount())),
                menuButton("History", active.equals("history"), () -> nav.showHistory(nav.getSelectedAccount())),
                space,
                menuButton("Log Out", false, () -> nav.logout()));
        menu.getStyleClass().add("sidebar");
        menu.setPrefWidth(200);
        menu.setMinWidth(200);

        VBox page = new VBox(12, content);
        page.setPadding(new Insets(24, 32, 24, 32));
        page.getStyleClass().add("content");

        BorderPane root = new BorderPane();
        root.setLeft(menu);
        root.setCenter(page);
        return root;
    }

    private static Button menuButton(String text, boolean active, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("nav");
        if (active)
            b.getStyleClass().add("active");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setCursor(Cursor.HAND);
        b.setOnAction(e -> action.run());
        return b;
    }

    /** A form column inside a customer page (not wider than 460, so fields do not become huge). */
    public static VBox form(Node... children) {
        VBox box = new VBox(10, children);
        box.setMaxWidth(460);
        return box;
    }

    // ---------- tables ----------
    /** A text column. alignRight is used for money columns. */
    public static <T> TableColumn<T, String> column(String title, Function<T, String> value, boolean alignRight) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(d -> new SimpleStringProperty(value.apply(d.getValue())));
        c.setSortable(false);
        if (alignRight)
            c.getStyleClass().add("right");
        return c;
    }

    /** Makes the columns share the table width, e.g. 0.25, 0.25, 0.25, 0.25 (so the table stretches). */
    public static void columnWidths(TableView<?> table, double... shares) {
        for (int i = 0; i < shares.length; i++)
            table.getColumns().get(i).prefWidthProperty().bind(table.widthProperty().multiply(shares[i]));
    }

    // ---------- number and date formats ----------
    /** 1250 -> BWP 1,250.00 */
    public static String money(double amount) {
        return "BWP " + String.format(Locale.US, "%,.2f", amount);
    }

    /** 30 Nov 2026, 14:05 */
    public static String date(Date date) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(date);
    }
}
