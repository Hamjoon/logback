package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#iteratorForAppenders()}.
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_SBTest {

    @Test
    public void testIteratorForAppenders() {
        // Create the attachable instance for a generic Object payload
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Create two mock appenders
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender3 = (Appender<Object>) Mockito.mock(Appender.class);

        // Attach the first two appenders
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Obtain an iterator – because the underlying list is a COWArrayList,
        // this iterator should be a snapshot of the state at this moment.
        Iterator<Appender<Object>> snapshotIter = attachable.iteratorForAppenders();

        // Verify that the snapshot iterator sees exactly the two attached appenders
        assertTrue("Iterator should have first element", snapshotIter.hasNext());
        assertSame("First element should be appender1", appender1, snapshotIter.next());

        assertTrue("Iterator should have second element", snapshotIter.hasNext());
        assertSame("Second element should be appender2", appender2, snapshotIter.next());

        assertFalse("Iterator should be exhausted", snapshotIter.hasNext());

        // Add a third appender *after* the iterator was created
        attachable.addAppender(appender3);

        // The previously obtained iterator must NOT see the newly added appender
        assertFalse("Snapshot iterator must remain exhausted after later modifications", snapshotIter.hasNext());

        // A fresh iterator should now see all three appenders
        Iterator<Appender<Object>> freshIter = attachable.iteratorForAppenders();
        assertTrue(freshIter.hasNext());
        assertSame(appender1, freshIter.next());
        assertTrue(freshIter.hasNext());
        assertSame(appender2, freshIter.next());
        assertTrue(freshIter.hasNext());
        assertSame(appender3, freshIter.next());
        assertFalse(freshIter.hasNext());
    }
}
