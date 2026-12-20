package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;

public class Loader_loadClass_10_SBTest {

    @Test
    public void testLoadClass() throws Exception {
        // Preserve original state
        Field ignoreTCLField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTCLField.setAccessible(true);
        boolean originalIgnoreTCL = ignoreTCLField.getBoolean(null);
        ClassLoader originalCL = Thread.currentThread().getContextClassLoader();

        try {
            // -------------------------------------------------
            // 1) When ignoreTCL == true the method should delegate to Class.forName()
            // -------------------------------------------------
            ignoreTCLField.setBoolean(null, true);
            Class<?> stringClass = Loader.loadClass("java.lang.String");
            assertEquals(String.class, stringClass);

            // -------------------------------------------------
            // 2) When ignoreTCL == false and the TCCL cannot load the class,
            //    Loader should fall back to Class.forName()
            // -------------------------------------------------
            ignoreTCLField.setBoolean(null, false);
            // Install a TCCL that always fails
            ClassLoader failingCL = new ClassLoader() {
                @Override
                public Class<?> loadClass(String name) throws ClassNotFoundException {
                    throw new ClassNotFoundException("forced failure for testing");
                }
            };
            Thread.currentThread().setContextClassLoader(failingCL);

            Class<?> arrayListClass = Loader.loadClass("java.util.ArrayList");
            assertEquals(ArrayList.class, arrayListClass);
        } finally {
            // Restore original state to avoid side‑effects for other tests
            ignoreTCLField.setBoolean(null, originalIgnoreTCL);
            Thread.currentThread().setContextClassLoader(originalCL);
        }
    }
}
