package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Test that verifies the behaviour of {@link EnvUtil#isJDK8OrHigher()} by
 * temporarily overriding the private static final flag that backs the method.
 *
 * The original Logback implementation does not expose the flag, so we use
 * reflection to change its value and assert that the public method reflects
 * the change. The flag is restored after the test to avoid side‑effects.
 */
public class EnvUtil_isJDK18OrHigher_7_STest {

    @Test
    public void testIsJDK8OrHigherFlagManipulation() throws Exception {
        // The private static final field that stores the JDK‑8‑or‑higher flag.
        Field flagField = EnvUtil.class.getDeclaredField("JDK_1_8_OR_HIGHER");
        flagField.setAccessible(true);

        // Remove the final modifier so the value can be changed.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(flagField, flagField.getModifiers() & ~Modifier.FINAL);

        // Remember the original value to restore it later.
        boolean originalValue = flagField.getBoolean(null);
        try {
            // Set the flag to true and verify the public method returns true.
            flagField.setBoolean(null, true);
            assertTrue(
                "EnvUtil.isJDK8OrHigher() should return true when the internal flag is true",
                EnvUtil.isJDK8OrHigher()
            );

            // Set the flag to false and verify the public method returns false.
            flagField.setBoolean(null, false);
            assertFalse(
                "EnvUtil.isJDK8OrHigher() should return false when the internal flag is false",
                EnvUtil.isJDK8OrHigher()
            );
        } finally {
            // Restore the original flag value to keep other tests unaffected.
            flagField.setBoolean(null, originalValue);
        }
    }
}
