package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getToList()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only testing configuration handling
        }

        /**
         * The core {@code SMTPAppenderBase} now requires a concrete
         * {@link PatternLayoutBase} for each “to” address.  This method creates
         * a simple {@link PatternLayout} that just stores the address as its
         * pattern.
         */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            // the layout needs a context; the base appender supplies one
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testGetToList() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Add the recipients one‑by‑one (the current API does not provide a
        // comma‑separated setter).
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.com");
        appender.addTo("carol@example.org");

        List<PatternLayoutBase<Object>> toList = appender.getToList();

        // Verify that the list is correctly built and that each layout holds
        // the expected e‑mail address as its pattern.
        assertNotNull("toList should not be null after adding addresses", toList);
        assertEquals("Expected three e‑mail addresses", 3, toList.size());

        assertEquals("alice@example.com", toList.get(0).getPattern().trim());
        assertEquals("bob@example.com",   toList.get(1).getPattern().trim());
        assertEquals("carol@example.org", toList.get(2).getPattern().trim());
    }
}
