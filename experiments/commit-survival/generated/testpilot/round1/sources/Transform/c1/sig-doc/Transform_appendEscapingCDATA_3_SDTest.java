package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SDTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. No CDATA end sequence – output should be unchanged.
        StringBuilder sb1 = new StringBuilder();
        Transform.appendEscapingCDATA(sb1, "Hello World");
        assertEquals("Hello World", sb1.toString());

        // 2. Single occurrence of "]]>" – it must be escaped.
        StringBuilder sb2 = new StringBuilder();
        Transform.appendEscapingCDATA(sb2, "Start]]>End");
        // Expected split: "Start]]]]><![CDATA[>End"
        assertEquals("Start]]]]><![CDATA[>End", sb2.toString());

        // 3. Multiple occurrences – each must be escaped.
        StringBuilder sb3 = new StringBuilder();
        Transform.appendEscapingCDATA(sb3, "a]]>b]]>c");
        // Expected: "a]]]]><![CDATA[>b]]]]><![CDATA[>c"
        assertEquals("a]]]]><![CDATA[>b]]]]><![CDATA[>c", sb3.toString());

        // 4. Null input – method should be a no‑op and leave the builder unchanged.
        StringBuilder sb4 = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(sb4, null);
        assertEquals("prefix", sb4.toString());
    }
}
