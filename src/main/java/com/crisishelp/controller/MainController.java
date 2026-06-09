package com.crisishelp.controller;

import com.crisishelp.model.Appeal;
import com.crisishelp.model.AppealStatus;
import com.crisishelp.service.AppealService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.List;

/**
 * Контроллер главного окна приложения (JavaFX).
 * Обрабатывает все события интерфейса и управляет отображением данных.
 *
 * @author CrisisHelp Team
 * @version 2.0
 */
public class MainController {

    private AppealService appealService;
    private TableView<Appeal> tableView;
    private ObservableList<Appeal> appealList;
    private ComboBox<String> filterComboBox;
    private Label statusLabel;
    private Timeline autoEscalationTimeline;

    public void setAppealService(AppealService service) {
        this.appealService = service;
        // Данные загружаем ТОЛЬКО после того, как таблица и список инициализированы
        // loadData() будет вызван из createRoot() после создания таблицы
    }

    /**
     * Создаёт корневой элемент интерфейса программно (без FXML).
     */
    public Parent createRoot() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Меню
        MenuBar menuBar = createMenuBar();

        // Верхняя панель с фильтром и кнопками
        HBox topPanel = createTopPanel();

        VBox topContainer = new VBox(menuBar, topPanel);
        root.setTop(topContainer);

        // Таблица обращений (инициализация внутри createTableView)
        createTableView();
        root.setCenter(tableView);

        // Нижняя панель с кнопками и статусом
        HBox bottomPanel = createBottomPanel();
        root.setBottom(bottomPanel);

        // Загружаем данные ТОЛЬКО после полной инициализации таблицы
        loadData();

