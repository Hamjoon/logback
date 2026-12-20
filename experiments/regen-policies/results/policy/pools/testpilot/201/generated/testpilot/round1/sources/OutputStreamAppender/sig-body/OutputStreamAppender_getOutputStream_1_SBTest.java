package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;

/**
 * Tests for {@link OutputStreamAppender#getOutputStream()}.
 */
public class OutputStreamAppender_getOutputStream_1_SBTest {

    /**
     * Verifies that {@code getOutputStream()} returns the exact instance that was
     * previously supplied via {@code setOutputStream(OutputStream)}.
     */
    @Test
    public void testGetOutputStream() {
        // Arrange: create a mock OutputStream and a concrete appender instance.
        OutputStream mockStream = Mockito.mock(OutputStream.class);
        DummyAppender appender = new DummyAppender();

        // Act: set the mock stream and retrieve it.
        appender.setOutputStream(mockStream);
        OutputStream retrieved = appender.getOutputStream();

        // Assert: the retrieved stream is the same instance that was set.
        assertSame("The OutputStream returned by getOutputStream() should be the same instance set via setOutputStream()", 
                   mockStream, retrieved);
    }

    /**
     * Minimal concrete subclass of {@link OutputStreamAppender} required for testing.
     * The generic type is {@code Object} because the test does not depend on any
     * specific logging event type.
     */
    private static class DummyAppender extends OutputStreamAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op: this test only concerns the output stream handling.
        }
    }
}
