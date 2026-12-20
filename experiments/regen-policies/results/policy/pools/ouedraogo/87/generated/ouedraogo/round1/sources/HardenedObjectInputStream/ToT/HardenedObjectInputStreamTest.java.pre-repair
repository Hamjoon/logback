package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /** Simple serializable payload used in the tests. */
    public static class TestPayload implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String message;

        public TestPayload(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TestPayload)) return false;
            TestPayload that = (TestPayload) o;
            return Objects.equals(message, that.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message);
        }
    }

    /** Helper that serialises an object to a byte array. */
    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /** Helper that creates a HardenedObjectInputStream from a byte array and a whitelist. */
    private HardenedObjectInputStream createStream(byte[] data, String[] whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    /** Helper that creates a HardenedObjectInputStream from a byte array and a whitelist List. */
    private HardenedObjectInputStream createStream(byte[] data, List<String> whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    /** -----------------------------------------------------------------
     *  1. Constructor tests – array based whitelist
     * ----------------------------------------------------------------- */

    @Test
    public void constructorArrayWhitelist_AllowsAuthorizedClass() throws Exception {
        // whitelist contains the fully‑qualified name of TestPayload
        String[] whitelist = new String[] { TestPayload.class.getName() };
        TestPayload original = new TestPayload("hello");
        byte[] data = serialize(original);

        try (HardenedObjectInputStream his = createStream(data, whitelist)) {
            Object read = his.readObject();
            assertThat(read, instanceOf(TestPayload.class));
            assertEquals(original, read);
        }
    }

    @Test
    public void constructorArrayWhitelist_RejectsUnauthorizedClass() throws Exception {
        // empty whitelist – TestPayload is not in java.* packages
        String[] whitelist = new String[0];
        TestPayload original = new TestPayload("bad");
        byte[] data = serialize(original);

        try (HardenedObjectInputStream his = createStream(data, whitelist)) {
            try {
                his.readObject();
                fail("Expected InvalidClassException because class is not whitelisted");
            } catch (InvalidClassException e) {
                assertThat(e.getMessage(), containsString("Unauthorized deserialization attempt"));
                assertThat(e.getMessage(), containsString(TestPayload.class.getName()));
            }
        }
    }

    @Test
    public void constructorArrayWhitelist_NullWhitelistBehavesAsEmpty() throws Exception {
        // null whitelist should be treated like an empty list
        TestPayload original = new TestPayload("null‑list");
        byte[] data = serialize(original);

        try (HardenedObjectInputStream his = createStream(data, (String[]) null)) {
            try {
                his.readObject();
                fail("Expected InvalidClassException for non‑java class with null whitelist");
            } catch (InvalidClassException e) {
                // expected
            }
        }

        // java.lang.String is always allowed, even with null whitelist
        String originalString = "always‑allowed";
        byte[] stringData = serialize(originalString);
        try (HardenedObjectInputStream his = createStream(stringData, (String[]) null)) {
            Object read = his.readObject();
            assertEquals(originalString, read);
        }
    }

    /** -----------------------------------------------------------------
     *  2. Constructor tests – List based whitelist
     * ----------------------------------------------------------------- */

    @Test
    public void constructorListWhitelist_AllowsWhenClassIsAdded() throws Exception {
        List<String> whitelist = new ArrayList<>();
        whitelist.add(TestPayload.class.getName());

        TestPayload original = new TestPayload("list‑whitelist");
        byte[] data = serialize(original);

        try (HardenedObjectInputStream his = createStream(data, whitelist)) {
            Object read = his.readObject();
            assertEquals(original, read);
        }
    }

    /** -----------------------------------------------------------------
     *  3. addToWhitelist – dynamic authorisation
     * ----------------------------------------------------------------- */

    @Test
    public void addToWhitelist_MakesPreviouslyUnauthorizedClassAllowed() throws Exception {
        // start with an empty whitelist – deserialization must fail
        List<String> empty = Collections.emptyList();
        TestPayload payload = new TestPayload("dynamic");
        byte[] data = serialize(payload);

        // first attempt: should fail
        try (HardenedObjectInputStream his = createStream(data, empty)) {
            try {
                his.readObject();
                fail("Expected InvalidClassException before adding to whitelist");
            } catch (InvalidClassException ignored) {
                // expected
            }
        }

        // second attempt: after adding the class to the whitelist
        HardenedObjectInputStream his2 = createStream(data, empty);
        his2.addToWhitelist(Collections.singletonList(TestPayload.class.getName()));
        Object read = his2.readObject();
        assertEquals(payload, read);
        his2.close();
    }

    /** -----------------------------------------------------------------
     *  4. isWhitelisted – private method via reflection
     * ----------------------------------------------------------------- */

    @Test
    public void isWhitelisted_ReflectiveAccess_RecognisesJavaPackagesAndCustomEntries() throws Exception {
        HardenedObjectInputStream his = createStream(new byte[0], (String[]) null);
        java.lang.reflect.Method method = HardenedObjectInputStream.class
                .getDeclaredMethod("isWhitelisted", String.class);
        method.setAccessible(true);

        // java.lang classes are always authorised
        assertTrue((Boolean) method.invoke(his, "java.lang.Integer"));

        // java.util classes are always authorised
        assertTrue((Boolean) method.invoke(his, "java.util.ArrayList"));

        // custom class not in whitelist -> false
        assertFalse((Boolean) method.invoke(his, TestPayload.class.getName()));

        // after adding to whitelist, it becomes true
        his.addToWhitelist(Collections.singletonList(TestPayload.class.getName()));
        assertTrue((Boolean) method.invoke(his, TestPayload.class.getName()));
    }

    /** -----------------------------------------------------------------
     *  5. Array size limit enforced by the internal ObjectInputFilter
     * ----------------------------------------------------------------- */

    @Test
    public void arraySizeExceedingLimit_TriggersObjectInputFilter() throws Exception {
        // Create an int array larger than ARRAY_LIMIT (10000)
        int[] hugeArray = new int[HardenedObjectInputStream.ARRAY_LIMIT + 1];
        for (int i = 0; i < hugeArray.length; i++) {
            hugeArray[i] = i;
        }
        byte[] data = serialize(hugeArray);

        // The filter should reject the stream – we expect an IOException.
        try (HardenedObjectInputStream his = createStream(data, (String[]) null)) {
            his.readObject(); // this line should throw
            fail("Expected an IOException because the array exceeds the configured maxarray limit");
        } catch (IOException e) {
            // JDK 9+ throws InvalidClassException with a message that contains "maxarray".
            assertThat(e.getMessage(), anyOf(
                    containsString("maxarray"),
                    containsString("exceeds the maximum array size")
            ));
        }
    }

    /** -----------------------------------------------------------------
     *  6. Depth limit – nested objects exceeding DEPTH_LIMIT
     * ----------------------------------------------------------------- */

    @Test
    public void nestedObjectDepthExceedingLimit_TriggersObjectInputFilter() throws Exception {
        // Build a chain of nested lists deeper than DEPTH_LIMIT (16)
        Object current = "leaf";
        for (int i = 0; i < HardenedObjectInputStream.DEPTH_LIMIT + 1; i++) {
            List<Object> wrapper = new ArrayList<>();
            wrapper.add(current);
            current = wrapper;
        }
        byte[] data = serialize(current);

        try (HardenedObjectInputStream his = createStream(data, (String[]) null)) {
            his.readObject();
            fail("Expected an IOException because the object graph depth exceeds the configured maxdepth limit");
        } catch (IOException e) {
            // JDK may report maxdepth in the message
            assertThat(e.getMessage(), anyOf(
                    containsString("maxdepth"),
                    containsString("exceeds the maximum depth")
            ));
        }
    }
}
