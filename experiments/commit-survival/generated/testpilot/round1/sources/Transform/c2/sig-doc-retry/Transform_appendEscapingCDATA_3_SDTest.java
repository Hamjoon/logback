package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SDTest {

    @Test
    public void testAppendEscapingCDATA() {
        // 1. String containing multiple CDATA‑end sequences should be escaped correctly.
        // The implementation escapes the CDATA end marker "]]>" as "]]&gt;<![CDATA["
        // and inserts a new CDATA section after each occurrence.
        StringBuilder sb1 = new StringBuilder();
        Transform.appendEscapingCDATA(sb1, "abc]]>def]]>ghi");
        assertEquals("abc]]&gt;<![CDATA[def]]&gt;<![CDATA[ghi", sb1.toString());

        // 2. String without any CDATA‑end sequence must be appended unchanged
        // (apart from normal XML escaping performed by the method, which does not
        // affect plain text without special characters).
        StringBuilder sb2 = new StringBuilder();
        Transform.appendEscapingCDATA(sb2, "plain text without special marker");
        assertEquals("plain text without special marker", sb2.toString());

        // 3. Null input must leave the StringBuilder untouched (no NPE, no modification).
        StringBuilder sb3 = new StringBuilder("already present");
        Transform.appendEscapingCDATA(sb3, null);
        assertEquals("already present", sb3.toString());
    }
}