        return root;
    }

    private HBox createTopPanel() {
        HBox panel = new HBox(10);
        panel.setPadding(new Insets(10, 0, 10, 0));
        panel.setAlignment(Pos.CENTER_LEFT);

        Label filterLabel = new Label("Фильтр:");
        filterComboBox = new ComboBox<>();
        filterComboBox.getItems().addAll("Все", "ORDINARY", "CRITICAL", "IN_PROGRESS", "ESCALATED", "CLOSED");
        filterComboBox.setValue("Все");
        filterComboBox.setOnAction(e -> applyFilter());

        Button createButton = new Button("+ Новое обращение");
        createButton.setOnAction(e -> showCreateDialog());

        Button refreshButton = new Button("Обновить");
        refreshButton.setOnAction(e -> loadData());

        panel.getChildren().addAll(filterLabel, filterComboBox, createButton, refreshButton);
        return panel;
    }

    private void createTableView() {
        tableView = new TableView<>();
        appealList = FXCollections.observableArrayList();

        TableColumn<Appeal, Long> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData -> new SimpleLongProperty(cellData.getValue().getId()).asObject());
        idColumn.setPrefWidth(60);

        TableColumn<Appeal, String> textColumn = new TableColumn<>("Текст");
        textColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getText().length() > 50
                        ? cellData.getValue().getText().substring(0, 47) + "..."
                        : cellData.getValue().getText()
        ));
        textColumn.setPrefWidth(350);

        TableColumn<Appeal, AppealStatus> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setPrefWidth(120);

        // Цветовая индикация для статуса
        statusColumn.setCellFactory(column -> new TableCell<Appeal, AppealStatus>() {
            @Override
            protected void updateItem(AppealStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item == AppealStatus.CRITICAL) {
                        setTextFill(Color.RED);
                        setStyle("-fx-font-weight: bold;");
                    } else if (item == AppealStatus.ESCALATED) {
                        setTextFill(Color.ORANGE);
                    } else {
                        setTextFill(Color.BLACK);
                    }
                }
            }
        });

        TableColumn<Appeal, String> contactColumn = new TableColumn<>("Контакт");
        contactColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().isAnonymous() ? "(анонимно)" :
                        (cellData.getValue().getContact() == null ? "-" : cellData.getValue().getContact()))
        );
        contactColumn.setPrefWidth(150);

        TableColumn<Appeal, String> createdAtColumn = new TableColumn<>("Создано");
        createdAtColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFormattedCreatedAt())
        );
        createdAtColumn.setPrefWidth(130);

        TableColumn<Appeal, String> deadlineColumn = new TableColumn<>("Дедлайн");
        deadlineColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFormattedDeadline())
        );
        deadlineColumn.setPrefWidth(130);

        tableView.getColumns().addAll(idColumn, textColumn, statusColumn, contactColumn, createdAtColumn, deadlineColumn);
        tableView.setItems(appealList);

        // Цветовая индикация строк
        tableView.setRowFactory(tv -> new TableRow<Appeal>() {
            @Override
            protected void updateItem(Appeal item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.getStatus() == AppealStatus.CRITICAL) {
                    setStyle("-fx-background-color: #ffcccc;");
                } else if (item.getStatus() == AppealStatus.ESCALATED || item.isOverdue()) {
                    setStyle("-fx-background-color: #ffffcc;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private HBox createBottomPanel() {
        HBox panel = new HBox(10);
        panel.setPadding(new Insets(10, 0, 10, 0));
        panel.setAlignment(Pos.CENTER_LEFT);

        Button openButton = new Button("Открыть");
        openButton.setOnAction(e -> showAppealDetail());

        Button editButton = new Button("Редактировать");
        editButton.setOnAction(e -> editAppeal());

        Button closeButton = new Button("Закрыть");
        closeButton.setOnAction(e -> closeAppeal());

        statusLabel = new Label();

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        panel.getChildren().addAll(openButton, editButton, closeButton, spacer, statusLabel);

        return panel;
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("Файл");
        MenuItem exitItem = new MenuItem("Выход");
        exitItem.setOnAction(e -> Platform.exit());
        fileMenu.getItems().add(exitItem);

        Menu settingsMenu = new Menu("Настройки");
        MenuItem proxyItem = new MenuItem("Настройки прокси");
        proxyItem.setOnAction(e -> showProxySettings());
        settingsMenu.getItems().add(proxyItem);

        Menu helpMenu = new Menu("Помощь");
        MenuItem aboutItem = new MenuItem("О программе");
        aboutItem.setOnAction(e -> showAboutDialog());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, settingsMenu, helpMenu);
        return menuBar;
    }

    private void loadData() {
        if (appealService != null && appealList != null) {
            appealList.setAll(appealService.getAllAppeals());
            updateStatusLabel();
            applyFilter();
        }
    }

    private void applyFilter() {
        String filter = filterComboBox.getValue();
        if (appealService == null || appealList == null) return;

        List<Appeal> filtered;
        if ("Все".equals(filter)) {
            filtered = appealService.getAllAppeals();
        } else {
            try {
                AppealStatus status = AppealStatus.valueOf(filter);
                filtered = appealService.getAppealsByStatus(status);
            } catch (IllegalArgumentException e) {
                filtered = appealService.getAllAppeals();
            }
        }
        appealList.setAll(filtered);
    }

    private void updateStatusLabel() {
        if (appealService == null) return;
        long total = appealService.getAllAppeals().size();
        long critical = appealService.getAppealsByStatus(AppealStatus.CRITICAL).size();
        long escalated = appealService.getAppealsByStatus(AppealStatus.ESCALATED).size();
        statusLabel.setText(String.format("Всего: %d | Критических: %d | Эскалировано: %d", total, critical, escalated));
    }

    private void showCreateDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Создание обращения");
        dialog.setHeaderText(null);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextArea textArea = new TextArea();
        textArea.setPrefRowCount(5);
        textArea.setPrefWidth(400);

        TextField contactField = new TextField();
        CheckBox anonymousCheckBox = new CheckBox("Анонимно (контакт не сохраняется)");

        anonymousCheckBox.setOnAction(e -> {
            contactField.setDisable(anonymousCheckBox.isSelected());
            if (anonymousCheckBox.isSelected()) contactField.clear();
        });

        grid.add(new Label("Текст обращения:"), 0, 0);
        grid.add(textArea, 0, 1);
        grid.add(new Label("Контакт (тел/email):"), 0, 2);
        grid.add(contactField, 0, 3);
        grid.add(anonymousCheckBox, 0, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                String text = textArea.getText().trim();
                if (text.isEmpty()) {
                    showAlert("Ошибка", "Введите текст обращения", Alert.AlertType.ERROR);
                    return null;
                }
                String contact = anonymousCheckBox.isSelected() ? null : contactField.getText().trim();
                if (!anonymousCheckBox.isSelected() && (contact == null || contact.isEmpty())) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Контакт не указан. Продолжить как анонимное?", ButtonType.YES, ButtonType.NO);
                    if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                        contact = null;
                    } else {
                        return null;
                    }
                }
                appealService.createAppeal(text, contact, anonymousCheckBox.isSelected());
                loadData();
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showAppealDetail() {
        Appeal selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите обращение", Alert.AlertType.WARNING);
            return;
        }

        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Детали обращения");
        dialog.setHeaderText("Обращение #" + selected.getId());

        TextArea content = new TextArea();
        content.setText(String.format(
                "ID: %d\nСтатус: %s\nСоздано: %s\nДедлайн: %s\nАнонимно: %s\nКонтакт: %s\n\nТекст:\n%s",
                selected.getId(),
                selected.getStatus(),
                selected.getFormattedCreatedAt(),
                selected.getFormattedDeadline(),
                selected.isAnonymous() ? "Да" : "Нет",
                selected.getContact() == null ? "-" : selected.getContact(),
                selected.getText()
        ));
        content.setEditable(false);
        content.setPrefWidth(500);
        content.setPrefHeight(300);

        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    private void editAppeal() {
        Appeal selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите обращение", Alert.AlertType.WARNING);
            return;
        }
        if (selected.getStatus() == AppealStatus.CLOSED) {
            showAlert("Ошибка", "Нельзя редактировать закрытое обращение", Alert.AlertType.ERROR);
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getText());
        dialog.setTitle("Редактирование обращения");
        dialog.setHeaderText("Измените текст обращения:");
        dialog.setContentText("Текст:");

        dialog.showAndWait().ifPresent(newText -> {
            if (!newText.trim().isEmpty()) {
                appealService.editAppeal(selected.getId(), newText);
                loadData();
            }
        });
    }

    private void closeAppeal() {
        Appeal selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите обращение", Alert.AlertType.WARNING);
            return;
        }
        if (selected.getStatus() == AppealStatus.CLOSED) {
            showAlert("Информация", "Обращение уже закрыто", Alert.AlertType.INFORMATION);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Закрыть обращение #" + selected.getId() + "?", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            appealService.closeAppeal(selected.getId());
            loadData();
        }
    }

    private void showProxySettings() {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Настройки прокси");
        dialog.setHeaderText("Настройка прокси-сервера для анонимности");
        dialog.setContentText(
                "Для включения прокси используйте системные свойства:\n" +
                        "-Dhttp.proxyHost=proxy.host\n" +
                        "-Dhttp.proxyPort=8080\n" +
                        "-Dhttps.proxyHost=proxy.host\n" +
                        "-Dhttps.proxyPort=8080\n\n" +
                        "Или SOCKS:\n" +
                        "-DsocksProxyHost=proxy.host\n" +
                        "-DsocksProxyPort=1080"
        );
        dialog.showAndWait();
    }

    private void showAboutDialog() {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("О программе");
        dialog.setHeaderText("CrisisHelp Desk v2.0");
        dialog.setContentText(
                "Система маршрутизации обращений для кризисного центра\n\n" +
                        "Ключевые слова: «важно», «внимание» → повышенный приоритет (1 час)\n" +
                        "Просрочка >24 часов → эскалация\n\n" +
                        "JavaFX версия"
        );
        dialog.showAndWait();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Запускает автоматическую проверку просрочек каждые 30 секунд.
     * Использует JavaFX Timeline.
     */
    private void startAutoEscalationChecker() {
        if (autoEscalationTimeline != null) {
            autoEscalationTimeline.stop();
        }

        autoEscalationTimeline = new Timeline(
                new KeyFrame(Duration.seconds(30), event -> {
                    if (appealService != null) {
                        appealService.checkAndEscalateOverdue();
                        Platform.runLater(() -> loadData());
                    }
                })
        );
        autoEscalationTimeline.setCycleCount(Timeline.INDEFINITE);
        autoEscalationTimeline.play();
    }
}