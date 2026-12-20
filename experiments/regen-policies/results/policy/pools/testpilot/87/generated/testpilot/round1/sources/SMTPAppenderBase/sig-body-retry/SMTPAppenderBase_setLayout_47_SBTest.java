package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setLayout(Layout)}.
 */
public class SMTPAppenderBase_setLayout_47_SBTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that exposes the protected
     * {@code layout} field via a getter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // expose the protected layout field for verification
        Layout<Object> getLayoutField() {
            return this.layout;
        }

        // -----------------------------------------------------------------
        // Abstract methods required by SMTPAppenderBase – provide trivial
        // implementations because they are not relevant for this test.
        // -----------------------------------------------------------------
        @Override
        public String makeSubject(Object event) {
            return "subject";
        }

        @Override
        public String makeBody(CyclicBuffer<Object> cb) {
            return "body";
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return null or a simple mock if desired.
            return null;
        }
    }

    @Test
    public void testSetLayout() {
        // Arrange: create the appender and a mock Layout
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Act: set the layout
        appender.setLayout(mockLayout);

        // Assert: the internal layout field should reference the same instance
        assertSame("The layout set via setLayout should be stored internally",
                mockLayout, appender.getLayoutField());
    }
}
