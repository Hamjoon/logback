package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import java.util.Iterator;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#iteratorForAppenders()}.
 */
public class AppenderAttachableImpl_iteratorForAppenders_3_SDTest {

    @Test
    public void testIteratorForAppenders() {
        // Create an attachable instance with no appenders attached.
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // When no appenders are attached the iterator should be non‑null but empty.
        Iterator<Appender<String>> emptyIterator = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null when no appenders are attached", emptyIterator);
        assertFalse("Iterator should have no elements when no appenders are attached", emptyIterator.hasNext());

        // Create two mock appenders.
        @SuppressWarnings("unchecked")
        Appender<String> appender1 = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender2 = (Appender<String>) Mockito.mock(Appender.class);

        // Attach the mock appenders.
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);

        // Retrieve the iterator and verify its contents and order.
        Iterator<Appender<String>> iterator = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null after appenders are attached", iterator);
        assertTrue("Iterator should have a first element", iterator.hasNext());
        assertSame("First element should be the first attached appender", appender1, iterator.next());
        assertTrue("Iterator should have a second element", iterator.hasNext());
        assertSame("Second element should be the second attached appender", appender2, iterator.next());
        assertFalse("Iterator should be exhausted after two elements", iterator.hasNext());
    }
}
