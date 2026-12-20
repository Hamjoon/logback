package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Test for {@link BoldBlueCompositeConverter#getForegroundColorCode(Object)}.
 * The method is protected, so we access it via reflection.
 *
 * This test avoids a direct compile‑time reference to {@code ANSIConstants.BLUE}
 * because some versions of Logback expose the blue constant under a different
 * name (e.g. {@code BLUE_FG}).  The constant is obtained reflectively at runtime,
 * making the test robust across Logback releases.
 */
public class BoldBlueCompositeConverter_getForegroundColorCode_1_STest {

    /**
     * Retrieves the blue foreground ANSI escape sequence from {@link ANSIConstants}
     * using reflection.  If the field {@code BLUE} does not exist, it falls back to
     * {@code BLUE_FG}.  If neither is present, the test will fail with a clear
     * message.
     */
    private static String getBlueConstant() throws Exception {
        Class<?> cls = ANSIConstants.class;
        try {
            Field f = cls.getDeclaredField("BLUE");
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (NoSuchFieldException e) {
            // Some Logback versions use BLUE_FG instead of BLUE
            try {
                Field f = cls.getDeclaredField("BLUE_FG");
                f.setAccessible(true);
                return (String) f.get(null);
            } catch (NoSuchFieldException ex) {
                fail("Neither ANSIConstants.BLUE nor ANSIConstants.BLUE_FG could be found.");
                return null; // unreachable
            }
        }
    }

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Arrange: create an instance of the converter (generic type can be Object)
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Act: invoke the protected method via reflection
        Method method = BoldBlueCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String colorCode = (String) method.invoke(converter, (Object) null);

        // Expected value: BOLD + the blue constant obtained reflectively
        String expected = ANSIConstants.BOLD + getBlueConstant();

        // Assert: the returned code must be the concatenation of BOLD and BLUE constants
        assertEquals("Foreground color code should be BOLD + BLUE", expected, colorCode);

        // Additional sanity checks
        assertTrue("Result should contain the BOLD escape sequence",
                colorCode.contains(ANSIConstants.BOLD));
        assertTrue("Result should contain the BLUE escape sequence",
                colorCode.contains(getBlueConstant()));
    }
}
