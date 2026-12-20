package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link Loader#getClassLoaderAsPrivileged(Class)}.
 * The test verifies the normal behaviour (returns the class loader of the supplied class)
 * and also the fallback when the internal permission flag is disabled (returns {@code null}).
 */
public class Loader_getClassLoaderAsPrivileged_8_SBTest {

    @Test
    public void testGetClassLoaderAsPrivileged() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare access to the internal permission flag.
        // --------------------------------------------------------------------
        Field flagField = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        flagField.setAccessible(true);

        // Remove the final modifier so we can change the value.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(flagField, flagField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original value to restore it later.
        boolean originalValue = (boolean) flagField.get(null);

        try {
            // ----------------------------------------------------------------
            // 2. Normal case – permission flag is true (the default state may be false,
            //    so we force it to true for the purpose of this test).
            // ----------------------------------------------------------------
            flagField.set(null, true);

            ClassLoader expected = Loader.class.getClassLoader();
            ClassLoader actual = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertSame(
                    "The returned ClassLoader should be the same as the class's own loader",
                    expected,
                    actual
            );

            // ----------------------------------------------------------------
            // 3. Simulate a security environment where the permission flag is false.
            //    The method should then return null.
            // ----------------------------------------------------------------
            flagField.set(null, false);

            ClassLoader resultWhenNoPermission = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNull(
                    "When HAS_GET_CLASS_LOADER_PERMISSION is false the method must return null",
                    resultWhenNoPermission
            );
        } finally {
            // --------------------------------------------------------------------
            // 4. Restore the original flag value to avoid side‑effects for other tests.
            // --------------------------------------------------------------------
            flagField.set(null, originalValue);
        }
    }
}
