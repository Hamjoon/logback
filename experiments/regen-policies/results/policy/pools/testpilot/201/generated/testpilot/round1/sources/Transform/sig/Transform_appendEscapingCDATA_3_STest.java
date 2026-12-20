package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_STest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. Normal string without CDATA terminator should be copied verbatim.
        StringBuilder sb1 = new StringBuilder();
        String input1 = "simple text";
        Transform.appendEscapingCDATA(sb1, input1);
        assertEquals("simple text", sb1.toString());

        // 2. String containing a single CDATA end sequence should be escaped.
        StringBuilder sb2 = new StringBuilder();
        String input2 = "before]]>after";
        Transform.appendEscapingCDATA(sb2, input2);
        // Expected: the "]]>" is replaced with "]]]]><![CDATA[>"
        assertEquals("before]]]]><![CDATA[>after", sb2.toString());

        // 3. String containing multiple CDATA end sequences should have each escaped.
        StringBuilder sb3 = new StringBuilder();
        String input3 = "a]]>b]]>c";
        Transform.appendEscapingCDATA(sb3, input3);
        assertEquals("a]]]]><![CDATA[>b]]]]><![CDATA[>c", sb3.toString());

        // 4. Null input should leave the StringBuilder unchanged.
        StringBuilder sb4 = new StringBuilder("unchanged");
        Transform.appendEscapingCDATA(sb4, null);
        assertEquals("unchanged", sb4.toString());
    }
}
