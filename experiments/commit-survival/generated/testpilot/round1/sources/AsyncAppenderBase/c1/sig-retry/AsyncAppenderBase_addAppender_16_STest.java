package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Tests for {@link AsyncAppenderBase#addAppender(Appender)}.
 */
public class AsyncAppenderBase_addAppender_16_STest {

    @Test
    public void testAddAppender() {
        // Create a minimal concrete AsyncAppenderBase instance
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we are only interested in the addAppender logic
            }
        };

        // Mock an appender and give it a name
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("mock");

        // Add the mock appender – should be attached without error
        asyncAppender.addAppender(mockAppender);

        // Verify that the appender is now attached
        int count = 0;
        Iterator<Appender<Object>> it = asyncAppender.iteratorForAppenders();
        while (it.hasNext()) {
            count++;
            it.next();
        }
        assertEquals("Appender count should be 1 after adding", 1, count);
        assertSame("The attached appender should be the mock we added",
                mockAppender, asyncAppender.getAppender("mock"));

        // Adding a null appender must throw IllegalArgumentException (delegated to AppenderAttachableImpl)
        try {
            asyncAppender.addAppender(null);
            fail("Expected IllegalArgumentException when adding a null appender");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
