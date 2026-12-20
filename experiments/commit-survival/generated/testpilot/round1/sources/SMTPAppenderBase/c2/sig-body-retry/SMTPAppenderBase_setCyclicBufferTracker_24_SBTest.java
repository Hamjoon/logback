package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setCyclicBufferTracker(CyclicBufferTracker)}.
 */
public class SMTPAppenderBase_setCyclicBufferTracker_24_SBTest {

    /**
     * A minimal concrete subclass that exposes the protected {@code cbTracker}
     * field via a public getter so that we can verify the effect of the setter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        private static final long serialVersionUID = 1L;

        public CyclicBufferTracker<Object> getCbTracker() {
            return this.cbTracker;
        }

        // The abstract methods of SMTPAppenderBase are not needed for this test,
        // but we must provide concrete implementations to make the class instantiable.

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing purposes.
        }

        @Override
        public void start() {
            // No‑op for testing purposes.
        }

        @Override
        public void stop() {
            // No‑op for testing purposes.
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // No‑op implementation sufficient for the test.
            return null;
        }
    }

    @Test
    public void testSetCyclicBufferTracker() {
        // Arrange: create the appender and a mock CyclicBufferTracker
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = Mockito.mock(CyclicBufferTracker.class);

        // Act: set the mock tracker
        appender.setCyclicBufferTracker(mockTracker);

        // Assert: the internal field should now reference the mock tracker
        assertSame("The cbTracker field should be set to the provided instance",
                mockTracker, appender.getCbTracker());
    }
}
