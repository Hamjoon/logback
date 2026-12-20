package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#getLayout()}.
 */
public class SMTPAppenderBase_getLayout_46_SBTest {

    /**
     * Verifies that {@code getLayout()} returns {@code null} before a layout is set,
     * and returns the exact layout instance after {@code setLayout(...)} is called.
     */
    @Test
    public void testGetLayout() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        TestSMTPAppender appender = new TestSMTPAppender();

        // Initially no layout should be configured
        assertNull("Layout should be null before being set", appender.getLayout());

        // Create a mock Layout instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Set the layout and verify that the same instance is returned
        appender.setLayout(mockLayout);
        assertSame("getLayout() should return the layout that was set", mockLayout, appender.getLayout());
    }

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String makeSubject(Object event) {
            // Simple deterministic subject for the abstract method
            return "test-subject";
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we can return null; the method is not used.
            return null;
        }
    }
}
