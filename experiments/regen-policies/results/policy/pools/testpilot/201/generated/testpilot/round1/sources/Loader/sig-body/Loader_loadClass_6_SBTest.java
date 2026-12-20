package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_loadClass_6_SBTest {

    @Test
    public void testLoadClass() throws Exception {
        // Arrange: a real Context implementation (uses its own class loader)
        Context context = new ContextBase();

        // Act & Assert: loading an existing class should succeed
        Class<?> stringClass = Loader.loadClass("java.lang.String", context);
        assertEquals(String.class, stringClass);

        // Act & Assert: loading a non‑existent class should throw ClassNotFoundException
        try {
            Loader.loadClass("non.existent.FooBarBaz", context);
            fail("Expected ClassNotFoundException to be thrown for an unknown class name");
        } catch (ClassNotFoundException expected) {
            // expected path – test passes
        }
    }
}
