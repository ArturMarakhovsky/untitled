package Practice10;



interface Scalable2D {
    double MIN_SCALE_FACTOR = 0.1;

    void scale(double factor);
}

interface Rotatable2D {
    void rotate(double angle);

    double getRotationAngle();
}

abstract class AbstractShape2D {

    private final String name;
    private double centerX;
    private double centerY;

    public AbstractShape2D(String name, double centerX, double centerY) {
        this.name = name;
        this.centerX = centerX;
        this.centerY = centerY;
    }

    public String getName() {
        return name;
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public abstract double getArea();

    public abstract double getPerimeter();

    public final double getIsoperimetricQuotient() {
        return (4 * Math.PI * getArea()) /
                (getPerimeter() * getPerimeter());
    }
}

class CircleShape extends AbstractShape2D implements Scalable2D {

    private double radius;

    public CircleShape(String name, double centerX, double centerY, double radius) {
        super(name, centerX, centerY);
        this.radius = radius;
    }

    @Override
    public void scale(double factor) {

        if (factor < MIN_SCALE_FACTOR) {
            factor = MIN_SCALE_FACTOR;
        }

        radius = radius * factor;

        System.out.println(
                "   [Scalable2D] '" + getName() +
                        "' масштабовано в " + factor +
                        " разів (новий r=" + radius + ")"
        );
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double getPerimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public String toString() {
        return "CircleShape['" + getName() +
                "', center=(" + getCenterX() +
                "; " + getCenterY() +
                "), r=" + radius +
                " | S=" + getArea() +
                ", P=" + getPerimeter() +
                ", Q=" + getIsoperimetricQuotient() +
                "]";
    }
}

class RectangleShape extends AbstractShape2D
        implements Scalable2D, Rotatable2D {

    private double width;
    private double height;
    private double rotationAngle;

    public RectangleShape(String name,
                          double centerX,
                          double centerY,
                          double width,
                          double height) {

        super(name, centerX, centerY);

        this.width = width;
        this.height = height;
        this.rotationAngle = 0;
    }

    @Override
    public void scale(double factor) {

        if (factor < MIN_SCALE_FACTOR) {
            factor = MIN_SCALE_FACTOR;
        }

        width = width * factor;
        height = height * factor;

        System.out.println(
                "   [Scalable2D] '" + getName() +
                        "' масштабовано в " +
                        factor +
                        " разів (" +
                        width +
                        "x" +
                        height +
                        ")"
        );
    }

    @Override
    public void rotate(double angle) {

        rotationAngle = rotationAngle + angle;

        System.out.println(
                "   [Rotatable2D] '" + getName() +
                        "' повернуто на +" +
                        angle +
                        "° (поточний кут: " +
                        rotationAngle +
                        "°)"
        );
    }

    @Override
    public double getRotationAngle() {
        return rotationAngle;
    }

    @Override
    public double getArea() {
        return width * height;
    }

    @Override
    public double getPerimeter() {
        return 2 * (width + height);
    }

    @Override
    public String toString() {
        return "RectangleShape['" + getName() +
                "', center=(" + getCenterX() +
                "; " + getCenterY() +
                "), " + width +
                "x" + height +
                ", angle=" + rotationAngle +
                "° | S=" + getArea() +
                ", P=" + getPerimeter() +
                ", Q=" + getIsoperimetricQuotient() +
                "]";
    }
}

final class ImmutableReferenceSquare extends AbstractShape2D {

    private final double side;

    public ImmutableReferenceSquare(String name,
                                    double centerX,
                                    double centerY,
                                    double side) {

        super(name, centerX, centerY);
        this.side = side;
    }

    @Override
    public double getArea() {
        return side * side;
    }

    @Override
    public double getPerimeter() {
        return side * 4;
    }

    @Override
    public String toString() {
        return "ImmutableReferenceSquare['" +
                getName() +
                "', center=(" +
                getCenterX() +
                "; " +
                getCenterY() +
                "), side=" +
                side +
                " | S=" +
                getArea() +
                ", P=" +
                getPerimeter() +
                ", Q=" +
                getIsoperimetricQuotient() +
                "]";
    }
}

public class Task1PolymorphicShapesAndTransforms {

    public static double calculateTotalArea(AbstractShape2D[] shapes) {

        double total = 0;

        for (AbstractShape2D shape : shapes) {
            total = total + shape.getArea();
        }

        return total;
    }

    public static void transformScene(AbstractShape2D[] shapes,
                                      double scaleFactor,
                                      double rotateDeg) {

        for (AbstractShape2D shape : shapes) {

            boolean transformed = false;

            if (shape instanceof Scalable2D s) {
                s.scale(scaleFactor);
                transformed = true;
            }

            if (shape instanceof Rotatable2D r) {
                r.rotate(rotateDeg);
                transformed = true;
            }

            if (!transformed) {
                System.out.println(
                        "   [Info] '" +
                                shape.getName() +
                                "' (final class) пропущено — не підтримує трансформації."
                );
            }
        }
    }

    public static void main(String[] args) {

        AbstractShape2D[] shapes = {
                new CircleShape("Коло-Лінза", 0, 0, 5),
                new RectangleShape("Рамка-А", 2, 3, 4, 6),
                new ImmutableReferenceSquare("Еталон-Квадрат", 10, 10, 5)
        };

        System.out.println("=============== ПОЛІМОРФНА ГЕОМЕТРІЯ ТА ІНТЕРФЕЙСИ ТРАНСФОРМАЦІЙ ===============");

        System.out.println();
        System.out.println("[СТАН СЦЕНИ ДО ТРАНСФОРМАЦІЇ]:");

        for (int i = 0; i < shapes.length; i++) {
            System.out.println((i + 1) + ". " + shapes[i]);
        }

        System.out.println(
                "Сумарна площа сцени: "
                        + calculateTotalArea(shapes)
                        + " кв.од."
        );

        System.out.println();
        System.out.println("-> Виконуємо пакетну трансформацію (scale x2.0, rotate +45.0°) через instanceof...");

        transformScene(shapes, 2.0, 45.0);

        System.out.println();
        System.out.println("[СТАН СЦЕНИ ПІСЛЯ ТРАНСФОРМАЦІЇ]:");

        for (int i = 0; i < shapes.length; i++) {
            System.out.println((i + 1) + ". " + shapes[i]);
        }

        System.out.println(
                "Нова сумарна площа сцени: "
                        + calculateTotalArea(shapes)
                        + " кв.од."
        );

        System.out.println("==============================================================================");
    }
}
