package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link AppenderAttachableImpl#iteratorForAppenders()}.
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_STest {

    @Test
    public void testIteratorForAppenders() {
        // Create the attachable and two mock appenders
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Add the two appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Obtain an iterator and collect its elements
        Iterator<Appender<String>> iterator = attachable.iteratorForAppenders();
        List<Appender<String>> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // Verify that the iterator contains exactly the two added appenders in order
        assertEquals("Iterator should contain two elements", 2, iterated.size());
        assertSame("First element should be appender1", appender1, iterated.get(0));
        assertSame("Second element should be appender2", appender2, iterated.get(1));

        // Verify that the iterator does not support remove()
        iterator = attachable.iteratorForAppenders();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        iterator.next(); // advance once
        try {
            iterator.remove();
            fail("Expected UnsupportedOperationException when calling remove() on iterator");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Obtain a snapshot iterator, then add a third appender
        Iterator<Appender<String>> snapshot = attachable.iteratorForAppenders();
        @SuppressWarnings("unchecked")
        Appender<String> appender3 = (Appender<String>) Mockito.mock(Appender.class);
        attachable.addAppender(appender3);

        // The snapshot iterator must still see only the first two appenders
        List<Appender<String>> snapshotList = new ArrayList<>();
        while (snapshot.hasNext()) {
            snapshotList.add(snapshot.next());
        }
        assertEquals("Snapshot iterator should still contain two elements", 2, snapshotList.size());
        assertThat("Snapshot order must be unchanged", snapshotList, Matchers.contains(appender1, appender2));

        // A fresh iterator must now see all three appenders
        Iterator<Appender<String>> fresh = attachable.iteratorForAppenders();
        List<Appender<String>> freshList = new ArrayList<>();
        fresh.forEachRemaining(freshList::add);
        assertEquals("Fresh iterator should contain three elements", 3, freshList.size());
        assertThat("Fresh iterator order must include the newly added appender", freshList,
                Matchers.contains(appender1, appender2, appender3));
    }
}
