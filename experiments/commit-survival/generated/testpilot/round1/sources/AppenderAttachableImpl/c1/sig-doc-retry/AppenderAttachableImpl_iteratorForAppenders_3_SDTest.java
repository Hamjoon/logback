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
        // Create an attachable without any appenders attached.
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // When no appenders are attached the iterator should be non‑null but empty.
        Iterator<Appender<String>> emptyIterator = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null when no appenders are attached", emptyIterator);
        assertFalse("Iterator should have no elements when no appenders are attached", emptyIterator.hasNext());

        // Attach a mock appender.
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = Mockito.mock(Appender.class);
        attachable.addAppender(mockAppender);

        // Retrieve the iterator and verify its contents.
        Iterator<Appender<String>> iterator = attachable.iteratorForAppenders();
        assertNotNull("Iterator should not be null after an appender is added", iterator);
        assertTrue("Iterator should have at least one element", iterator.hasNext());

        // The iterator should return the same appender that was added.
        Appender<String> retrieved = iterator.next();
        assertSame("Iterator should return the exact appender that was added", mockAppender, retrieved);

        // No more elements should be present.
        assertFalse("Iterator should have no more elements after the single appender", iterator.hasNext());
    }
}
