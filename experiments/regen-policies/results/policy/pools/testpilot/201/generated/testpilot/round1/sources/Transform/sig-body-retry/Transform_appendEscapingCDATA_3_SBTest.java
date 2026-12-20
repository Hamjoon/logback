package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBTest {

    /**
     * Helper that verifies that the transformed string no longer contains the CDATA
     * termination sequence "]]>" and that the original content before and after each
     * occurrence is preserved.
     */
    private void assertCdataEscaped(String original, String transformed) {
        // The CDATA end marker must be removed
        assertFalse("Transformed string must not contain the CDATA end marker \"]]>\"",
                transformed.contains("]]>"));

        // If the original was null, the transformed should be null as well
        if (original == null) {
            assertNull(transformed);
            return;
        }

        // Split the original on the CDATA end marker
        String[] parts = original.split("]]>", -1); // keep trailing empty strings

        // Re‑assemble the expected string by concatenating the parts and checking that
        // each part appears in the transformed string in the correct order.
        int index = 0;
        for (String part : parts) {
            if (!part.isEmpty()) {
                int pos = transformed.indexOf(part, index);
                assertTrue("Part \"" + part + "\" not found in the transformed string at the expected position.", pos >= 0);
                index = pos + part.length();
            }
        }
    }

    @Test
    public void testAppendEscapingCDATA() {
        // 1. null input – builder should stay unchanged (null is ignored)
        StringBuilder sb = new StringBuilder("initial");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("initial", sb.toString());

        // 2. string without CDATA end – should be appended unchanged
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "Hello world");
        assertEquals("Hello world", sb.toString());

        // 3. single CDATA end – must be escaped (exact escaping format is implementation‑dependent)
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "Start ]]> End");
        assertCdataEscaped("Start ]]> End", sb.toString());

        // 4. multiple CDATA ends – each occurrence must be escaped
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "a]]>b]]>c");
        assertCdataEscaped("a]]>b]]>c", sb.toString());

        // 5. CDATA end at the very end of the string – replacement should be appended
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "foo]]>");
        assertCdataEscaped("foo]]>", sb.toString());
    }
}
