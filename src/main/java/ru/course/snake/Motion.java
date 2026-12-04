package ru.course.snake;

import java.util.ArrayList;
import java.util.List;

/** Движение центра головы в прямоугольнике и история изломов траектории. */
final class Motion {
    static final double WIDTH = 610, HEIGHT = 342, RADIUS = 9;
    static final int TRAIL = 820;
    private static final double EPS = 1e-8;

    /** Положение на плоскости и длина пути от начала опыта. */
    record Mark(double x, double y, double distance) {}

    private final List<Mark> turns = new ArrayList<>();
    private double x, y, dx, dy, distance;
    private int hits;
    private int speed = 180;

    /** Начинает движение из центра под данным углом в радианах. */
    Motion(double angle) {
        x = WIDTH / 2;
        y = HEIGHT / 2;
        dx = Math.cos(angle);
        dy = Math.sin(angle);
        turns.add(head());
    }

    /** Возвращает текущее положение. */
    Mark head() { return new Mark(x, y, distance); }

    /** Возвращает число событий контакта, включая угловые. */
    int hits() { return hits; }

    /** Возвращает модуль скорости в пикселях за секунду. */
    int speed() { return speed; }

    /** Возвращает экранный угол в градусах по часовой стрелке. */
    double heading() { return (Math.toDegrees(Math.atan2(dy, dx)) + 360) % 360; }

    /** Проверяет введённую скорость до изменения состояния модели. */
    void setSpeed(String text) {
        int value;
        try {
            value = Integer.parseInt(text.strip());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Введите целое число от 20 до 600.");
        }
        if (value < 20 || value > 600) {
            throw new IllegalArgumentException("Скорость должна быть от 20 до 600 пикс/с.");
        }
        speed = value;
    }

    /** Вычисляет расстояние вдоль луча до ближайшей границы данной оси. */
    private static double toWall(double coordinate, double direction, double limit) {
        if (Math.abs(direction) < 1e-14) return Double.POSITIVE_INFINITY;
        double wall = direction > 0 ? limit - RADIUS : RADIUS;
        return Math.max(0, (wall - coordinate) / direction);
    }

    /** Расходует путь текущего шага, учитывая все встреченные границы. */
    void advance(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0 || seconds > 60) {
            throw new IllegalArgumentException("Шаг времени вне диапазона 0–60 секунд.");
        }
        double remaining = speed * seconds;
        while (remaining > EPS) {
            double sx = toWall(x, dx, WIDTH);
            double sy = toWall(y, dy, HEIGHT);
            double wall = Math.min(sx, sy);
            double step = Math.min(remaining, wall);
            x += dx * step;
            y += dy * step;
            distance += step;
            remaining -= step;
            if (wall <= step + EPS) {
                if (sx <= wall + EPS) {
                    x = dx > 0 ? WIDTH - RADIUS : RADIUS;
                    dx = -dx;
                }
                if (sy <= wall + EPS) {
                    y = dy > 0 ? HEIGHT - RADIUS : RADIUS;
                    dy = -dy;
                }
                hits++;
                turns.add(head());
            }
        }
        while (turns.size() > 1 && turns.get(1).distance() < distance - TRAIL) {
            turns.remove(0);
        }
    }

    /** Возвращает точку на ломаной на заданном расстоянии позади головы. */
    Mark behind(double offset) {
        double target = Math.max(0, distance - offset);
        Mark newer = head();
        for (int i = turns.size() - 1; i >= 0; i--) {
            Mark older = turns.get(i);
            if (older.distance() <= target) {
                double span = newer.distance() - older.distance();
                double t = span <= EPS ? 0 : (target - older.distance()) / span;
                return new Mark(older.x() + t * (newer.x() - older.x()),
                        older.y() + t * (newer.y() - older.y()), target);
            }
            newer = older;
        }
        return turns.get(0);
    }

    /** Выбирает видимые вершины следа в порядке прохождения. */
    List<Mark> trail() {
        List<Mark> path = new ArrayList<>();
        path.add(behind(TRAIL));
        turns.stream().filter(p -> p.distance() > distance - TRAIL).forEach(path::add);
        path.add(head());
        return path;
    }
}
