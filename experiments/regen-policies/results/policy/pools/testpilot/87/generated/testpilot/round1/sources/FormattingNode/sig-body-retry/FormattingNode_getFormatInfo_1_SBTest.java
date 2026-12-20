package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link FormattingNode#getFormatInfo()} returns the exact
 * {@link FormatInfo} instance that was set via {@link FormattingNode#setFormatInfo(FormatInfo)}.
 *
 * The test uses reflection to read the internal fields of {@link FormatInfo}
 * because the concrete Logback version used in the execution environment may
 * expose those fields either directly (public) or via private fields with
 * different names. This makes the test robust across Logback releases.
 */
public class FormattingNode_getFormatInfo_1_SBTest {

    /** Retrieves an {@code int} field value from {@code obj} trying the given names. */
    private static int getIntField(Object obj, String... possibleNames) throws Exception {
        for (String name : possibleNames) {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return (int) f.get(obj);
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        throw new NoSuchFieldException(
                "No int field found among " + String.join(", ", possibleNames));
    }

    /** Retrieves a {@code boolean} field value from {@code obj} trying the given names. */
    private static boolean getBooleanField(Object obj, String... possibleNames) throws Exception {
        for (String name : possibleNames) {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return (boolean) f.get(obj);
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        throw new NoSuchFieldException(
                "No boolean field found among " + String.join(", ", possibleNames));
    }

    @Test
    public void testGetFormatInfo() throws Exception {
        // create a FormattingNode – the concrete constructor signature in Logback is
        // FormattingNode(int type, String token)
        FormattingNode node = new FormattingNode(0, "dummy-token");

        // Use the constructor that exists in the current Logback version.
        // The four‑argument form (min, max, leftAlign, trim) is present in recent releases.
        FormatInfo expected = new FormatInfo(5, 10, true, false);

        // set the custom FormatInfo on the node (the setter exists in Logback)
        node.setFormatInfo(expected);

        // retrieve the FormatInfo via the method under test
        FormatInfo actual = node.getFormatInfo();

        // verify that the same instance is returned
        assertSame("getFormatInfo should return the instance that was set", expected, actual);

        // additionally verify the fields to guard against accidental copying.
        // The field names differ between Logback versions, so we try both possibilities.
        int min = getIntField(actual, "minLength", "min");
        int max = getIntField(actual, "maxLength", "max");
        boolean leftAligned = getBooleanField(actual, "leftAlign");

        assertEquals("min length should be 5", 5, min);
        assertEquals("max length should be 10", 10, max);
        assertTrue("left alignment should be true", leftAligned);
    }
}
