package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSubject()}.
 *
 * The test verifies two behaviours:
 * <ul>
 *   <li>If no {@code subjectLayout} is configured, the plain {@code subject}
 *       string set via {@code setSubject} is returned.</li>
 *   <li>If a {@code subjectLayout} is configured, its result overrides the
 *       plain {@code subject} value.</li>
 * </ul>
 */
public class SMTPAppenderBase_getSubject_10_STest {

    /**
     * Concrete minimal implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public void start() {
            // No‑op – not needed for this test.
        }

        @Override
        public void stop() {
            // No‑op – not needed for this test.
        }

        /**
         * {@link SMTPAppenderBase} declares this method as abstract. For the purpose
         * of the test we can simply return {@code null} because the method is not
         * exercised by {@link #getSubject()}.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testGetSubject() {
        // --------------------------------------------------------------------
        // 1. Verify that the plain subject string is returned when no layout is set.
        // --------------------------------------------------------------------
        DummySMTPAppender appender = new DummySMTPAppender();
        String plainSubject = "plain‑subject";
        appender.setSubject(plainSubject);

        // The method under test.
        String result1 = appender.getSubject();

        assertEquals("When no subjectLayout is configured, getSubject() should return the plain subject",
                     plainSubject, result1);

        // --------------------------------------------------------------------
        // 2. Verify that a configured subjectLayout overrides the plain subject.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        // The layout is expected to be called with a null event (SMTPAppenderBase#getSubject()
        // does not pass an event object). Return a distinct string.
        Mockito.when(mockLayout.doLayout(Mockito.any())).thenReturn("layout‑subject");

        // Install the mock layout.
        appender.setSubjectLayout(mockLayout);

        // The method under test should now delegate to the layout.
        String result2 = appender.getSubject();

        assertEquals("When a subjectLayout is configured, getSubject() should return the layout result",
                     "layout‑subject", result2);

        // Verify that the layout's doLayout method was indeed invoked.
        Mockito.verify(mockLayout, Mockito.atLeastOnce()).doLayout(Mockito.any());
    }
}
