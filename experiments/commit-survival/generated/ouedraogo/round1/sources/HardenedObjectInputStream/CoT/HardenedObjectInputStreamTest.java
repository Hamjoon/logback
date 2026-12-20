package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /* --------------------------------------------------------------------- *
     *  1.  Public API extraction
     * --------------------------------------------------------------------- *
     *
     *  public HardenedObjectInputStream(InputStream in, String[] whitelist)
     *          throws IOException
     *
     *  public HardenedObjectInputStream(InputStream in, List<String> whitelist)
     *          throws IOException
     *
     *  protected Class<?> resolveClass(ObjectStreamClass anObjectStreamClass)
     *          throws IOException, ClassNotFoundException
     *
     *  protected void addToWhitelist(List<String> additionalAuthorizedClasses)
     *
     * --------------------------------------------------------------------- */

    /**
     * Helper method that serialises an object to a byte array.
     */
    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /**
     * Helper method that creates a HardenedObjectInputStream wrapping the
     * supplied byte array and using the supplied whitelist.
     */
    private HardenedObjectInputStream createStream(byte[] data, String[] whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    private HardenedObjectInputStream createStream(byte[] data, List<String> whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    /**
     * 2. Basic constructor tests
     */
    @Test
    public void testStringArrayConstructor_WithNullWhitelist() throws Exception {
        byte[] payload = serialize("test");
        HardenedObjectInputStream his = createStream(payload, null);

        // internal whitelist should be empty – we verify via reflection
        List<String> internal = (List<String>) getPrivateField(his, "whitelistedClassNames");
        assertTrue(internal.isEmpty());

        // deserialise a java.lang.String – should succeed because java.lang is always allowed
        Object obj = his.readObject();
        assertEquals("test", obj);
    }

    @Test
    public void testStringArrayConstructor_PopulatesWhitelist() throws Exception {
        String[] whitelist = new String[] { "ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean" };
        byte[] payload = serialize(new SimpleBean(42));
        HardenedObjectInputStream his = createStream(payload, whitelist);

        List<String> internal = (List<String>) getPrivateField(his, "whitelistedClassNames");
        assertThat(internal, hasItem("ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean"));

        // deserialise the whitelisted bean – should succeed
        Object obj = his.readObject();
        assertTrue(obj instanceof SimpleBean);
        assertEquals(42, ((SimpleBean) obj).value);
    }

    @Test
    public void testListConstructor_PopulatesWhitelist() throws Exception {
        List<String> whitelist = Collections.singletonList(
                "ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean");
        byte[] payload = serialize(new SimpleBean(99));
        HardenedObjectInputStream his = createStream(payload, whitelist);

        List<String> internal = (List<String>) getPrivateField(his, "whitelistedClassNames");
        assertThat(internal, hasItem("ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean"));

        Object obj = his.readObject();
        assertTrue(obj instanceof SimpleBean);
        assertEquals(99, ((SimpleBean) obj).value);
    }

    /**
     * 3. resolveClass positive path – built‑in java.lang class
     */
    @Test
    public void testResolveClass_AllowsJavaLangClasses() throws Exception {
        byte[] payload = serialize("hello world");
        HardenedObjectInputStream his = createStream(payload, new String[0]);
        Object obj = his.readObject();
        assertEquals("hello world", obj);
    }

    /**
     * 4. resolveClass positive path – whitelisted custom class
     */
    @Test
    public void testResolveClass_AllowsWhitelistedCustomClass() throws Exception {
        String[] whitelist = new String[] {
                "ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean"
        };
        SimpleBean bean = new SimpleBean(123);
        byte[] payload = serialize(bean);
        HardenedObjectInputStream his = createStream(payload, whitelist);
        Object deserialized = his.readObject();
        assertTrue(deserialized instanceof SimpleBean);
        assertEquals(123, ((SimpleBean) deserialized).value);
    }

    /**
     * 5. resolveClass negative path – non‑whitelisted custom class
     */
    @Test(expected = InvalidClassException.class)
    public void testResolveClass_RejectsNonWhitelistedCustomClass() throws Exception {
        byte[] payload = serialize(new SimpleBean(1));
        // whitelist does NOT contain SimpleBean
        HardenedObjectInputStream his = createStream(payload, new String[0]);
        his.readObject(); // should throw InvalidClassException
    }

    /**
     * 6. addToWhitelist – after construction, additional classes become allowed
     */
    @Test
    public void testAddToWhitelist_AllowsLaterAddedClass() throws Exception {
        // start with an empty whitelist; SimpleBean is not allowed yet
        byte[] payload = serialize(new SimpleBean(777));
        HardenedObjectInputStream his = createStream(payload, new String[0]);

        // expose the protected addToWhitelist via a subclass
        TestableHardenedObjectInputStream testable = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(payload), new ArrayList<String>());
        testable.addToWhitelist(Collections.singletonList(
                "ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean"));

        Object obj = testable.readObject(); // now should succeed
        assertTrue(obj instanceof SimpleBean);
        assertEquals(777, ((SimpleBean) obj).value);
    }

    /**
     * 7. Edge case – duplicate entries in whitelist should not cause failures
     */
    @Test
    public void testConstructor_DuplicateWhitelistEntries() throws Exception {
        String[] whitelist = new String[] {
                "ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean",
                "ch.qos.logback.core.net.HardenedObjectInputStreamTest$SimpleBean"
        };
        byte[] payload = serialize(new SimpleBean(55));
        HardenedObjectInputStream his = createStream(payload, whitelist);
        // No exception on duplicate entries; deserialization must succeed
        Object obj = his.readObject();
        assertTrue(obj instanceof SimpleBean);
        assertEquals(55, ((SimpleBean) obj).value);
    }

    /**
     * 8. Edge case – whitelist containing a java.util class (already allowed)
     *    ensures that the presence does not interfere with resolution.
     */
    @Test
    public void testWhitelistContainingJavaUtilClass() throws Exception {
        String[] whitelist = new String[] {
                "java.util.Date" // java.util is always allowed, but we list it explicitly
        };
        Date now = new Date();
        byte[] payload = serialize(now);
        HardenedObjectInputStream his = createStream(payload, whitelist);
        Object obj = his.readObject();
        assertTrue(obj instanceof Date);
        assertEquals(now, obj);
    }

    /**
     * 9. Verify that the ObjectInputFilter is configured with the expected limits.
     *    We trigger an array that exceeds ARRAY_LIMIT to get a FilterInputException.
     */
    @Test(expected = java.io.InvalidObjectException.class)
    public void testObjectFilter_ExceedsArrayLimit() throws Exception {
        // Create an object that contains a large array (> ARRAY_LIMIT)
        int[] huge = new int[HardenedObjectInputStream.ARRAY_LIMIT + 1];
        byte[] payload = serialize(huge);
        HardenedObjectInputStream his = createStream(payload, new String[0]);
        his.readObject(); // should fail due to filter
    }

    // --------------------------------------------------------------------- //
    // Utility methods and test fixtures
    // --------------------------------------------------------------------- //

    /**
     * Reflectively obtains a private field value.
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Simple serializable bean used in the tests.
     */
    private static class SimpleBean implements Serializable {
        private static final long serialVersionUID = 1L;
        int value;
        SimpleBean(int v) { this.value = v; }
    }

    /**
     * Subclass that makes the protected addToWhitelist method public for testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {
        public TestableHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        @Override
        public void addToWhitelist(List<String> additionalAuthorizedClasses) {
            super.addToWhitelist(additionalAuthorizedClasses);
        }
    }
}
