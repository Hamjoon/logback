package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;

import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SDTest {

    @Test
    public void testAppendEscapingCDATA_NoCdataEndMarker() {
        // Input without a CDATA end marker must be copied unchanged
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "Hello world");
        assertEquals("Hello world", sb.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleOccurrence() {
        // Input containing a single "]]>" must be escaped – the exact escaping
        // strategy is implementation‑dependent, but the result must not contain the
        // literal sequence "]]>".
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "a]]>b");
        String result = sb.toString();

        // The original parts must still be present
        assertTrue(result.startsWith("a"));
        assertTrue(result.endsWith("b"));

        // The illegal CDATA end marker must have been removed / escaped
        assertFalse("Result must not contain the raw CDATA end marker",
                result.contains("]]>"));
    }

    @Test
    public void testAppendEscapingCDATA_MultipleOccurrences() {
        // With several occurrences each must be escaped – again we only verify that
        // no raw "]]>" remains.
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "x]]>y]]>z");
        String result = sb.toString();

        // Original fragments must still be present in order
        assertTrue(result.startsWith("x"));
        assertTrue(result.contains("y"));
        assertTrue(result.endsWith("z"));

        // No raw CDATA end marker should survive
        assertFalse("Result must not contain the raw CDATA end marker",
                result.contains("]]>"));
    }

    @Test
    public void testAppendEscapingCDATA_NullInput() {
        // Null input must leave the builder untouched
        StringBuilder sb = new StringBuilder("init");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("init", sb.toString());
    }
}
