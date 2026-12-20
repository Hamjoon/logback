package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectStreamClass;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 * The test verifies that a whitelisted class is resolved correctly and that a
 * non‑whitelisted class causes an {@link InvalidClassException}.
 */
public class HardenedObjectInputStream_resolveClass_1_SBTest {

    /**
     * A concrete subclass that supplies a whitelist to the superclass constructor
     * and exposes the protected {@code resolveClass} method for testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {

        /**
         * Creates an instance that whitelists exactly the class whose name is supplied.
         *
         * @param in                     the underlying input stream (can be empty)
         * @param whitelistedClassName  the fully‑qualified name of the class to whitelist
         * @throws IOException if the superclass constructor throws
         */
        TestableHardenedObjectInputStream(ByteArrayInputStream in, String whitelistedClassName) throws IOException {
            // HardenedObjectInputStream has a constructor that accepts an InputStream
            // together with a String[] whitelist.
            super(in, new String[] { whitelistedClassName });
        }

        /**
         * Public wrapper that delegates to the protected {@code resolveClass}
         * implementation in the superclass.
         */
        public Class<?> resolveClassPublic(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
            return super.resolveClass(desc);
        }
    }

    @Test
    public void testResolveClass() throws Exception {
        // Prepare a dummy input stream – the content is irrelevant because we never
        // actually read from it; we only need a non‑null stream for the constructor.
        ByteArrayInputStream dummyStream = new ByteArrayInputStream(new byte[0]);

        // Whitelisted class: java.lang.String
        TestableHardenedObjectInputStream ois = new TestableHardenedObjectInputStream(
                dummyStream,
                "java.lang.String");

        // 1. Successful resolution of a whitelisted class.
        ObjectStreamClass stringDesc = ObjectStreamClass.lookup(String.class);
        Class<?> resolved = ois.resolveClassPublic(stringDesc);
        assertEquals("The resolved class should be java.lang.String", String.class, resolved);

        // 2. Attempt to resolve a non‑whitelisted class should throw InvalidClassException.
        ObjectStreamClass dateDesc = ObjectStreamClass.lookup(java.util.Date.class);
        try {
            ois.resolveClassPublic(dateDesc);
            fail("Expected InvalidClassException for non‑whitelisted class java.util.Date");
        } catch (InvalidClassException e) {
            // Verify that the exception message contains the class name.
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains("java.util.Date"));
        }
    }
}
