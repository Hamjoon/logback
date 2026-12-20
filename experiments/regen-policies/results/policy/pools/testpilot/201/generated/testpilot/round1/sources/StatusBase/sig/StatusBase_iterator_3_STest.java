package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the {@code iterator()} method of {@link StatusBase}.
 */
public class StatusBase_iterator_3_STest {

    @Test
    public void testIterator() {
        // Create a real‑method mock of StatusBase so we can use the actual implementation
        // of the iterator while keeping the class instantiable even if it is abstract.
        StatusBase statusBase = Mockito.mock(StatusBase.class, Mockito.CALLS_REAL_METHODS);

        // Create two distinct Status objects (they can be simple mocks – we only care about identity).
        Status first = Mockito.mock(Status.class);
        Status second = Mockito.mock(Status.class);

        // Add the statuses to the StatusBase.
        statusBase.add(first);
        statusBase.add(second);

        // Obtain the iterator and collect the elements.
        Iterator<Status> iterator = statusBase.iterator();
        List<Status> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        // Verify that the iterator returns the statuses in the order they were added.
        assertThat(collected, Matchers.contains(first, second));
    }
}
