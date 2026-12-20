package ch.qos.logback.core.net;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#addTo(String)}.
 */
public class SMTPAppenderBase_addTo_29_SBTest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that allows us to inject a mock
     * {@link PatternLayoutBase} via {@link #makeNewToPatternLayout(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        // The mock layout that will be returned by makeNewToPatternLayout
        PatternLayoutBase<Object> layoutToReturn;

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // In the real implementation the pattern would be used, but for the test we
            // simply return the pre‑configured mock.
            return layoutToReturn;
        }

        // The abstract method from SMTPAppenderBase must be implemented.
        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sb) {
            // No‑op for test purposes.
        }

        // Expose the protected toPatternLayoutList for verification via reflection
        @SuppressWarnings("unchecked")
        List<PatternLayoutBase<Object>> getToPatternLayoutList() {
            try {
                Field f = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
                f.setAccessible(true);
                return (List<PatternLayoutBase<Object>>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testAddTo() {
        // ------------------------------------------------------------
        // 1. Verify that null or empty strings cause IllegalArgumentException
        // ------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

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

        // ------------------------------------------------------------
        // 2. Verify normal behaviour with a valid, trimmed address
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = (PatternLayoutBase<Object>) Mockito.mock(PatternLayoutBase.class);
        appender.layoutToReturn = mockLayout;

        // Call with surrounding whitespace to test trimming
        String address = "  user@example.com  ";
        appender.addTo(address);

        // Verify that the layout received the context and was started
        Mockito.verify(mockLayout).setContext(appender.getContext());
        Mockito.verify(mockLayout).start();

        // Verify that the layout was added to the internal list exactly once
        List<PatternLayoutBase<Object>> list = appender.getToPatternLayoutList();
        assertEquals("Expected exactly one layout in toPatternLayoutList", 1, list.size());
        assertSame("The layout stored in the list should be the mock we supplied", mockLayout, list.get(0));
    }
}
