package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link HardenedObjectInputStream}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction with both {@code String[]} and {@code List<String>} whitelists</li>
 *   <li>Default acceptance of classes in {@code java.lang} and {@code java.util}</li>
 *   <li>Rejection of non‑whitelisted classes</li>
 *   <li>Successful deserialization when a class is explicitly whitelisted</li>
 *   <li>Behaviour of the protected {@code addToWhitelist} method</li>
 *   <li>Verification that the internal {@code ObjectInputFilter} is configured</li>
 * </ul>
 * </p>
 */
public class HardenedObjectInputStreamTest {

    /**
     * Simple POJO used for whitelist testing. Must be {@code Serializable}
     * because it will be written to an {@code ObjectOutputStream}.
     */
    public static class SimplePojo implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String message;

        public SimplePojo(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Helper that serialises an arbitrary object to a byte array.
     */
    private static byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /**
     * Helper that creates a {@link HardenedObjectInputStream} from a byte array
     * and an optional whitelist (either {@code String[]} or {@code List<String>}).
     */
    private static HardenedObjectInputStream createStream(byte[] data, String[] whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    private static HardenedObjectInputStream createStream(byte[] data, List<String> whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    /** --------------------------------------------------------------------- **/
    /** 1.  Verify that classes from java.lang are always accepted.           **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void javaLangStringIsAllowedByDefault() throws Exception {
        String original = "Logback test string";
        byte[] payload = serialize(original);

        // whitelist is null → only java.* packages are permitted
        try (HardenedObjectInputStream his = createStream(payload, (String[]) null)) {
            Object read = his.readObject();
            assertTrue(read instanceof String);
            assertEquals(original, read);
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 2.  Verify that classes from java.util are always accepted.           **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void javaUtilArrayListIsAllowedByDefault() throws Exception {
        List<Integer> original = new ArrayList<>();
        original.add(1);
        original.add(2);
        original.add(3);
        byte[] payload = serialize(original);

        try (HardenedObjectInputStream his = createStream(payload, new String[0])) {
            Object read = his.readObject();
            assertTrue(read instanceof List);
            assertEquals(original, read);
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 3.  Verify that a non‑whitelisted class is rejected.                  **/
    /** --------------------------------------------------------------------- **/
    @Test(expected = InvalidClassException.class)
    public void nonWhitelistedCustomClassIsRejected() throws Exception {
        SimplePojo original = new SimplePojo("secret");
        byte[] payload = serialize(original);

        try (HardenedObjectInputStream his = createStream(payload, new String[0])) {
            his.readObject(); // should throw InvalidClassException
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 4.  Verify that a class explicitly added to the whitelist is accepted.**/
    /** --------------------------------------------------------------------- **/
    @Test
    public void whitelistedCustomClassIsAccepted() throws Exception {
        SimplePojo original = new SimplePojo("whitelisted");
        byte[] payload = serialize(original);

        String fqcn = SimplePojo.class.getName(); // e.g. ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimplePojo
        String[] whitelist = new String[] { fqcn };

        try (HardenedObjectInputStream his = createStream(payload, whitelist)) {
            Object read = his.readObject();
            assertTrue(read instanceof SimplePojo);
            assertEquals("whitelisted", ((SimplePojo) read).getMessage());
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 5.  Verify constructor that receives a List<String> whitelist works.  **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void constructorWithListWhitelistWorks() throws Exception {
        SimplePojo original = new SimplePojo("list-whitelist");
        byte[] payload = serialize(original);

        List<String> whitelist = new ArrayList<>();
        whitelist.add(SimplePojo.class.getName());

        try (HardenedObjectInputStream his = createStream(payload, whitelist)) {
            Object read = his.readObject();
            assertTrue(read instanceof SimplePojo);
            assertEquals("list-whitelist", ((SimplePojo) read).getMessage());
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 6.  Verify that the protected addToWhitelist method extends the list. **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void addToWhitelistExtendsAuthorizedSet() throws Exception {
        SimplePojo original = new SimplePojo("dynamic-whitelist");
        byte[] payload = serialize(original);

        // Create a subclass that exposes the protected method
        class ExposedHardenedObjectInputStream extends HardenedObjectInputStream {
            ExposedHardenedObjectInputStream(InputStream in) throws IOException {
                super(in, (String[]) null); // start with empty whitelist
            }

            void exposeAddToWhitelist(List<String> classes) {
                super.addToWhitelist(classes);
            }
        }

        try (ExposedHardenedObjectInputStream his =
                     new ExposedHardenedObjectInputStream(new ByteArrayInputStream(payload))) {

            // initially, deserialization would fail
            try {
                his.readObject();
                fail("Expected InvalidClassException before adding to whitelist");
            } catch (InvalidClassException expected) {
                // expected
            }

            // add the custom class to the whitelist dynamically
            List<String> toAdd = new ArrayList<>();
            toAdd.add(SimplePojo.class.getName());
            his.exposeAddToWhitelist(toAdd);

            // now deserialization should succeed
            Object read = his.readObject();
            assertTrue(read instanceof SimplePojo);
            assertEquals("dynamic-whitelist", ((SimplePojo) read).getMessage());
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 7.  Verify that the internal ObjectInputFilter is configured with the
     *      expected limits (maxarray and maxdepth).                         **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void objectFilterIsConfigured() throws Exception {
        // A trivial payload (String) just to obtain the stream instance
        byte[] payload = serialize("filter-test");

        try (HardenedObjectInputStream his = createStream(payload, new String[0])) {
            // The filter is a protected field of ObjectInputStream, accessible via the public getter (Java 9+)
            ObjectInputFilter filter = his.getObjectInputFilter();
            assertNotNull("ObjectInputFilter should be non‑null", filter);

            // The filter string we supplied is "maxarray=10000;maxdepth=16;"
            // Unfortunately ObjectInputFilter does not expose the raw pattern,
            // but we can verify that it rejects an overly large array.
            // Create an array larger than ARRAY_LIMIT (10000) and attempt deserialization.
            int tooLarge = 10001;
            int[] largeArray = new int[tooLarge];
            byte[] largePayload = serialize(largeArray);

            try (HardenedObjectInputStream hisLarge = createStream(largePayload, new String[0])) {
                hisLarge.readObject();
                fail("Expected an exception due to array size exceeding the filter limit");
            } catch (Exception e) {
                // The exact exception type depends on JDK version (e.g., InvalidObjectException,
                // StreamCorruptedException, or IllegalArgumentException). We only assert that
                // it is *some* exception caused by the filter.
                String msg = e.getMessage();
                assertTrue("Exception message should mention array size limit",
                        msg != null && (msg.contains("maxarray") || msg.contains("array") || msg.contains("size")));
            }
        }
    }
}
