package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_stop_9_STest {

    /**
     * Verify that {@link SiftingAppenderBase#stop()} stops all child appenders
     * and clears the internal appender map.
     */
    @Test
    public void testStop() {
        // Create a concrete instance of the abstract SiftingAppenderBase
        TestSiftingAppender sut = new TestSiftingAppender();

        // Prepare a mock child appender
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        // Put the mock into the protected appender map
        sut.appenderMap.put("key", mockAppender);

        // Invoke the method under test
        sut.stop();

        // The child appender must have been stopped
        verify(mockAppender, times(1)).stop();

        // The internal map must be cleared
        assertTrue("Appender map should be empty after stop()", sut.appenderMap.isEmpty());
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} that allows us
     * to instantiate the abstract class for testing purposes.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) {
            // Not needed for this test
            return null;
        }

        @Override
        public void start() {
            // No-op – we don't need the full start logic for this test
        }
    }
}
