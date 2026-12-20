// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Iterator;

// ch.qos.logback.core.util.COWArrayList
// public void add(int index, E element)
public class COWArrayList_add_19_STest {

    @Test
    public void testAdd() {
        // Basic insertion and order preservation
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("third");
        list.add(1, "second"); // insert in the middle

        assertEquals(3, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));

        // Append at the end using add(int, E)
        list.add(3, "fourth");
        assertEquals(4, list.size());
        assertEquals("fourth", list.get(3));

        // Inserting a null element
        list.add(2, null);
        assertEquals(5, list.size());
        assertNull(list.get(2));
        // Elements after the null shift correctly
        assertEquals("third", list.get(3));

        // Verify that illegal indexes throw IndexOutOfBoundsException
        try {
            list.add(-1, "bad");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.add(100, "bad");
            fail("Expected IndexOutOfBoundsException for index beyond size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Copy‑on‑write semantics: an iterator should see a snapshot taken before modification
        COWArrayList<String> cow = new COWArrayList<>();
        cow.add("x");
        cow.add("y");
        Iterator<String> it = cow.iterator(); // snapshot of ["x","y"]
        cow.add(0, "z"); // modify after iterator creation

        assertEquals("x", it.next());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }
}
