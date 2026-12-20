package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAndStopAllAppenders()}.
 */
public class AsyncAppenderBase_detachAndStopAllAppenders_21_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that
     * simply discards the logged events. This allows us to instantiate the
     * abstract class for testing purposes.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the attach/detach behaviour.
        }
    }

    @Test
    public void testDetachAndStopAllAppenders() {
        // Arrange: create the async appender and a mock child appender.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("mock");

        // Attach the mock appender.
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached before detach", asyncAppender.isAttached(mockAppender));
        assertNotNull("Appender should be retrievable by name before detach",
                asyncAppender.getAppender("mock"));

        // Act: detach and stop all attached appenders.
        asyncAppender.detachAndStopAllAppenders();

        // Assert: the mock appender's stop() method must have been invoked exactly once.
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // The appender must no longer be attached.
        assertFalse("Appender should no longer be attached after detach",
                asyncAppender.isAttached(mockAppender));
        assertNull("Appender should not be retrievable by name after detach",
                asyncAppender.getAppender("mock"));
    }
}
