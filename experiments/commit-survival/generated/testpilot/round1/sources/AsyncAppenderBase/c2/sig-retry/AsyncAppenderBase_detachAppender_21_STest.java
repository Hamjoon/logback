package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Iterator;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(ch.qos.logback.core.Appender)}.
 */
public class AsyncAppenderBase_detachAppender_21_STest {

    /**
     * Helper that counts the number of attached appenders.
     */
    private static <E> int countAppenders(AppenderAttachable<E> attachable) {
        int count = 0;
        Iterator<Appender<E>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }

    @Test
    public void testDetachAppender() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for the purpose of the test
            }
        };

        // Mock an Appender that we can attach/detach
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Initially the appender list is empty
        assertEquals("Appender list should start empty", 0, countAppenders(asyncAppender));

        // Attach the mock appender
        asyncAppender.addAppender(mockAppender);
        assertEquals("Appender list should contain one element after add", 1, countAppenders(asyncAppender));

        // Detach the appender – should return true and remove it from the list
        boolean firstDetachResult = asyncAppender.detachAppender(mockAppender);
        assertTrue("First detach should return true", firstDetachResult);
        assertEquals("Appender list should be empty after successful detach", 0, countAppenders(asyncAppender));

        // The detach operation must not stop the appender (detach only removes it)
        Mockito.verify(mockAppender, Mockito.never()).stop();

        // Trying to detach the same appender again should return false
        boolean secondDetachResult = asyncAppender.detachAppender(mockAppender);
        assertFalse("Second detach should return false because the appender is no longer attached", secondDetachResult);
    }
}
