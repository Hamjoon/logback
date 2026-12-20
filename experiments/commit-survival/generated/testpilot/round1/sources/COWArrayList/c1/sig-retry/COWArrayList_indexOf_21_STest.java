package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_indexOf_21_STest {

    @Test
    public void testIndexOf() {
        // Empty list should return -1 for any element
        COWArrayList<String> emptyList = new COWArrayList<String>();
        assertEquals(-1, emptyList.indexOf("any"));

        // Populate list with several elements, including a null
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("alpha");
        list.add("beta");
        list.add(null);
        list.add("gamma");

        // Verify correct indices for existing elements
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(1, list.indexOf("beta"));
        assertEquals(2, list.indexOf(null));
        assertEquals(3, list.indexOf("gamma"));

        // Element not present should yield -1
        assertEquals(-1, list.indexOf("delta"));

        // Adding a duplicate element – indexOf must return the first occurrence
        list.add("alpha");
        assertEquals(0, list.indexOf("alpha"));

        // Test with custom objects that rely on equals()
        class Foo {
            final int id;
            Foo(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).id == this.id;
            }
            @Override public int hashCode() { return id; }
        }

        COWArrayList<Foo> fooList = new COWArrayList<Foo>();
        Foo foo1 = new Foo(1);
        Foo foo2 = new Foo(2);
        fooList.add(foo1);
        fooList.add(foo2);

        // A different instance with the same state should be found
        Foo foo1Copy = new Foo(1);
        assertEquals(0, fooList.indexOf(foo1Copy));

        // After removal, the element should no longer be found
        fooList.remove(foo1);
        assertEquals(-1, fooList.indexOf(foo1Copy));
    }
}
