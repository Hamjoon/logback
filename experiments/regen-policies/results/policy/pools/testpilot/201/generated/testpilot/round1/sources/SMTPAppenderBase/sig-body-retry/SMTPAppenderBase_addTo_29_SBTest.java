package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_addTo_29_SBTest {

    /**
     * Tests that {@code SMTPAppenderBase#addTo(String)}:
     * <ul>
     *   <li>throws {@link IllegalArgumentException} for {@code null} or empty input, and</li>
     *   <li>adds a correctly initialised {@link PatternLayoutBase} to the internal list for a valid address.</li>
     * </ul>
     */
    @Test
    public void testAddTo() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract SMTPAppenderBase
        // -----------------------------------------------------------------
        MySMTPAppender appender = new MySMTPAppender();
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // Access the private/protected list that stores the generated layouts
        Field listField = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<PatternLayoutBase<Object>> toPatternLayoutList =
                (List<PatternLayoutBase<Object>>) listField.get(appender);
        assertTrue("pre‑condition: list should start empty", toPatternLayoutList.isEmpty());

        // -----------------------------------------------------------------
        // Act & Assert – illegal arguments
        // -----------------------------------------------------------------
        try {
            appender.addTo(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            // expected
        }

        try {
            appender.addTo("   "); // empty after trim
            fail("Expected IllegalArgumentException for empty argument");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // Act – valid address (with surrounding whitespace)
        // -----------------------------------------------------------------
        String rawAddress = "  user@example.com  ";
        appender.addTo(rawAddress);

        // -----------------------------------------------------------------
        // Assert – one layout added, correctly initialised
        // -----------------------------------------------------------------
        assertEquals("Exactly one layout should have been added", 1, toPatternLayoutList.size());
        PatternLayoutBase<Object> addedLayout = toPatternLayoutList.get(0);
        assertEquals("The pattern stored in the layout must be trimmed",
                "user@example.com", addedLayout.getPattern());

        // Verify that the layout was given the same context and started
        // (the start() call sets the 'started' flag – we can check it via reflection)
        Field startedField = PatternLayoutBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        boolean started = (boolean) startedField.get(addedLayout);
        assertTrue("The layout should have been started", started);
    }

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} required for testing.
     */
    private static class MySMTPAppender extends SMTPAppenderBase<Object> {

        /**
         * Creates a new {@link PatternLayoutBase} for a given {@code to} address.
         * This mirrors the behaviour of the real implementation but keeps it simple
         * for the purpose of the unit test.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String to) {
            PatternLayoutBase<Object> layout = new PatternLayoutBase<>();
            layout.setPattern(to);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        // The following methods are not required for the current test.
        // They are left with default (null) implementations to satisfy the compiler
        // in case the superclass declares them abstract in older versions.
        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        @Override
        public Layout<Object> getBodyLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }
    }
}
