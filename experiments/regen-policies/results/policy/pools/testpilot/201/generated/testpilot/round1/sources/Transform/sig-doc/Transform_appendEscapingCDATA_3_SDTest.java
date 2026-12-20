package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SDTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. No CDATA end sequence – should be copied unchanged
        StringBuilder sb1 = new StringBuilder();
        Transform.appendEscapingCDATA(sb1, "Hello world");
        assertEquals("Hello world", sb1.toString());

        // 2. Single occurrence of "]]>"
        StringBuilder sb2 = new StringBuilder();
        Transform.appendEscapingCDATA(sb2, "abc]]>def");
        // The illegal sequence is split into "]]]]><![CDATA[>"
        assertEquals("abc]]]]><![CDATA[>def", sb2.toString());

        // 3. Multiple occurrences of "]]>"
        StringBuilder sb3 = new StringBuilder();
        Transform.appendEscapingCDATA(sb3, "a]]>b]]>c");
        assertEquals("a]]]]><![CDATA[>b]]]]><![CDATA[>c", sb3.toString());

        // 4. Null input – should leave the StringBuilder unchanged (no NPE)
        StringBuilder sb4 = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(sb4, null);
        assertEquals("prefix", sb4.toString());
    }
}
