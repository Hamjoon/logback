package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SBDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() throws Exception {
        // Preserve original value so we can restore it after the test
        Field flagField = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        flagField.setAccessible(true);
        boolean original = flagField.getBoolean(null);

        // Helper to change the final static boolean field
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        try {
            // ---- Scenario 1: permission disabled, method should return null ----
            modifiersField.setInt(flagField, flagField.getModifiers() & ~Modifier.FINAL);
            flagField.setBoolean(null, false);

            ClassLoader resultWhenDisabled = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNull("When HAS_GET_CLASS_LOADER_PERMISSION is false, the method must return null",
                    resultWhenDisabled);

            // ---- Scenario 2: permission enabled, method should return the class's loader ----
            flagField.setBoolean(null, true);
            // Re‑apply FINAL modifier to mimic original declaration (optional, not required for test)
            modifiersField.setInt(flagField, flagField.getModifiers() | Modifier.FINAL);

            ClassLoader expected = Loader.class.getClassLoader();
            ClassLoader resultWhenEnabled = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNotNull("When HAS_GET_CLASS_LOADER_PERMISSION is true, the method must not return null",
                    resultWhenEnabled);
            assertEquals("The returned ClassLoader must be the same as the class's own loader",
                    expected, resultWhenEnabled);
        } finally {
            // Restore original state
            modifiersField.setInt(flagField, flagField.getModifiers() & ~Modifier.FINAL);
            flagField.setBoolean(null, original);
            modifiersField.setInt(flagField, flagField.getModifiers() | Modifier.FINAL);
        }
    }
}
