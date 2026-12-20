package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Loader_getClassLoaderAsPrivileged_8_SBTest {

    @Test
    public void testGetClassLoaderAsPrivileged() throws Exception {
        // Obtain the private static boolean field that controls permission checking
        Field permissionField = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        permissionField.setAccessible(true);
        boolean originalValue = permissionField.getBoolean(null);

        try {
            // -------------------------------------------------
            // Scenario 1: permission granted – should return the class loader of the supplied class
            // -------------------------------------------------
            permissionField.setBoolean(null, true);
            ClassLoader expected = Loader_getClassLoaderAsPrivileged_8_SBTest.class.getClassLoader();
            ClassLoader actual = Loader.getClassLoaderAsPrivileged(Loader_getClassLoaderAsPrivileged_8_SBTest.class);
            assertNotNull("When permission is granted the loader must not be null", actual);
            assertSame("Returned ClassLoader should be the class's own loader", expected, actual);

            // -------------------------------------------------
            // Scenario 2: permission denied – should return null irrespective of the class
            // -------------------------------------------------
            permissionField.setBoolean(null, false);
            ClassLoader nullResult = Loader.getClassLoaderAsPrivileged(Loader_getClassLoaderAsPrivileged_8_SBTest.class);
            assertNull("When permission is denied the method must return null", nullResult);
        } finally {
            // Restore original state to avoid side‑effects on other tests
            permissionField.setBoolean(null, originalValue);
        }
    }
}
