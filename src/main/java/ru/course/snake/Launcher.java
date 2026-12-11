package ru.course.snake;

import javafx.application.Application;

/** Вход в исполняемый JAR, включая запуск из графической оболочки. */
public final class Launcher {
    /** Запрещает создание экземпляра точки входа. */
    private Launcher() {}

    /** Передаёт аргументы стандартному механизму запуска JavaFX.
     * @param args аргументы командной строки */
    public static void main(String[] args) {
        Application.launch(SnakeApp.class, args);
    }
}
