package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#getAppender(String)}.
 */
public class AsyncAppenderBase_getAppender_19_SBTest {

    /**
     * Verifies that {@code getAppender(String)} returns the appender that was
     * previously added with the same name, and returns {@code null} for an
     * unknown name.
     */
    @Test
    public void testGetAppender() {
        // Create a concrete instance of the abstract AsyncAppenderBase.
        TestAsyncAppender async = new TestAsyncAppender();

        // Mock an appender and give it a name.
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender to the async appender.
        async.addAppender(mockAppender);

        // The same appender should be returned when queried by its name.
        Appender<String> retrieved = async.getAppender("myAppender");
        assertSame("Appender retrieved by name should be the same instance that was added", mockAppender, retrieved);

        // Querying a non‑existent name must yield null.
        assertNull("Requesting an unknown appender name should return null", async.getAppender("unknown"));
    }

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for test purposes.
        }

        @Override
        public String getName() {
            return "testAsyncAppender";
        }

        @Override
        public void start() {
            // No‑op for test purposes.
        }

        @Override
        public void stop() {
            // No‑op for test purposes.
        }
    }
}
