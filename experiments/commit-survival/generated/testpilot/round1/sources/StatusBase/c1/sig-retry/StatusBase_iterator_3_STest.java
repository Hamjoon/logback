package ch.qos.logback.core.status;

import org.junit.Test;
import java.util.Iterator;
import static org.junit.Assert.*;

public class StatusBase_iterator_3_STest {

    @Test
    public void testIterator() {
        // Create a parent status and two child statuses using the concrete Status class
        Status parent = new Status(0, "parent");
        Status child1 = new Status(0, "child1");
        Status child2 = new Status(0, "child2");

        // Add children to the parent
        parent.add(child1);
        parent.add(child2);

        // Obtain the iterator and verify its behaviour
        Iterator<Status> iterator = parent.iterator();

        // The iterator should return the children in the order they were added
        assertTrue("Iterator should have first element", iterator.hasNext());
        Status first = iterator.next();
        assertEquals("First child message should match", "child1", first.getMessage());

        assertTrue("Iterator should have second element", iterator.hasNext());
        Status second = iterator.next();
        assertEquals("Second child message should match", "child2", second.getMessage());

        // No more elements should be present
        assertFalse("Iterator should be exhausted", iterator.hasNext());
    }
}
