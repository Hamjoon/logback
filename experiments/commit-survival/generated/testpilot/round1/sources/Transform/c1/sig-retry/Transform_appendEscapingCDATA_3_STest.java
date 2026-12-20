package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_STest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. Simple string without CDATA end sequence – should be unchanged.
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, "Hello world");
        assertEquals("Hello world", sb.toString());

        // 2. Single occurrence of the CDATA end sequence.
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "a]]>b");
        // The sequence "]]>" is escaped as "]]>]]&gt;<![CDATA[]"
        assertEquals("a]]>]]&gt;<![CDATA[]b", sb.toString());

        // 3. Multiple occurrences – each must be escaped.
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "x]]>y]]>z");
        // Each "]]>" is escaped in the same way.
        assertEquals("x]]>]]&gt;<![CDATA[]y]]>]]&gt;<![CDATA[]z", sb.toString());

        // 4. Empty string – should leave the builder unchanged.
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "");
        assertEquals("", sb.toString());

        // 5. String that already contains the escape pattern – it should be left untouched
        //    (the method only replaces the literal "]]>" sequence).
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "already escaped ]]]]><![CDATA[> text");
        assertEquals("already escaped ]]]]><![CDATA[> text", sb.toString());
    }
}
