package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. null input should leave the builder unchanged
        StringBuilder sb = new StringBuilder("initial");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("initial", sb.toString());

        // 2. string without CDATA end should be appended unchanged
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "plain text");
        assertEquals("plain text", sb.toString());

        // 3. single CDATA end marker should be replaced with the embedded form
        sb.setLength(0);
        String single = "before]]>after";
        Transform.appendEscapingCDATA(sb, single);
        String expectedSingle = "before" + Transform.CDATA_EMBEDED_END + "after";
        assertEquals(expectedSingle, sb.toString());

        // 4. multiple CDATA end markers should all be replaced
        sb.setLength(0);
        String multiple = "a]]>b]]>c]]>d";
        Transform.appendEscapingCDATA(sb, multiple);
        String expectedMultiple = "a" + Transform.CDATA_EMBEDED_END
                                + "b" + Transform.CDATA_EMBEDED_END
                                + "c" + Transform.CDATA_EMBEDED_END
                                + "d";
        assertEquals(expectedMultiple, sb.toString());

        // 5. CDATA end at the very end of the string should be handled correctly
        sb.setLength(0);
        String endAtTail = "start]]>";
        Transform.appendEscapingCDATA(sb, endAtTail);
        String expectedEndAtTail = "start" + Transform.CDATA_EMBEDED_END;
        assertEquals(expectedEndAtTail, sb.toString());
    }
}
