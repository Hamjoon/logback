package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_STest {

    /**
     * Helper that verifies that a string does not contain the raw CDATA end sequence
     * {@code "]]>"}.
     */
    private static void assertNoRawCdataEnd(String result) {
        assertFalse("Result must not contain the raw CDATA end sequence \"]]>\"",
                result.contains("]]>"));
    }

    @Test
    public void testAppendEscapingCDATA_normalString() {
        // 1. Normal string without CDATA end sequence should be unchanged.
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "Hello world");
        assertEquals("Hello world", sb.toString());
    }

    @Test
    public void testAppendEscapingCDATA_singleCdataEnd() {
        // 2. Single CDATA end sequence should be escaped.
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "a]]>b");
        String result = sb.toString();

        // The result must not contain the raw "]]>" sequence.
        assertNoRawCdataEnd(result);

        // The result must still contain the original characters (apart from the escaped part)
        // and must start with the prefix before the CDATA end and end with the suffix after it.
        assertTrue(result.startsWith("a"));
        assertTrue(result.endsWith("b"));
    }

    @Test
    public void testAppendEscapingCDATA_multipleCdataEnds() {
        // 3. Multiple CDATA end sequences should all be escaped.
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "first]]>second]]>third");
        String result = sb.toString();

        // No raw CDATA end sequence should be present.
        assertNoRawCdataEnd(result);

        // Verify that the parts before, between and after the original CDATA ends are preserved.
        assertTrue(result.startsWith("first"));
        assertTrue(result.contains("second"));
        assertTrue(result.endsWith("third"));
    }

    @Test
    public void testAppendEscapingCDATA_onlyCdataEnds() {
        // 4. String consisting only of CDATA end sequences.
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "]]>]]>");
        String result = sb.toString();

        // No raw CDATA end sequence should be present.
        assertNoRawCdataEnd(result);

        // The result should be non‑empty and longer than the input (because escaping adds characters).
        assertTrue(result.length() > "]]>]]>".length());
    }

    @Test
    public void testAppendEscapingCDATA_nullInput() {
        // 5. Null input should leave the StringBuilder unchanged and not throw.
        StringBuilder sb = new StringBuilder("initial");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("initial", sb.toString());
    }
}
