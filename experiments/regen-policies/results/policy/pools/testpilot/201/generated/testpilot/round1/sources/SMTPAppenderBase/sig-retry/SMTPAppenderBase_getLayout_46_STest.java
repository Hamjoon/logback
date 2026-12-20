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
     * Verifies that {@code getLayout()} returns {@code null} before a layout is set
     * and returns the exact layout instance after it has been set.
     */
    @Test
    public void testGetLayout() {
        // Create a concrete instance of the abstract SMTPAppenderBase.
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default no layout is configured.
        assertNull("Layout should be null before being set", appender.getLayout());

        // Create a mock Layout and assign it.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // The getter must return the same instance that was set.
        assertSame("Layout getter should return the layout that was set", mockLayout, appender.getLayout());
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op: we only need a concrete class to instantiate.
        }

        /**
         * The abstract method from {@link SMTPAppenderBase} that creates a layout
         * based on a pattern. For the purpose of this test we can simply return {@code null}
         * because the method is never invoked.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        /**
         * Another abstract method required by {@link SMTPAppenderBase}. It is also
         * irrelevant for the current test, so we return {@code null}.
         */
        @Override
        protected Layout<Object> makeSubjectLayout(String pattern) {
            return null;
        }
    }
}
