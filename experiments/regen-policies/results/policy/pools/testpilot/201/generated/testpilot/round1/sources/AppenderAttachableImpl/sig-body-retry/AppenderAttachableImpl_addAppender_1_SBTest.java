package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Iterator;

public class AppenderAttachableImpl_addAppender_1_SBTest {

    @Test
    public void testAddAppender() {
        // Arrange
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Act: add a non‑null appender
        attachable.addAppender(mockAppender);

        // Assert: the appender list contains the added appender exactly once
        assertEquals("Appender list size should be 1 after first addition", 1, countAppenders(attachable));
        assertSame("The stored appender should be the same instance that was added",
                mockAppender, firstAppender(attachable));

        // Act: add the same appender again (should not duplicate)
        attachable.addAppender(mockAppender);

        // Assert: size remains unchanged
        assertEquals("Appender list size should remain 1 when adding duplicate", 1, countAppenders(attachable));

        // Act & Assert: adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }

    /** Helper that counts the number of attached appenders. */
    private int countAppenders(AppenderAttachableImpl<Object> attachable) {
        int count = 0;
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }

    /** Helper that returns the first attached appender, or null if none. */
    private Appender<Object> firstAppender(AppenderAttachableImpl<Object> attachable) {
        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        return it.hasNext() ? it.next() : null;
    }
}
