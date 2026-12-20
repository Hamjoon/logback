package ch.qos.logback.core.status;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;

import java.util.Iterator;

import static org.junit.Assert.*;

public class StatusBase_iterator_3_STest {

    @Test
    public void testIterator() {
        // Create a concrete parent StatusBase instance via an anonymous subclass
        StatusBase parent = new StatusBase() {
            @Override
            public int getLevel() {
                // Use INFO level for the test parent
                return Status.INFO;
            }
        };

        // Create two child status objects
        InfoStatus child1 = new InfoStatus("first message", parent);
        InfoStatus child2 = new InfoStatus("second message", parent);

        // Add the children to the parent
        parent.add(child1);
        parent.add(child2);

        // Obtain the iterator
        Iterator<Status> iterator = parent.iterator();

        // Verify the iterator yields the children in insertion order
        assertNotNull("Iterator should not be null", iterator);
        assertTrue("Iterator should have first element", iterator.hasNext());
        assertSame("First element should be child1", child1, iterator.next());

        assertTrue("Iterator should have second element", iterator.hasNext());
        assertSame("Second element should be child2", child2, iterator.next());

        assertFalse("Iterator should be exhausted after two elements", iterator.hasNext());
    }
}
