package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_STest {

    /**
     * A minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it and exercise {@code setPattern(String)}.
     */
    private static class MinimalHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return "";
        }

        @Override
        public void start() {
            // No‑op – we only need the object to be usable for setPattern/getPattern.
        }
    }

    @Test
    public void testSetPattern() {
        // Arrange: create a fresh layout instance.
        MinimalHTMLLayout layout = new MinimalHTMLLayout();

        // Pre‑condition: the default pattern should be null (as defined in the
        // superclass PatternLayoutBase).
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Act: set a new conversion pattern.
        String newPattern = "%date %level %msg%n";
        layout.setPattern(newPattern);

        // Assert: the getter must return the exact pattern we set.
        assertEquals("Pattern returned by getPattern() must match the value supplied to setPattern()",
                newPattern, layout.getPattern());

        // Additionally, verify that the internal parser has been (re)created.
        // The parser field is protected in PatternLayoutBase, so we can access it
        // directly via the subclass.
        Parser parser = layout.getParser();
        assertNotNull("Parser should be instantiated after setting a pattern", parser);
        // The parser should hold the same pattern string we supplied.
        assertEquals("Parser's pattern must be identical to the layout's pattern",
                newPattern, parser.getPattern());
    }
}
