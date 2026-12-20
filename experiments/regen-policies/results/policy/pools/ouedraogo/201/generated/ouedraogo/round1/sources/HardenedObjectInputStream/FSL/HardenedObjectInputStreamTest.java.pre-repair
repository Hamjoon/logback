package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /**
     * Simple serializable class used for whitelist tests.
     */
    public static class Dummy implements Serializable {
        private static final long serialVersionUID = 1L;
        int value = 42;
    }

    /**
     * Subclass that exposes the protected methods of {@link HardenedObjectInputStream}
     * so that they can be invoked from the test code.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {

        TestableHardenedObjectInputStream(InputStream in, String[] whitelist) throws IOException {
            super(in, whitelist);
        }

        TestableHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        /** expose resolveClass */
        Class<?> resolveClassPublic(ObjectStreamClass osc) throws IOException, ClassNotFoundException {
            return super.resolveClass(osc);
        }

        /** expose addToWhitelist */
        void addWhitelist(List<String> more) {
            super.addToWhitelist(more);
        }
    }

    /**
     * Helper that creates a valid {@link ObjectInputStream} header so that the
     * {@link HardenedObjectInputStream} constructor does not fail with
     * {@link StreamCorruptedException}.
     */
    private static byte[] createValidStreamHeader() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            // write a trivial object – the actual payload is irrelevant for the tests
            oos.writeObject("header");
        }
        return baos.toByteArray();
    }

    @Test
    public void testJavaLangClassesAreAlwaysWhitelisted() throws Exception {
        byte[] data = createValidStreamHeader();
        try (TestableHardenedObjectInputStream h = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {

            // java.lang.String is in the implicit whitelist
            ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
            Class<?> resolved = h.resolveClassPublic(osc);
            assertEquals(String.class, resolved);
        }
    }

    @Test
    public void testCustomClassWhitelistedViaArrayConstructor() throws Exception {
        byte[] data = createValidStreamHeader();
        String[] whitelist = new String[] { Dummy.class.getName() };
        try (TestableHardenedObjectInputStream h = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), whitelist)) {

            ObjectStreamClass osc = ObjectStreamClass.lookup(Dummy.class);
            Class<?> resolved = h.resolveClassPublic(osc);
            assertEquals(Dummy.class, resolved);
        }
    }

    @Test
    public void testCustomClassWhitelistedViaListConstructor() throws Exception {
        byte[] data = createValidStreamHeader();
        List<String> whitelist = Collections.singletonList(Dummy.class.getName());
        try (TestableHardenedObjectInputStream h = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), whitelist)) {

            ObjectStreamClass osc = ObjectStreamClass.lookup(Dummy.class);
            Class<?> resolved = h.resolveClassPublic(osc);
            assertEquals(Dummy.class, resolved);
        }
    }

    @Test
    public void testNonWhitelistedClassThrowsInvalidClassException() throws Exception {
        byte[] data = createValidStreamHeader();
        try (TestableHardenedObjectInputStream h = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {

            ObjectStreamClass osc = ObjectStreamClass.lookup(Dummy.class);
            try {
                h.resolveClassPublic(osc);
                fail("Expected InvalidClassException for non‑whitelisted class");
            } catch (InvalidClassException e) {
                // the exception should contain the class name that triggered the failure
                assertEquals(Dummy.class.getName(), e.classname);
                assertEquals("Unauthorized deserialization attempt", e.getMessage());
            }
        }
    }

    @Test
    public void testAddToWhitelistAddsClassesAtRuntime() throws Exception {
        byte[] data = createValidStreamHeader();
        try (TestableHardenedObjectInputStream h = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {

            // Initially the Dummy class is not allowed
            ObjectStreamClass osc = ObjectStreamClass.lookup(Dummy.class);
            try {
                h.resolveClassPublic(osc);
                fail("Should have thrown InvalidClassException before adding to whitelist");
            } catch (InvalidClassException ignored) {
            }

            // Add Dummy to the whitelist dynamically
            h.addWhitelist(Collections.singletonList(Dummy.class.getName()));

            // Now resolution must succeed
            Class<?> resolved = h.resolveClassPublic(osc);
            assertEquals(Dummy.class, resolved);
        }
    }

    @Test
    public void testObjectFilterIsInitializedWithDepthAndArrayLimits() throws Exception {
        byte[] data = createValidStreamHeader();
        try (TestableHardenedObjectInputStream h = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {

            ObjectInputFilter filter = h.getObjectInputFilter();
            assertNotNull("Object filter must be set by initObjectFilter()", filter);

            // The filter's toString() implementation contains the pattern description.
            // Verify that the pattern includes the configured limits.
            String pattern = filter.toString();
            assertThat("Filter pattern should contain maxdepth=16", pattern, org.hamcrest.Matchers.containsString("maxdepth=16"));
            assertThat("Filter pattern should contain maxarray=10000", pattern, org.hamcrest.Matchers.containsString("maxarray=10000"));
        }
    }

    @Test
    public void testNullWhitelistIsHandledGracefully() throws Exception {
        byte[] data = createValidStreamHeader();
        // Pass null for both overloads – the internal list must be empty but java packages still work.
        try (TestableHardenedObjectInputStream h1 = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null);
             TestableHardenedObjectInputStream h2 = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), (List<String>) null)) {

            // java.util.ArrayList should be allowed even though whitelist is null
            ObjectStreamClass osc = ObjectStreamClass.lookup(ArrayList.class);
            Class<?> resolved = h1.resolveClassPublic(osc);
            assertEquals(ArrayList.class, resolved);

            resolved = h2.resolveClassPublic(osc);
            assertEquals(ArrayList.class, resolved);
        }
    }
}
