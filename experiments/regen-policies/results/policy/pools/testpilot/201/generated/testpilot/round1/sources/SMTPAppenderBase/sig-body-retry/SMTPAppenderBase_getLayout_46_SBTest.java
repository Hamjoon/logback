package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#getLayout()}.
 */
public class SMTPAppenderBase_getLayout_46_SBTest {

    @Test
    public void testGetLayout() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<String> appender = new SMTPAppenderBase<String>() {
            @Override
            protected void sendBuffer(CyclicBuffer<String> cb) {
                // No‑op for testing
            }

            @Override
            protected Layout<String> makeNewToPatternLayout(String pattern) {
                // Not needed for this test – return null
                return null;
            }
        };

        // Initially the layout should be null
        assertNull("Layout should be null before it is set", appender.getLayout());

        // Create a mock Layout and set it on the appender
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // Verify that getLayout returns the same instance that was set
        assertSame("getLayout should return the layout that was set", mockLayout, appender.getLayout());
    }
}
