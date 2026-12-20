package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setCyclicBufferTracker(CyclicBufferTracker)}.
 */
public class SMTPAppenderBase_setCyclicBufferTracker_24_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and expose the protected {@code cyclicBufferTracker} field.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> makeSubjectLayout() {
            return new DummyLayout();
        }

        @Override
        public Layout<Object> makeBodyLayout() {
            return new DummyLayout();
        }

        /**
         * Simple {@link Layout} implementation required by the abstract methods.
         */
        private static class DummyLayout implements Layout<Object> {

            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public String getContentType() {
                return "text/plain";
            }
        }

        /**
         * Expose the protected field for verification.
         */
        public CyclicBufferTracker<Object> getCyclicBufferTracker() {
            return this.cyclicBufferTracker;
        }
    }

    @Test
    public void testSetCyclicBufferTracker() {
        // Arrange: create the appender and a mock tracker
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = Mockito.mock(CyclicBufferTracker.class);

        // Act: set the tracker
        appender.setCyclicBufferTracker(mockTracker);

        // Assert: the internal field must reference the same instance we passed
        assertSame("The cyclic buffer tracker should be set to the supplied instance",
                mockTracker, appender.getCyclicBufferTracker());
    }
}
