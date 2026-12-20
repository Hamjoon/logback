package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#iterator()}.
 */
public class StatusBase_iterator_3_STest {

    @Test
    public void testIterator() {
        // Create a concrete instance of the abstract StatusBase.
        // The concrete subclass must invoke one of the available constructors.
        StatusBase statusBase = new StatusBase(0, "test-origin", null) {
            @Override
            public String getOrigin() {
                return "test-origin";
            }
        };

        // Mock two Status objects and add them to the StatusBase.
        Status first = Mockito.mock(Status.class);
        Status second = Mockito.mock(Status.class);
        statusBase.add(first);
        statusBase.add(second);

        // Obtain the iterator and verify its behaviour.
        java.util.Iterator<Status> iterator = statusBase.iterator();
        assertNotNull("Iterator should not be null", iterator);

        // The iterator should return the statuses in the order they were added.
        assertTrue("Iterator should have a first element", iterator.hasNext());
        assertSame("First element should be the first added status", first, iterator.next());

        assertTrue("Iterator should have a second element", iterator.hasNext());
        assertSame("Second element should be the second added status", second, iterator.next());

        // No more elements should be present.
        assertFalse("Iterator should be exhausted", iterator.hasNext());
    }
}
