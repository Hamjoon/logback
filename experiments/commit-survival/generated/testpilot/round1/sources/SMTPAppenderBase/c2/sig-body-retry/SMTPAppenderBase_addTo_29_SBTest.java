package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#addTo(String)}.
 */
public class SMTPAppenderBase_addTo_29_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it in the test without pulling in the full logback‑classic
     * module.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String makeSubject(Object event) {
            return null;
        }

        @Override
        protected String makeBody(Object event) {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public Layout<Object> getBodyLayout() {
            return null;
        }
    }

    @Test
    public void testAddTo() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a concrete SMTPAppender (the test implementation) and a
        // mocked Context so we can verify that the created PatternLayoutBase
        // receives the same context.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // -----------------------------------------------------------------
        // 1) Verify that null or empty strings cause IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            appender.addTo(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null or empty <to> property", e.getMessage());
        }

        try {
            appender.addTo("");
            fail("Expected IllegalArgumentException for empty argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Null or empty <to> property", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2) Valid input – the method should trim the string, create a
        //    PatternLayoutBase, set its context, start it and store it in the
        //    internal toPatternLayoutList.
        // -----------------------------------------------------------------
        String rawTo = "  test@example.com  ";
        appender.addTo(rawTo);

        // Access the protected field 'toPatternLayoutList' via reflection.
        Field listField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<PatternLayoutBase<?>> toPatternLayoutList =
                (List<PatternLayoutBase<?>>) listField.get(appender);

        // Exactly one layout should have been added.
        assertEquals(1, toPatternLayoutList.size());

        PatternLayoutBase<?> layout = toPatternLayoutList.get(0);

        // The pattern stored in the layout must be the trimmed value.
        assertEquals("test@example.com", layout.getPattern());

        // The layout must have received the same context we set on the appender.
        assertSame(mockContext, layout.getContext());

        // The layout must have been started.
        assertTrue(layout.isStarted());
    }
}
