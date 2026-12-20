package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 * The test verifies that a whitelisted class is resolved correctly and that a
 * non‑whitelisted class causes an {@link InvalidClassException}.
 */
public class HardenedObjectInputStream_resolveClass_1_SBTest {

    /**
     * A concrete subclass that allows us to control the whitelist behaviour
     * and expose the protected {@code resolveClass} method for testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {

        private final String whitelistedClassName;

        TestableHardenedObjectInputStream(ByteArrayInputStream in, String whitelistedClassName) throws IOException {
            super(in);
            this.whitelistedClassName = whitelistedClassName;
        }

        @Override
        protected boolean isWhitelisted(String className) {
            // Only the class name supplied at construction time is considered whitelisted.
            return className.equals(whitelistedClassName);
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
        TestableHardenedObjectInputStream ois = new TestableHardenedObjectInputStream(dummyStream,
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
