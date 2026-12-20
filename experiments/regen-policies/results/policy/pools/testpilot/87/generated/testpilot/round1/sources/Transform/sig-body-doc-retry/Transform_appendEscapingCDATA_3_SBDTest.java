package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBDTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. Null input should leave the builder unchanged
        StringBuilder sb = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("prefix", sb.toString());

        // 2. String without CDATA end marker should be appended unchanged
        sb.setLength(0);
        sb.append("start");
        Transform.appendEscapingCDATA(sb, "hello world");
        // The method should simply append the string when no CDATA end marker is present
        assertEquals("starthello world", sb.toString());

        // 3. Single CDATA end marker (]]>) should be escaped correctly
        sb.setLength(0);
        sb.append("a");
        Transform.appendEscapingCDATA(sb, "foo]]>bar");
        // According to Transform, CDATA_EMBEDED_END = "]]]]><![CDATA[>"
        String expectedSingle = "afoo]]]]><![CDATA[>bar";
        assertEquals(expectedSingle, sb.toString());

        // 4. Multiple CDATA end markers should all be escaped
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "x]]>y]]>z");
        String expectedMultiple = "x]]]]><![CDATA[>y]]]]><![CDATA[>z";
        assertEquals(expectedMultiple, sb.toString());
    }
}
