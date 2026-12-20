package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InvalidClassException;
import java.io.ObjectStreamClass;
import java.lang.reflect.Method;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 * The method is protected, therefore we invoke it via reflection.
 */
public class HardenedObjectInputStream_resolveClass_1_STest {

    @Test
    public void testResolveClass() throws Exception {
        // Create a HardenedObjectInputStream – the underlying stream is never read in this test.
        // Allow only java.lang.String; any other class (including java.lang.Runtime) should be rejected.
        HardenedObjectInputStream h = new HardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]),
                new String[] { "java.lang.String" });

        // -----------------------------------------------------------------
        // 1. Allowed class – should be resolved without exception.
        // -----------------------------------------------------------------
        ObjectStreamClass stringDesc = ObjectStreamClass.lookup(String.class);
        Class<?> resolvedString = (Class<?>) invokeProtected(
                h,
                "resolveClass",
                new Class[]{ObjectStreamClass.class},
                new Object[]{stringDesc});
        assertEquals("Allowed class (java.lang.String) must be resolved", String.class, resolvedString);

        // -----------------------------------------------------------------
        // 2. Disallowed class – should throw InvalidClassException.
        // -----------------------------------------------------------------
        ObjectStreamClass runtimeDesc = ObjectStreamClass.lookup(Runtime.class);
        try {
            invokeProtected(
                    h,
                    "resolveClass",
                    new Class[]{ObjectStreamClass.class},
                    new Object[]{runtimeDesc});
            fail("Expected InvalidClassException for disallowed class java.lang.Runtime");
        } catch (InvalidClassException e) {
            // The message is implementation‑specific; we only assert that it mentions the class name.
            assertThat(e.getMessage(), Matchers.containsString("java.lang.Runtime"));
        }
    }

    /**
     * Helper that uses reflection to invoke a protected (or private) method.
     */
    private static Object invokeProtected(Object target,
                                          String methodName,
                                          Class<?>[] paramTypes,
                                          Object[] args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }
}
