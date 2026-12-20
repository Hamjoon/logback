package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBDTest {

    // The value of Transform.CDATA_EMBEDED_END is private, so we duplicate it here.
    // In Logback's Transform class this constant is defined as "]]]]><![CDATA[>"
    private static final String CDATA_EMBEDED_END = "]]]]><![CDATA[>";

    @Test
    public void testAppendEscapingCDATA() {
        // 1. Null input should leave the builder unchanged
        StringBuilder sb = new StringBuilder("initial");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("initial", sb.toString());

        // 2. String without CDATA end should be appended unchanged
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "plain text");
        assertEquals("plain text", sb.toString());

        // 3. Single CDATA end sequence should be escaped correctly
        sb.setLength(0);
        String single = "before]]>after";
        String expectedSingle = "before" + CDATA_EMBEDED_END + "after";
        Transform.appendEscapingCDATA(sb, single);
        assertEquals(expectedSingle, sb.toString());

        // 4. Multiple CDATA end sequences should all be escaped
        sb.setLength(0);
        String multiple = "a]]>b]]>c]]>d";
        String expectedMultiple = "a" + CDATA_EMBEDED_END
                                + "b" + CDATA_EMBEDED_END
                                + "c" + CDATA_EMBEDED_END
                                + "d";
        Transform.appendEscapingCDATA(sb, multiple);
        assertEquals(expectedMultiple, sb.toString());

        // 5. CDATA end at the very end of the string should be escaped and not cause an IndexOutOfBounds
        sb.setLength(0);
        String endOnly = "ends with CDATA]]>";
        String expectedEndOnly = "ends with CDATA" + CDATA_EMBEDED_END;
        Transform.appendEscapingCDATA(sb, endOnly);
        assertEquals(expectedEndOnly, sb.toString());
    }
}
