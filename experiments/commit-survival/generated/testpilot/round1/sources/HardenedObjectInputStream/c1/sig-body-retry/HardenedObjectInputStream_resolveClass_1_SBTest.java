package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectStreamClass;
import java.util.Collections;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 */
public class HardenedObjectInputStream_resolveClass_1_SBTest {

    /**
     * A concrete subclass that:
     * <ul>
     *   <li>suppresses the mandatory stream header check (so we can construct it with an empty stream),</li>
     *   <li>exposes the protected {@code resolveClass} method via a public wrapper,</li>
     *   <li>provides a deterministic whitelist implementation for the test.</li>
     * </ul>
     */
    private static class TestHardenedObjectInputStream extends HardenedObjectInputStream {

        TestHardenedObjectInputStream() throws IOException {
            // Use the constructor that accepts a whitelist; an empty whitelist is fine because
            // we override {@code isWhitelisted} to provide our own logic.
            super(new ByteArrayInputStream(new byte[0]), Collections.emptyList());
        }

        // ObjectInputStream expects a stream header; we bypass it for the test.
        // The method is final in {@code HardenedObjectInputStream}, so we cannot annotate with @Override.
        protected void readStreamHeader() throws IOException {
            // No‑op – the test does not need a real header.
        }

        // Simple whitelist: only java.lang.String is allowed.
        @Override
        protected boolean isWhitelisted(String className) {
            return "java.lang.String".equals(className);
        }

        // Public wrapper to invoke the protected resolveClass implementation.
        public Class<?> publicResolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
            return super.resolveClass(desc);
        }
    }

    @Test
    public void testResolveClass() throws Exception {
        TestHardenedObjectInputStream stream = new TestHardenedObjectInputStream();

        // --- Positive case: whitelisted class (java.lang.String) ---
        ObjectStreamClass stringDesc = ObjectStreamClass.lookup(String.class);
        assertNotNull("ObjectStreamClass for String should not be null", stringDesc);
        Class<?> resolvedString = stream.publicResolveClass(stringDesc);
        assertEquals("Whitelisted class should resolve to java.lang.String", String.class, resolvedString);

        // --- Negative case: non‑whitelisted class (java.lang.Integer) ---
        ObjectStreamClass integerDesc = ObjectStreamClass.lookup(Integer.class);
        assertNotNull("ObjectStreamClass for Integer should not be null", integerDesc);
        try {
            stream.publicResolveClass(integerDesc);
            fail("Expected InvalidClassException for non‑whitelisted class");
        } catch (InvalidClassException e) {
            // Verify that the exception message contains the class name.
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains("java.lang.Integer"));
        }
    }
}
