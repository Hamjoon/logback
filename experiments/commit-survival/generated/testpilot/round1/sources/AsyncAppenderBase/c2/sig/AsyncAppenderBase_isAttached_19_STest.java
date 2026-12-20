package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AsyncAppenderBase_isAttached_19_STest {

    @Test
    public void testIsAttached() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Mock an Appender that the AsyncAppenderBase can attach to
        Appender<String> mockAppender = Mockito.mock(Appender.class);

        // Initially the mock appender should not be attached
        assertFalse("Appender should not be attached before addAppender()", asyncAppender.isAttached(mockAppender));

        // Attach the mock appender and verify isAttached returns true
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(mockAppender));

        // Detach the mock appender and verify isAttached returns false again
        asyncAppender.detachAppender(mockAppender);
        assertFalse("Appender should not be attached after detachAppender()", asyncAppender.isAttached(mockAppender));
    }
}
