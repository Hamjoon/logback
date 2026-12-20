package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectStreamClass;
import java.util.Arrays;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 * The method is protected, therefore we use a small concrete subclass that
 * exposes it via a public wrapper. The {@code readStreamHeader} method is
 * overridden to avoid the {@code ObjectInputStream} header validation, which
 * would otherwise require a real serialization stream.
 */
public class HardenedObjectInputStream_resolveClass_1_STest {

    /**
     * A concrete subclass that makes {@code resolveClass} accessible for testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {
        TestableHardenedObjectInputStream(InputStream in) throws IOException {
            // Supply a whitelist that contains the classes we want to allow.
            super(in, Arrays.asList(
                    "java.lang.String",
                    "java.lang.Integer"
            ));
        }

        // Skip the stream header validation – we are not deserialising a real stream.
        @Override
        protected void readStreamHeader() throws IOException {
            // no‑op
        }

        // Expose the protected method.
        public Class<?> callResolveClass(ObjectStreamClass osc) throws IOException, ClassNotFoundException {
            return super.resolveClass(osc);
        }
    }

    @Test
    public void testResolveClass() throws Exception {
        // Create a testable instance with an empty stream (header is ignored).
        TestableHardenedObjectInputStream his =
                new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]));

        // --------------------------------------------------------------------
        // 1. Allowed class – java.lang.String should be resolved successfully.
        // --------------------------------------------------------------------
        ObjectStreamClass stringOsc = ObjectStreamClass.lookup(String.class);
        Class<?> resolvedString = his.callResolveClass(stringOsc);
        assertSame("String class should be resolved unchanged", String.class, resolvedString);

        // --------------------------------------------------------------------
        // 2. Disallowed class – java.lang.Runtime should be rejected.
        // --------------------------------------------------------------------
        ObjectStreamClass runtimeOsc = ObjectStreamClass.lookup(Runtime.class);
        try {
            his.callResolveClass(runtimeOsc);
            fail("Expected ClassNotFoundException for disallowed class java.lang.Runtime");
        } catch (ClassNotFoundException e) {
            // Expected path – the exception message contains the class name.
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains("java.lang.Runtime"));
        }

        // --------------------------------------------------------------------
        // 3. Verify that a primitive wrapper (e.g., Integer) is also allowed.
        // --------------------------------------------------------------------
        ObjectStreamClass integerOsc = ObjectStreamClass.lookup(Integer.class);
        Class<?> resolvedInteger = his.callResolveClass(integerOsc);
        assertSame("Integer class should be resolved", Integer.class, resolvedInteger);
    }
}
