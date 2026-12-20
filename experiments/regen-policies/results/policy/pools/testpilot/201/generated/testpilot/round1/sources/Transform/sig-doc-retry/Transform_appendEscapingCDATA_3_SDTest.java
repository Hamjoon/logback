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
        String result2 = sb2.toString();

        // The illegal CDATA end sequence must be escaped / split
        assertFalse("Result must not contain the illegal CDATA end sequence",
                result2.contains("]]>"));
        assertTrue("Result must contain the original prefix", result2.startsWith("abc"));
        assertTrue("Result must contain the original suffix", result2.endsWith("def"));
        assertTrue("Result should contain a CDATA start marker after escaping",
                result2.contains("<![CDATA["));

        // 3. Multiple occurrences of "]]>"
        StringBuilder sb3 = new StringBuilder();
        Transform.appendEscapingCDATA(sb3, "a]]>b]]>c");
        String result3 = sb3.toString();

        // No illegal CDATA end sequence should remain
        assertFalse("Result must not contain the illegal CDATA end sequence",
                result3.contains("]]>"));
        // Original fragments must still be present in order
        assertTrue("Result must start with 'a'", result3.startsWith("a"));
        assertTrue("Result must contain 'b' after the first escaped segment", result3.contains("b"));
        assertTrue("Result must end with 'c'", result3.endsWith("c"));
        // There should be two CDATA start markers (one for each escaped occurrence)
        int cdataCount = result3.split("<!\\[CDATA\\[" , -1).length - 1;
        assertEquals("There should be two CDATA start markers", 2, cdataCount);

        // 4. Null input – should leave the StringBuilder unchanged (no NPE)
        StringBuilder sb4 = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(sb4, null);
        assertEquals("prefix", sb4.toString());
    }
}
