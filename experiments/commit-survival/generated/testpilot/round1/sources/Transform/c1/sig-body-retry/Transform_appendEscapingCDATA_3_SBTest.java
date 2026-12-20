package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Transform_appendEscapingCDATA_3_SBTest {

    /**
     * Retrieves the value of the private constant {@code CDATA_EMBEDED_END}
     * from {@link Transform} via reflection.
     */
    private static String getEmbeddedEnd() {
        try {
            Field f = Transform.class.getDeclaredField("CDATA_EMBEDED_END");
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access CDATA_EMBEDED_END", e);
        }
    }

    @Test
    public void testAppendEscapingCDATA() {
        String embeddedEnd = getEmbeddedEnd();

        // 1. null input should leave the builder unchanged
        StringBuilder sb1 = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(sb1, null);
        assertEquals("prefix", sb1.toString());

        // 2. string without CDATA end marker is appended unchanged
        StringBuilder sb2 = new StringBuilder();
        String input2 = "Hello World";
        Transform.appendEscapingCDATA(sb2, input2);
        assertEquals("Hello World", sb2.toString());

        // 3. single CDATA end marker is replaced with the embedded end constant
        StringBuilder sb3 = new StringBuilder();
        String input3 = "Start]]>End";
        Transform.appendEscapingCDATA(sb3, input3);
        String expected3 = "Start" + embeddedEnd + "End";
        assertEquals(expected3, sb3.toString());

        // 4. multiple CDATA end markers are all replaced
        StringBuilder sb4 = new StringBuilder();
        String input4 = "a]]>b]]>c";
        Transform.appendEscapingCDATA(sb4, input4);
        String expected4 = "a" + embeddedEnd + "b" + embeddedEnd + "c";
        assertEquals(expected4, sb4.toString());

        // 5. CDATA end marker at the very end of the string is handled correctly
        StringBuilder sb5 = new StringBuilder();
        String input5 = "foo]]>";
        Transform.appendEscapingCDATA(sb5, input5);
        String expected5 = "foo" + embeddedEnd;
        assertEquals(expected5, sb5.toString());
    }
}
