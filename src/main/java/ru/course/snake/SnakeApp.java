package ru.course.snake;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Окно симулятора и обработчики пользовательских команд. */
public final class SnakeApp extends Application {
    /** Журнал событий приложения. */
    private static final Logger LOG = LogManager.getLogger(SnakeApp.class);
    /** Поле отрисовки модели. */
    private final Arena arena = new Arena();
    /** Поле ввода скорости. */
    private final TextField input = new TextField("180");
    /** Статус движения. */
    private final Label status = new Label();
    /** Текущие показания модели. */
    private final Label data = new Label();
    /** Результат проверки введённой скорости. */
    private final Label message = new Label();
    /** Переключатель отображения следа. */
    private final CheckBox trace = new CheckBox("Показать траекторию");
    /** Кнопка остановки и продолжения. */
    private final Button pause = new Button("Пауза");
    /** Текущее состояние движения. */
    private Motion motion = randomMotion();
    /** Источник кадров анимации. */
    private AnimationTimer clock;
    /** Признак приостановленной модели. */
    private boolean paused;
    /** Временная метка предыдущего кадра. */
    private long previous;

    /** Создаёт объект главного окна приложения. */
    public SnakeApp() {}

    /** Выбирает равномерно распределённый угол полного оборота.
     * @return новая модель со случайным направлением */
    private static Motion randomMotion() {
        return new Motion(ThreadLocalRandom.current().nextDouble(2 * Math.PI));
    }

    /** Показывает окно и запускает первый опыт.
     * @param stage главное окно JavaFX */
    @Override public void start(Stage stage) {
        HBox content = new HBox(12, arena, controls());
        Label legend = new Label("Линия — траектория; точки — места отражения.");
        VBox root = new VBox(8, content, legend, status);
        root.setPadding(new Insets(10));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/window.css").toExternalForm());
        stage.setTitle("Движение змейки — модель отражения");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        clock = new AnimationTimer() {
            /** Обрабатывает временную метку очередного кадра. */
            @Override public void handle(long now) { tick(now); }
        };
        LOG.info("Опыт запущен. Java {}, направление {}°",
                System.getProperty("java.version"), Math.round(motion.heading()));
        refresh();
        clock.start();
    }

    /** Собирает элементы управления и связывает их с действиями.
     * @return панель управления */
    private VBox controls() {
        input.setId("speed");
        input.setPrefColumnCount(5);
        input.setOnAction(e -> applySpeed());
        Button apply = new Button("Применить");
        apply.setId("apply");
        apply.setOnAction(e -> applySpeed());
        message.setWrapText(true);
        message.setMinHeight(36);
        trace.setSelected(true);
        trace.setOnAction(e -> refresh());
        pause.setId("pause");
        pause.setOnAction(e -> togglePause());
        Button restart = new Button("Новый запуск");
        restart.setOnAction(e -> reset());
        data.setLineSpacing(4);
        VBox box = new VBox(8, new Label("Скорость, пикс/с"), new HBox(8, input, apply),
                message, trace, new Separator(), data, new Separator(),
                new HBox(6, pause, restart));
        box.setPrefWidth(242);
        return box;
    }

    /** Принимает скорость либо оставляет прежнее значение и показывает причину. */
    private void applySpeed() {
        try {
            motion.setSpeed(input.getText());
            message.setText("Установлено: " + motion.speed() + " пикс/с");
            message.setStyle("");
            LOG.info("Скорость установлена: {}", motion.speed());
        } catch (IllegalArgumentException ex) {
            message.setText(ex.getMessage());
            message.setStyle("-fx-text-fill: #a00000;");
            LOG.warn("Отклонено изменение скорости: {}", ex.getMessage());
        }
        refresh();
    }

    /** Фиксирует текущий кадр или продолжает от него без скачка времени. */
    private void togglePause() {
        paused = !paused;
        previous = 0;
        LOG.info(paused ? "Пауза" : "Движение продолжено");
        refresh();
    }

    /** Начинает новый опыт с прежней принятой скоростью и новым углом. */
    private void reset() {
        String speed = Integer.toString(motion.speed());
        motion = randomMotion();
        motion.setSpeed(speed);
        input.setText(speed);
        paused = false;
        previous = 0;
        message.setText("");
        LOG.info("Новый опыт, направление {}°", Math.round(motion.heading()));
        refresh();
    }

    /** Переводит интервал в секунды; при длинной задержке ограничивает один кадр.
     * @param now временная метка текущего кадра в наносекундах */
    private void tick(long now) {
        if (!paused && previous != 0) {
            double elapsed = Math.min((now - previous) / 1e9, 0.1);
            motion.advance(elapsed);
            refresh();
        }
        previous = now;
    }

    /** Обновляет холст и показания для одного состояния модели. */
    private void refresh() {
        arena.draw(motion, trace.isSelected());
        pause.setText(paused ? "Продолжить" : "Пауза");
        status.setText(paused ? "На паузе" : "В движении");
        var p = motion.head();
        data.setText(String.format(Locale.ROOT,
                "Скорость     %d пикс/с%nКурс             %.1f°%nОтражения  %d%nКоординаты  %.0f, %.0f",
                motion.speed(), motion.heading(), motion.hits(), p.x(), p.y()));
    }

    /** Останавливает таймер перед закрытием окна. */
    @Override public void stop() {
        if (clock != null) clock.stop();
        LOG.info("Окно закрыто");
    }
}
