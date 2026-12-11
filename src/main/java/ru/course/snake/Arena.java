package ru.course.snake;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Холст рабочей области с координатной сеткой, следом и телом змейки. */
final class Arena extends Canvas {
    /** Устанавливает размер поля в логических пикселях JavaFX. */
    Arena() { super(Motion.WIDTH, Motion.HEIGHT); }

    /** Рисует один кадр из согласованного состояния модели.
     * @param motion состояние движения
     * @param trace признак отображения траектории */
    void draw(Motion motion, boolean trace) {
        GraphicsContext g = getGraphicsContext2D();
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setStroke(Color.LIGHTGRAY);
        g.setLineWidth(1);
        for (int x = 25; x < getWidth(); x += 25)
            g.strokeLine(x, 0, x, getHeight());
        for (int y = 25; y < getHeight(); y += 25)
            g.strokeLine(0, y, getWidth(), y);
        if (trace) drawTrail(g, motion);
        for (int i = 13; i >= 0; i--) {
            Motion.Mark p = motion.behind(i * 6.5);
            double radius = Motion.RADIUS - i * 0.39;
            g.setFill(i == 0 ? Color.DARKGREEN : Color.FORESTGREEN);
            g.fillOval(p.x()-radius, p.y()-radius, radius*2, radius*2);
        }
        drawEyes(g, motion);
    }

    /** Соединяет вершины пути и помечает сохранённые повороты.
     * @param g контекст рисования
     * @param motion состояние движения */
    private void drawTrail(GraphicsContext g, Motion motion) {
        var path = motion.trail();
        g.setLineWidth(1.7);
        g.setStroke(Color.STEELBLUE);
        g.beginPath();
        g.moveTo(path.get(0).x(), path.get(0).y());
        path.forEach(p -> g.lineTo(p.x(), p.y()));
        g.stroke();
        g.setFill(Color.FIREBRICK);
        for (int i = 1; i < path.size()-1; i++) {
            var p = path.get(i);
            if (p.distance() > 0) g.fillOval(p.x()-3, p.y()-3, 6, 6);
        }
    }

    /** Поворачивает глаза головы по направлению текущей скорости.
     * @param g контекст рисования
     * @param motion состояние движения */
    private void drawEyes(GraphicsContext g, Motion motion) {
        var head = motion.head();
        g.save();
        g.translate(head.x(), head.y());
        g.rotate(motion.heading());
        g.setFill(Color.WHITE);
        g.fillOval(1, -5, 3.5, 3.5);
        g.fillOval(1, 1.5, 3.5, 3.5);
        g.restore();
    }
}
