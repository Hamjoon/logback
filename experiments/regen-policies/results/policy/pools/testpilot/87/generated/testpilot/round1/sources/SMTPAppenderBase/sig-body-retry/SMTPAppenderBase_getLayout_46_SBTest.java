package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getLayout()}.
 */
public class SMTPAppenderBase_getLayout_46_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code getLayout()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void fillBuffer(CyclicBufferTracker<Object> cb) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBufferTracker<Object> cb) {
            // No‑op for testing
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we do not need a real layout.
            // Returning null is acceptable because the method is never invoked.
            return null;
        }
    }

    @Test
    public void testGetLayout() {
        // Create the concrete appender
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout and set it on the appender
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        assertSame("getLayout should return the Layout that was set via setLayout",
                mockLayout, appender.getLayout());
    }
}
