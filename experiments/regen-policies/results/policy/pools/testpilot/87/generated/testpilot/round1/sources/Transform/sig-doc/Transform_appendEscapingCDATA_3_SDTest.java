package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SDTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. No CDATA end marker – should be copied unchanged
        StringBuilder sb1 = new StringBuilder();
        Transform.appendEscapingCDATA(sb1, "Hello world");
        assertEquals("Hello world", sb1.toString());

        // 2. Single occurrence of "]]>" – should be escaped
        StringBuilder sb2 = new StringBuilder();
        Transform.appendEscapingCDATA(sb2, "a]]>b");
        assertEquals("a]]]]><![CDATA[>b", sb2.toString());

        // 3. Multiple occurrences – each must be escaped
        StringBuilder sb3 = new StringBuilder();
        Transform.appendEscapingCDATA(sb3, "x]]>y]]>z");
        assertEquals("x]]]]><![CDATA[>y]]]]><![CDATA[>z", sb3.toString());

        // 4. Null input – should leave the builder untouched
        StringBuilder sb4 = new StringBuilder("init");
        Transform.appendEscapingCDATA(sb4, null);
        assertEquals("init", sb4.toString());
    }
}
