package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setLayout(Layout)}.
 */
public class SyslogAppenderBase_setLayout_14_STest {

    /**
     * Verifies that {@code setLayout} stores the supplied layout and that a subsequent
     * {@code getLayout} returns exactly the same instance (including handling of {@code null}).
     */
    @Test
    public void testSetLayout() {
        // Arrange: create a concrete SyslogAppenderBase instance and a mock Layout.
        DummySyslogAppender appender = new DummySyslogAppender();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // Act: set a non‑null layout and verify it is stored.
        appender.setLayout(mockLayout);
        assertSame("The layout returned by getLayout() should be the same instance that was set",
                mockLayout, appender.getLayout());

        // Act: set a null layout and verify the field is cleared.
        appender.setLayout(null);
        assertNull("After setting a null layout, getLayout() should return null", appender.getLayout());
    }

    /**
     * Minimal concrete subclass of {@link SyslogAppenderBase} required for testing.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: we only need a concrete class to exercise setLayout/getLayout.
        }

        // -----------------------------------------------------------------
        // Required abstract method implementations from SyslogAppenderBase
        // -----------------------------------------------------------------
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a generic INFO severity (6) – the actual value is irrelevant for this test.
            return 6;
        }

        @Override
        protected Facility getFacility() {
            // Use a standard facility; the concrete value does not matter for the layout test.
            return Facility.USER;
        }

        // -----------------------------------------------------------------
        // Expose the protected getLayout method for the test (optional, but keeps the test clean).
        // -----------------------------------------------------------------
        @Override
        public Layout<String> getLayout() {
            return super.getLayout();
        }
    }
}
