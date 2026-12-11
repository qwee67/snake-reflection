package ru.course.snake;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

/** Проверки модели с заранее выбранными направлениями движения. */
class MotionTest {
    private static final double E = 1e-7;

    /** Проверяет остановку у правой границы и расход остатка шага. */
    @Test void rightWall() {
        Motion m = new Motion(0);
        m.advance(2);
        assertEquals(537, m.head().x(), E);
        assertEquals(171, m.head().y(), E);
        assertEquals(180, m.heading(), E);
        assertEquals(1, m.hits());
    }

    /** Проверяет отражение от горизонтальной стены при точном касании. */
    @Test void exactBottom() {
        Motion m = new Motion(Math.PI / 2);
        m.advance(0.9);
        assertEquals(333, m.head().y(), E);
        assertEquals(270, m.heading(), E);
        m.advance(0.1);
        assertEquals(315, m.head().y(), E);
        assertEquals(1, m.hits());
    }

    /** Обе компоненты меняют знак в углу за одно событие. */
    @Test void corner() {
        Motion m = new Motion(Math.atan2(162, 296));
        m.advance(Math.hypot(162, 296) / 180);
        assertEquals(1, m.hits());
        assertEquals(601, m.head().x(), E);
        assertEquals(333, m.head().y(), E);
        double initial = Math.toDegrees(Math.atan2(162, 296));
        assertEquals(initial + 180, m.heading(), E);
    }

    /** Проверяет независимость от разбиения интервала на кадры. */
    @Test void framePartition() {
        Motion a = new Motion(0.72), b = new Motion(0.72);
        a.advance(12);
        for (int i = 0; i < 720; i++) b.advance(1.0 / 60);
        assertEquals(a.hits(), b.hits());
        assertEquals(a.head().x(), b.head().x(), E);
        assertEquals(a.head().y(), b.head().y(), E);
        assertEquals(2160, a.head().distance(), E);
    }

    /** Хвост остаётся на входящем участке после смены курса головы. */
    @Test void tailBeforeTurn() {
        Motion m = new Motion(0);
        m.advance(1.7);
        assertEquals(591, m.head().x(), E);
        assertEquals(581, m.behind(30).x(), E);
        assertEquals(1, m.hits());
    }

    /** Более ранняя точка следа ограничивается началом опыта. */
    @Test void shortTrail() {
        Motion m = new Motion(Math.PI);
        m.advance(0.1);
        assertEquals(305, m.behind(820).x(), E);
        assertEquals(0, m.trail().get(0).distance(), E);
    }

    /** Проверяет длину следа при накоплении большого пути. */
    @Test void longTrail() {
        Motion m = new Motion(0.7);
        m.advance(30);
        assertEquals(820, m.head().distance() - m.trail().get(0).distance(), E);
    }

    /** При ошибке ввода текущее значение сохраняется. */
    @ParameterizedTest @ValueSource(strings = {"", "abc", "19", "601", "20.5", "-1", "99999999999"})
    void badSpeed(String value) {
        Motion m = new Motion(0);
        assertThrows(IllegalArgumentException.class, () -> m.setSpeed(value));
        assertEquals(180, m.speed());
    }

    /** Допускает обе границы и отбрасывает пробелы по краям. */
    @ParameterizedTest @ValueSource(strings = {"20", " 360 ", "600"})
    void goodSpeed(String value) {
        Motion m = new Motion(0);
        m.setSpeed(value);
        m.advance(0.1);
        assertEquals(Integer.parseInt(value.strip()) * 0.1, m.head().distance(), E);
    }

    /** Ограничивает длительность операции и отклоняет нечисловое время. */
    @Test void invalidTime() {
        Motion m = new Motion(0);
        for (double t : new double[]{-1, 61, Double.NaN, Double.POSITIVE_INFINITY})
            assertThrows(IllegalArgumentException.class, () -> m.advance(t));
        m.advance(0);
        assertEquals(0, m.head().distance(), E);
    }
}
