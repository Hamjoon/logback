package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectStreamClass;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code resolveClass(ObjectStreamClass)} method of
 * {@link HardenedObjectInputStream}. The method is invoked via reflection.
 */
public class HardenedObjectInputStream_resolveClass_1_STest {

    /**
     * Verifies that {@code resolveClass} correctly resolves a whitelisted class
     * (e.g. {@code java.lang.String}) and rejects a non‑whitelisted class
     * (a private test class {@code Dummy}).
     */
    @Test
    public void testResolveClass() throws IOException, NoSuchMethodException, IllegalAccessException {
        // Create a minimal HardenedObjectInputStream with an empty whitelist.
        HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]),
                new String[0]   // empty whitelist – no classes are allowed except the built‑in ones
        );

        // Obtain the protected method via reflection
        Method resolveClassMethod = HardenedObjectInputStream.class
                .getDeclaredMethod("resolveClass", ObjectStreamClass.class);
        resolveClassMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. Allowed class – java.lang.String should be resolved without error.
        // --------------------------------------------------------------------
        ObjectStreamClass stringOsc = ObjectStreamClass.lookup(String.class);
        try {
            Class<?> resolved = (Class<?>) resolveClassMethod.invoke(his, stringOsc);
            assertEquals("The resolved class should be java.lang.String", String.class, resolved);
        } catch (InvocationTargetException e) {
            fail("resolveClass threw an unexpected exception for an allowed class: " + e.getCause());
        }

        // --------------------------------------------------------------------
        // 2. Disallowed class – a private inner class should cause ClassNotFoundException.
        // --------------------------------------------------------------------
        ObjectStreamClass dummyOsc = ObjectStreamClass.lookup(Dummy.class);
        try {
            resolveClassMethod.invoke(his, dummyOsc);
            fail("Expected a ClassNotFoundException for a non‑whitelisted class");
        } catch (InvocationTargetException e) {
            // The underlying method throws ClassNotFoundException, which is wrapped.
            assertTrue("Expected cause to be ClassNotFoundException",
                    e.getCause() instanceof ClassNotFoundException);
        }
    }

    /** A simple class that is not part of Logback's whitelist. */
    private static class Dummy {
        // no content needed
    }
}
