package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;
import java.util.ArrayList;

/**
 * Tests for {@link COWArrayList#contains(Object)}.
 */
public class COWArrayList_contains_3_STest {

    @Test
    public void testContains() {
        // empty list – should not contain anything
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        assertFalse("Empty list must not contain \"a\"", list.contains("a"));
        assertFalse("Empty list must not contain null", list.contains(null));

        // add a few elements
        list.add("a");
        list.add("b");
        list.add("c");

        // positive matches
        assertTrue("List should contain \"a\"", list.contains("a"));
        assertTrue("List should contain \"b\"", list.contains("b"));
        assertTrue("List should contain \"c\"", list.contains("c"));

        // negative match
        assertFalse("List should not contain \"d\"", list.contains("d"));

        // null handling – add null and verify
        list.add(null);
        assertTrue("List should contain null after it was added", list.contains(null));

        // verify that contains works with an equal but not identical object
        String anotherA = new String("a");
        assertTrue("List should contain an object equal to \"a\" even if not the same instance",
                list.contains(anotherA));

        // verify that contains respects the equals contract of a custom type
        class Point {
            final int x, y;
            Point(int x, int y) { this.x = x; this.y = y; }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Point)) return false;
                Point p = (Point) o;
                return x == p.x && y == p.y;
            }
            @Override public int hashCode() { return Objects.hash(x, y); }
        }

        COWArrayList<Point> pointList = new COWArrayList<>(new ArrayList<>());
        Point p1 = new Point(1, 2);
        pointList.add(p1);
        Point p2 = new Point(1, 2); // equal to p1 but different instance
        assertTrue("List should contain an equal Point instance", pointList.contains(p2));
        Point p3 = new Point(2, 3);
        assertFalse("List should not contain a different Point", pointList.contains(p3));
    }
}
