package Practice09;

class Point2D {

    private double x;
    private double y;

    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Point2D(Point2D other) {
        this.x = other.x;
        this.y = other.y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void translate(double dx, double dy) {
        x += dx;
        y += dy;
    }

    public double distanceTo(Point2D other) {

        double dx = other.x - x;
        double dy = other.y - y;

        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return "(" + x + "; " + y + ")";
    }
}
abstract class AbstractShape2D {

    private final String name;
    private final Point2D anchorPoint;

    public AbstractShape2D(String name, Point2D anchorPoint) {

        this.name = name;

        if (anchorPoint != null) {
            this.anchorPoint = new Point2D(anchorPoint);
        } else {
            this.anchorPoint = new Point2D(0, 0);
        }
    }

    public String getName() {
        return name;
    }

    public Point2D getAnchorPoint() {
        return new Point2D(anchorPoint);
    }

    public void moveBy(double dx, double dy) {
        anchorPoint.translate(dx, dy);
    }

    public abstract double getArea();

    public abstract double getPerimeter();

    @Override
    public String toString() {
        return name +
                ", центр=" + anchorPoint +
                ", площа=" + getArea() +
                ", периметр=" + getPerimeter();
    }
}
class Circle2D extends AbstractShape2D {

    private double radius;

    public Circle2D(String name, Point2D point, double radius) {

        super(name, point);

        if (radius > 0) {
            this.radius = radius;
        } else {
            this.radius = 1;
        }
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
        return "Circle2D[name='" +
                getName() +
                "', center=" +
                getAnchorPoint() +
                ", r=" +
                radius +
                ", S=" +
                getArea() +
                ", P=" +
                getPerimeter() +
                "]";
    }
}
class Rectangle2D extends AbstractShape2D {

    private double width;
    private double height;

    public Rectangle2D(
            String name,
            Point2D point,
            double width,
            double height
    ) {

        super(name, point);

        if (width > 0) {
            this.width = width;
        } else {
            this.width = 1;
        }

        if (height > 0) {
            this.height = height;
        } else {
            this.height = 1;
        }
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
        return "Rectangle2D[name='" +
                getName() +
                "', center=" +
                getAnchorPoint() +
                ", width=" +
                width +
                ", height=" +
                height +
                ", S=" +
                getArea() +
                ", P=" +
                getPerimeter() +
                "]";
    }
}
class RightTriangle2D extends AbstractShape2D {

    private double legA;
    private double legB;

    public RightTriangle2D(
            String name,
            Point2D point,
            double legA,
            double legB
    ) {

        super(name, point);

        if (legA > 0) {
            this.legA = legA;
        } else {
            this.legA = 1;
        }

        if (legB > 0) {
            this.legB = legB;
        } else {
            this.legB = 1;
        }
    }

    public double getHypotenuse() {
        return Math.sqrt(legA * legA + legB * legB);
    }

    @Override
    public double getArea() {
        return legA * legB / 2;
    }

    @Override
    public double getPerimeter() {
        return legA + legB + getHypotenuse();
    }

    @Override
    public String toString() {
        return "RightTriangle2D[name='" +
                getName() +
                "', center=" +
                getAnchorPoint() +
                ", a=" +
                legA +
                ", b=" +
                legB +
                ", c=" +
                getHypotenuse() +
                ", S=" +
                getArea() +
                ", P=" +
                getPerimeter() +
                "]";
    }
}
class GeometryCanvas {

    private final String title;
    private final AbstractShape2D[] shapes;
    private int count;

    public GeometryCanvas(String title, int size) {
        this.title = title;
        shapes = new AbstractShape2D[size];
    }

    public boolean addShape(AbstractShape2D shape) {

        if (shape == null) {
            return false;
        }

        if (count >= shapes.length) {
            return false;
        }

        shapes[count] = shape;
        count++;

        return true;
    }

    public double getTotalArea() {

        double total = 0;

        for (int i = 0; i < count; i++) {
            total += shapes[i].getArea();
        }

        return total;
    }

    public double getTotalPerimeter() {

        double total = 0;

        for (int i = 0; i < count; i++) {
            total += shapes[i].getPerimeter();
        }

        return total;
    }

    public AbstractShape2D findLargestShape() {

        if (count == 0) {
            return null;
        }

        AbstractShape2D largest = shapes[0];

        for (int i = 1; i < count; i++) {

            if (shapes[i].getArea() > largest.getArea()) {
                largest = shapes[i];
            }
        }

        return largest;
    }

    public void moveAllShapes(double dx, double dy) {

        for (int i = 0; i < count; i++) {
            shapes[i].moveBy(dx, dy);
        }
    }

    @Override
    public String toString() {

        String result = "Полотно: " + title + "\n";

        for (int i = 0; i < count; i++) {
            result += (i + 1) + ". " + shapes[i] + "\n";
        }

        return result;
    }
}
public class Task1CompositeShapesCanvas {

    public static void main(String[] args) {

        Point2D point = new Point2D(0, 0);

        Circle2D circle = new Circle2D("Коло-А", point, 5);
        Rectangle2D rectangle = new Rectangle2D(
                "Плита-Б",
                new Point2D(10, 5),
                4,
                6
        );

        RightTriangle2D triangle = new RightTriangle2D(
                "Клин-В",
                new Point2D(-3, 2),
                3,
                4
        );

        point.translate(100, 100);

        GeometryCanvas canvas = new GeometryCanvas(
                "Інженерне креслення №1",
                5
        );

        canvas.addShape(circle);
        canvas.addShape(rectangle);
        canvas.addShape(triangle);

        System.out.println("=============== ГЕОМЕТРИЧНЕ ПОЛОТНО ===============");
        System.out.println(canvas);

        System.out.println("Сумарна площа: " + canvas.getTotalArea());
        System.out.println("Сумарний периметр: " + canvas.getTotalPerimeter());

        AbstractShape2D largest = canvas.findLargestShape();

        if (largest != null) {
            System.out.println("Найбільша фігура: " + largest.getName());
        }

        System.out.println("Переміщуємо всі фігури...");
        canvas.moveAllShapes(5, -2);

        System.out.println(canvas);
    }
}
