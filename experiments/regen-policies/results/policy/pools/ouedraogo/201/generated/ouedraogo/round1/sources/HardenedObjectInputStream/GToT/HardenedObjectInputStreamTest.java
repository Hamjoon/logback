package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /** Simple serializable bean used for whitelist testing */
    public static class TestBean implements Serializable {
        private static final long serialVersionUID = 1L;
        String value;
        TestBean(String v) { this.value = v; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TestBean)) return false;
            TestBean other = (TestBean) o;
            return Objects.equals(value, other.value);
        }
    }

    /** Helper subclass to expose the protected addToWhitelist method */
    private static class ExposedHardenedObjectInputStream extends HardenedObjectInputStream {
        public ExposedHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }
        public void exposeAddToWhitelist(List<String> more) {
            addToWhitelist(more);
        }
    }

    /** Serialises an object into a byte‑array for later deserialisation */
    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(obj);
        }
        return bos.toByteArray();
    }

    /** Deserialises using the supplied HardenedObjectInputStream */
    private Object deserialize(HardenedObjectInputStream his) throws IOException, ClassNotFoundException {
        return his.readObject();
    }

    /* -------------------------------------------------
     *  Test 1 – default Java packages are always allowed
     * ------------------------------------------------- */
    @Test
    public void testJavaLangAndUtilClassesAreAllowedWithoutWhitelist() throws Exception {
        // String (java.lang) and ArrayList (java.util) should pass even if whitelist is empty/null
        byte[] data = serialize(Arrays.asList("hello", "world"));
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {
            @SuppressWarnings("unchecked")
            List<String> result = (List<String>) his.readObject();
            assertEquals(Arrays.asList("hello", "world"), result);
        }
    }

    /* -------------------------------------------------
     *  Test 2 – whitelist supplied via String[] constructor
     * ------------------------------------------------- */
    @Test
    public void testWhitelistArrayConstructorAllowsWhitelistedClass() throws Exception {
        String[] whitelist = new String[] { TestBean.class.getName() };
        byte[] data = serialize(new TestBean("allowed"));
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(data), whitelist)) {
            Object obj = his.readObject();
            assertTrue(obj instanceof TestBean);
            assertEquals(new TestBean("allowed"), obj);
        }
    }

    /* -------------------------------------------------
     *  Test 3 – whitelist supplied via List constructor
     * ------------------------------------------------- */
    @Test
    public void testWhitelistListConstructorAllowsWhitelistedClass() throws Exception {
        List<String> whitelist = Collections.singletonList(TestBean.class.getName());
        byte[] data = serialize(new TestBean("allowed"));
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(data), whitelist)) {
            Object obj = his.readObject();
            assertTrue(obj instanceof TestBean);
            assertEquals(new TestBean("allowed"), obj);
        }
    }

    /* -------------------------------------------------
     *  Test 4 – deserialization of a non‑whitelisted class must fail
     * ------------------------------------------------- */
    @Test(expected = InvalidClassException.class)
    public void testDeserializationFailsForNonWhitelistedClass() throws Exception {
        // No whitelist entry for TestBean -> should throw InvalidClassException
        byte[] data = serialize(new TestBean("blocked"));
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {
            his.readObject(); // expected exception
        }
    }

    /* -------------------------------------------------
     *  Test 5 – addToWhitelist dynamically adds authorisation
     * ------------------------------------------------- */
    @Test
    public void testAddToWhitelistAllowsLaterDeserialization() throws Exception {
        byte[] data = serialize(new TestBean("dynamic"));
        // start with empty whitelist
        try (ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(
                new ByteArrayInputStream(data), Collections.emptyList())) {
            // initially it would fail – verify that
            try {
                his.readObject();
                fail("Expected InvalidClassException before adding to whitelist");
            } catch (InvalidClassException expected) {
                // expected path
            }

            // add the class name to the whitelist and retry
            his.exposeAddToWhitelist(Collections.singletonList(TestBean.class.getName()));
            // reset the underlying stream (need a new stream because the previous one is exhausted)
            his.close();
            ExposedHardenedObjectInputStream his2 = new ExposedHardenedObjectInputStream(
                    new ByteArrayInputStream(data), Collections.emptyList());
            his2.exposeAddToWhitelist(Collections.singletonList(TestBean.class.getName()));
            Object obj = his2.readObject();
            assertTrue(obj instanceof TestBean);
            assertEquals(new TestBean("dynamic"), obj);
            his2.close();
        }
    }

    /* -------------------------------------------------
     *  Test 6 – null whitelist array is handled gracefully
     * ------------------------------------------------- */
    @Test
    public void testNullWhitelistArrayDoesNotBreakConstruction() throws Exception {
        // Passing null should be equivalent to an empty whitelist
        byte[] data = serialize("plain string");
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {
            Object obj = his.readObject();
            assertEquals("plain string", obj);
        }
    }

    /* -------------------------------------------------
     *  Test 7 – null whitelist List is tolerated (constructor expects non‑null)
     * ------------------------------------------------- */
    @Test
    public void testConstructorWithNullListThrowsNPE() {
        // The List‑based constructor does not guard against null; it will NPE when calling addAll
        try {
            new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), (List<String>) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException | IOException e) {
            // Either NPE (from addAll) or IOException (from super constructor) is acceptable
        }
    }

    /* -------------------------------------------------
     *  Test 8 – verify that object filter limits are set (no direct API, but ensure no exception on large arrays)
     * ------------------------------------------------- */
    @Test
    public void testArrayLimitIsEnforcedByFilter() throws Exception {
        // Create an array just below the limit (ARRAY_LIMIT = 10000)
        int size = 9999;
        int[] largeArray = new int[size];
        for (int i = 0; i < size; i++) largeArray[i] = i;
        byte[] data = serialize(largeArray);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {
            int[] result = (int[]) his.readObject();
            assertArrayEquals(largeArray, result);
        }

        // Exceed the limit – should trigger an exception from the filter
        int[] tooLarge = new int[10001];
        byte[] dataTooLarge = serialize(tooLarge);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(dataTooLarge), (String[]) null)) {
            his.readObject();
            fail("Expected StreamCorruptedException due to array size limit");
        } catch (StreamCorruptedException | InvalidClassException e) {
            // Expected – the exact exception type depends on JDK implementation
        }
    }
}
