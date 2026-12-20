package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#getAppender(String)}.
 */
public class AsyncAppenderBase_getAppender_19_SBTest {

    /**
     * Verifies that {@code getAppender(String)} returns the appender previously
     * attached to the internal {@link AppenderAttachableImpl} and returns {@code null}
     * for an unknown name.
     */
    @Test
    public void testGetAppender() {
        // Create a concrete AsyncAppenderBase instance (the class is abstract)
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // Create a mock Appender and give it a deterministic name
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Attach the mock appender to the internal AppenderAttachableImpl
        asyncAppender.getAppenderAttachableImpl().addAppender(mockAppender);

        // The method under test should retrieve the same instance by name
        Appender<String> retrieved = asyncAppender.getAppender("myAppender");
        assertSame("Appender retrieved by name should be the same instance that was added", mockAppender, retrieved);

        // Requesting a non‑existent name must yield null
        assertNull("Requesting an unknown appender name should return null", asyncAppender.getAppender("unknown"));
    }

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        // expose the protected aai field for test manipulation
        AppenderAttachableImpl<String> getAppenderAttachableImpl() {
            return this.aai;
        }

        @Override
        protected void append(String eventObject) {
            // No‑op: we are only interested in the getAppender logic
        }
    }
}
