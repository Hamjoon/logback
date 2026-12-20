package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getLayout()}.
 */
public class SMTPAppenderBase_getLayout_46_STest {

    @Test
    public void testGetLayout() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Simple stub implementation – not needed for this test
                return null;
            }
        };

        // By default the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Set a mock Layout and verify that the getter returns the same instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);
        assertSame("Getter should return the layout that was set", mockLayout, appender.getLayout());
    }
}
