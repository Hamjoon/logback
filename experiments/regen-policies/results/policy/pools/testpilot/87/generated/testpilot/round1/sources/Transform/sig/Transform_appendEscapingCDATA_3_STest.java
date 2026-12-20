package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_STest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. Normal string without CDATA end sequence should be unchanged.
        StringBuilder sb1 = new StringBuilder();
        Transform.appendEscapingCDATA(sb1, "Hello world");
        assertEquals("Hello world", sb1.toString());

        // 2. Single CDATA end sequence should be escaped.
        StringBuilder sb2 = new StringBuilder();
        Transform.appendEscapingCDATA(sb2, "a]]>b");
        assertEquals("a]]]]><![CDATA[>b", sb2.toString());

        // 3. Multiple CDATA end sequences should all be escaped.
        StringBuilder sb3 = new StringBuilder();
        Transform.appendEscapingCDATA(sb3, "first]]>second]]>third");
        assertEquals("first]]]]><![CDATA[>second]]]]><![CDATA[>third", sb3.toString());

        // 4. String consisting only of CDATA end sequences.
        StringBuilder sb4 = new StringBuilder();
        Transform.appendEscapingCDATA(sb4, "]]>]]>");
        assertEquals("]]]]><![CDATA[>]]]]><![CDATA[>", sb4.toString());

        // 5. Null input should leave the StringBuilder unchanged and not throw.
        StringBuilder sb5 = new StringBuilder("initial");
        Transform.appendEscapingCDATA(sb5, null);
        assertEquals("initial", sb5.toString());
    }
}
