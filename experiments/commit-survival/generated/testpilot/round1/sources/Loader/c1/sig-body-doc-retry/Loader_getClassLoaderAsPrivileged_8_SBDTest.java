package ch.qos.logback.core.util;

import org.junit.Test;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Loader_getClassLoaderAsPrivileged_8_SBDTest {

    @Test
    public void testGetClassLoaderAsPrivileged() throws Throwable {
        // Obtain a VarHandle that can modify the static final boolean field
        VarHandle HAS_GET_CLASS_LOADER_PERMISSION = MethodHandles.privateLookupIn(
                Loader.class, MethodHandles.lookup())
                .findStaticVarHandle(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", boolean.class);

        // Preserve the original value so we can restore it after the test
        boolean original = (boolean) HAS_GET_CLASS_LOADER_PERMISSION.get();

        try {
            // ---- Scenario 1: permission disabled, method should return null ----
            HAS_GET_CLASS_LOADER_PERMISSION.set(false);

            ClassLoader resultWhenDisabled = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNull("When HAS_GET_CLASS_LOADER_PERMISSION is false, the method must return null",
                    resultWhenDisabled);

            // ---- Scenario 2: permission enabled, method should return the class's loader ----
            HAS_GET_CLASS_LOADER_PERMISSION.set(true);

            ClassLoader expected = Loader.class.getClassLoader();
            ClassLoader resultWhenEnabled = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNotNull("When HAS_GET_CLASS_LOADER_PERMISSION is true, the method must not return null",
                    resultWhenEnabled);
            assertEquals("The returned ClassLoader must be the same as the class's own loader",
                    expected, resultWhenEnabled);
        } finally {
            // Restore original state
            HAS_GET_CLASS_LOADER_PERMISSION.set(original);
        }
    }
}
