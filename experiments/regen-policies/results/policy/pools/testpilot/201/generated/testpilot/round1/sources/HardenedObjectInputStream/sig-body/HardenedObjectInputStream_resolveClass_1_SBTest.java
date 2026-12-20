package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InvalidClassException;
import java.io.IOException;
import java.io.ObjectStreamClass;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 */
public class HardenedObjectInputStream_resolveClass_1_SBTest {

    /**
     * A concrete subclass that makes {@code isWhitelisted} deterministic for the test.
     */
    private static class TestHardenedObjectInputStream extends HardenedObjectInputStream {

        TestHardenedObjectInputStream() throws IOException {
            // The underlying stream is never actually read – we only need a non‑null InputStream.
            super(new ByteArrayInputStream(new byte[0]));
        }

        @Override
        protected boolean isWhitelisted(String className) {
            // Only java.lang.String is allowed; everything else is rejected.
            return "java.lang.String".equals(className);
        }

        /**
         * Exposes the protected {@code resolveClass} method for testing.
         */
        public Class<?> publicResolveClass(ObjectStreamClass desc)
                throws IOException, ClassNotFoundException {
            return super.resolveClass(desc);
        }
    }

    @Test
    public void testResolveClass() throws Exception {
        TestHardenedObjectInputStream stream = new TestHardenedObjectInputStream();

        // --- Whitelisted class (java.lang.String) should be resolved successfully ---
        ObjectStreamClass stringDesc = ObjectStreamClass.lookup(String.class);
        Class<?> resolvedString = stream.publicResolveClass(stringDesc);
        assertEquals("The resolved class should be java.lang.String", String.class, resolvedString);

        // --- Non‑whitelisted class (java.lang.Integer) should trigger InvalidClassException ---
        ObjectStreamClass integerDesc = ObjectStreamClass.lookup(Integer.class);
        try {
            stream.publicResolveClass(integerDesc);
            fail("Expected InvalidClassException for a non‑whitelisted class");
        } catch (InvalidClassException e) {
            // Verify the exception details match the implementation contract.
            assertEquals("Unauthorized deserialization attempt", e.getMessage());
            assertEquals(Integer.class.getName(), e.getClassName());
        }
    }
}
