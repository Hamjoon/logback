package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. null input – builder should stay unchanged
        StringBuilder sb = new StringBuilder("initial");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("initial", sb.toString());

        // 2. string without CDATA end – should be appended unchanged
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "Hello world");
        assertEquals("Hello world", sb.toString());

        // 3. single CDATA end – should be replaced with the embedded form
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "Start ]]> End");
        assertEquals("Start " + "]]]]><![CDATA[>" + " End", sb.toString());

        // 4. multiple CDATA ends – each occurrence must be replaced
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "a]]>b]]>c");
        assertEquals("a" + "]]]]><![CDATA[>" + "b" + "]]]]><![CDATA[>" + "c", sb.toString());

        // 5. CDATA end at the very end of the string – replacement should be appended
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "foo]]>");
        assertEquals("foo" + "]]]]><![CDATA[>", sb.toString());
    }
}
