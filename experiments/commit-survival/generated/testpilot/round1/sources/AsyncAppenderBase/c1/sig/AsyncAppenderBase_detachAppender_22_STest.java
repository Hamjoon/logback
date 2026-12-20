package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(String)}.
 */
public class AsyncAppenderBase_detachAppender_22_STest {

    @Test
    public void testDetachAppender() {
        // Create a concrete AsyncAppenderBase (the class is abstract) with a no‑op append implementation.
        AsyncAppenderBase<Object> asyncAppender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no operation – we are only interested in the attach/detach logic.
            }
        };
        asyncAppender.start(); // start the appender so that internal structures are initialised.

        // Mock an Appender and give it a deterministic name.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender.
        asyncAppender.addAppender(mockAppender);
        assertNotNull("Appender should be attached before detaching", asyncAppender.getAppender("myAppender"));

        // Detach the attached appender – expect true.
        boolean detached = asyncAppender.detachAppender("myAppender");
        assertTrue("detachAppender should return true for an existing appender", detached);
        assertNull("Appender should no longer be present after detaching", asyncAppender.getAppender("myAppender"));

        // Attempt to detach a non‑existent appender – expect false.
        boolean notDetached = asyncAppender.detachAppender("nonexistent");
        assertFalse("detachAppender should return false when the appender name is unknown", notDetached);
    }
}
