package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SDTest {

    /**
     * Helper that verifies that a CDATA‑ending sequence (" ]]&gt; ") does not appear
     * in the resulting string and that the original content is preserved in order.
     */
    private static void assertCdataEscaped(String original, StringBuilder result) {
        String escaped = result.toString();

        // The raw CDATA end sequence must never be present
        assertFalse("Escaped string must not contain the raw CDATA end sequence \"]]>\"",
                escaped.contains("]]>"));

        // The original text (without the CDATA end marker) must appear in order
        String[] parts = original.split("]]>", -1);
        int index = 0;
        for (String part : parts) {
            if (!part.isEmpty()) {
                int found = escaped.indexOf(part, index);
                assertTrue("Part \"" + part + "\" should appear in the escaped string", found >= 0);
                index = found + part.length();
            }
        }

        // At least one CDATA start marker should have been inserted when the original
        // contained a CDATA end sequence.
        if (original.contains("]]>")) {
            assertTrue("Escaped string should contain a CDATA start marker \"<![CDATA[\"",
                    escaped.contains("<![CDATA["));
        }
    }

    @Test
    public void testAppendEscapingCDATA_NoCdataSequence() {
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "Hello World");
        assertEquals("Hello World", sb.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleOccurrence() {
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "Start]]>End");
        assertCdataEscaped("Start]]>End", sb);
    }

    @Test
    public void testAppendEscapingCDATA_MultipleOccurrences() {
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "a]]>b]]>c");
        assertCdataEscaped("a]]>b]]>c", sb);
    }

    @Test
    public void testAppendEscapingCDATA_NullInput() {
        StringBuilder sb = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("prefix", sb.toString());
    }
}
