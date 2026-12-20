package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class EnvUtil_isJDK18OrHigher_7_STest {

    @Test
    public void testIsJDK18OrHigher() throws Exception {
        // Obtain the static field that backs the method
        Field flagField = EnvUtil.class.getDeclaredField("JDK_1_8_OR_HIGHER");
        flagField.setAccessible(true);

        // Remove the final modifier so we can change the value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(flagField, flagField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original value to restore it after the test
        boolean originalValue = flagField.getBoolean(null);
        try {
            // Force the flag to true and verify the method reports true
            flagField.setBoolean(null, true);
            assertTrue("EnvUtil.isJDK18OrHigher() should return true when flag is true",
                    EnvUtil.isJDK18OrHigher());

            // Force the flag to false and verify the method reports false
            flagField.setBoolean(null, false);
            assertFalse("EnvUtil.isJDK18OrHigher() should return false when flag is false",
                    EnvUtil.isJDK18OrHigher());
        } finally {
            // Restore the original flag value to avoid side‑effects for other tests
            flagField.setBoolean(null, originalValue);
        }
    }
}
