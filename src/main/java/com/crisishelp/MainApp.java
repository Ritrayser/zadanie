package com.crisishelp;

import com.crisishelp.controller.MainController;
import com.crisishelp.repository.AppealRepository;
import com.crisishelp.service.AppealService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Главный класс приложения CrisisHelp Desk.
 * Точка входа в JavaFX-приложение.
 *
 * @author CrisisHelp Team
 * @version 2.0 (JavaFX)
 */
public class MainApp extends Application {

    private AppealService appealService;
    private AppealRepository repository;

    @Override
    public void init() throws Exception {
        // Инициализация слоёв приложения
        repository = new AppealRepository();
        appealService = new AppealService(repository);
        createTestData();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));

        // Если FXML ещё не создан, используем программное создание окна
        Parent root;
        try {
            root = loader.load();
            MainController controller = loader.getController();
            controller.setAppealService(appealService);
        } catch (Exception e) {
            // Создаём окно программно, если FXML отсутствует
            MainController controller = new MainController();
            controller.setAppealService(appealService);
            root = controller.createRoot();
        }

        primaryStage.setTitle("CrisisHelp Desk - Система маршрутизации обращений");
        primaryStage.setScene(new Scene(root, 1000, 600));
        primaryStage.show();
    }

    private void createTestData() {
        appealService.createAppeal("Запрос на консультацию специалиста", "+79123456789", false);
        appealService.createAppeal("Важно! Требуется обратная связь", null, true);
        appealService.createAppeal("Внимание! Прошу помочь с вопросом", "+79001112233", false);
        appealService.createAppeal("Обычный запрос информации", "email@example.com", false);
    }

    public static void main(String[] args) {
        launch(args);
    }
}