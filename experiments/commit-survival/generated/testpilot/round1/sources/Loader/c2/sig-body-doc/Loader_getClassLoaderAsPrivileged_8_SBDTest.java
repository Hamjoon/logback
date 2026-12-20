package ch.qos.logback.core.util;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SBDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() throws Exception {
        // Preserve the original value of the internal permission flag
        Field permissionField = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        permissionField.setAccessible(true);
        boolean originalValue = permissionField.getBoolean(null);

        try {
            // --------------------------------------------------------------
            // 1️⃣ Permission granted – the method should return the class's
            //    ClassLoader (the same instance that Loader.class.getClassLoader()
            //    would return).
            // --------------------------------------------------------------
            permissionField.setBoolean(null, true);
            ClassLoader expected = Loader.class.getClassLoader();
            ClassLoader actual = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertSame(
                "When permission is granted, the returned ClassLoader must be the class's loader",
                expected,
                actual
            );

            // --------------------------------------------------------------
            // 2️⃣ Permission denied – the method must return null.
            // --------------------------------------------------------------
            permissionField.setBoolean(null, false);
            assertNull(
                "When permission is denied, the method must return null",
                Loader.getClassLoaderAsPrivileged(Loader.class)
            );
        } finally {
            // Restore the original flag value to avoid side‑effects on other tests
            permissionField.setBoolean(null, originalValue);
        }
    }
}
