package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link Transform#appendEscapingCDATA(StringBuilder, String)}.
 * <p>
 * The original test accessed {@code Transform.CDATA_EMBEDED_END} directly,
 * but that field is {@code private}.  The fix obtains the value via reflection
 * (making the test independent of the field's visibility) and uses it to build
 * the expected strings.
 */
public class Transform_appendEscapingCDATA_3_SBTest {

    /** Retrieves the value of the private static constant {@code CDATA_EMBEDED_END}. */
    private static String getEmbeddedCdataEnd() {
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
        String embeddedEnd = getEmbeddedCdataEnd();

        // 1. null input should leave the builder unchanged
        StringBuilder sb = new StringBuilder("initial");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("initial", sb.toString());

        // 2. string without CDATA end should be appended unchanged
        sb.setLength(0);
        Transform.appendEscapingCDATA(sb, "plain text");
        assertEquals("plain text", sb.toString());

        // 3. single CDATA end marker should be replaced with the embedded form
        sb.setLength(0);
        String single = "before]]>after";
        Transform.appendEscapingCDATA(sb, single);
        String expectedSingle = "before" + embeddedEnd + "after";
        assertEquals(expectedSingle, sb.toString());

        // 4. multiple CDATA end markers should all be replaced
        sb.setLength(0);
        String multiple = "a]]>b]]>c]]>d";
        Transform.appendEscapingCDATA(sb, multiple);
        String expectedMultiple = "a" + embeddedEnd
                                + "b" + embeddedEnd
                                + "c" + embeddedEnd
                                + "d";
        assertEquals(expectedMultiple, sb.toString());

        // 5. CDATA end at the very end of the string should be handled correctly
        sb.setLength(0);
        String endAtTail = "start]]>";
        Transform.appendEscapingCDATA(sb, endAtTail);
        String expectedEndAtTail = "start" + embeddedEnd;
        assertEquals(expectedEndAtTail, sb.toString());
    }
}
