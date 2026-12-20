package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getLayout()}.
 */
public class SMTPAppenderBase_getLayout_46_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for test purposes.
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test; return null.
            return null;
        }
    }

    @Test
    public void testGetLayout() {
        // Arrange: create the concrete appender.
        TestSMTPAppender appender = new TestSMTPAppender();

        // Act & Assert: the default layout should be null.
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Arrange: create a mock Layout instance.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Act: set the layout.
        appender.setLayout(mockLayout);

        // Assert: getLayout should return the same instance that was set.
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
