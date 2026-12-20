package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBTest {

    // The escaped CDATA end sequence used by Transform.appendEscapingCDATA.
    // In Logback this value is defined as "]]]]><![CDATA[>".
    private static final String CDATA_EMBEDED_END = "]]]]><![CDATA[>";

    @Test
    public void testAppendEscapingCDATA() {
        // 1. null input should leave the builder unchanged
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("", sb.toString());

        // 2. string without CDATA end should be appended unchanged
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "Hello world");
        assertEquals("Hello world", sb.toString());

        // 3. single CDATA end sequence should be escaped
        sb.setLength(0);
        String single = "abc]]>def";
        Transform.appendEscapingCDATA(sb, single);
        assertEquals("abc" + CDATA_EMBEDED_END + "def", sb.toString());

        // 4. multiple CDATA end sequences should all be escaped
        sb.setLength(0);
        String multiple = "a]]>b]]>c";
        Transform.appendEscapingCDATA(sb, multiple);
        assertEquals("a" + CDATA_EMBEDED_END + "b" + CDATA_EMBEDED_END + "c",
                     sb.toString());

        // 5. CDATA end at the very end of the string
        sb.setLength(0);
        String endOnly = "xyz]]>";
        Transform.appendEscapingCDATA(sb, endOnly);
        assertEquals("xyz" + CDATA_EMBEDED_END, sb.toString());

        // 6. CDATA end at the very beginning of the string
        sb.setLength(0);
        String startOnly = "]]>start";
        Transform.appendEscapingCDATA(sb, startOnly);
        assertEquals(CDATA_EMBEDED_END + "start", sb.toString());
    }
}
