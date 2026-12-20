package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link HardenedObjectInputStream}.
 */
public class HardenedObjectInputStreamTest {

    /** Simple serializable class used for whitelist tests. */
    public static class CustomPayload implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String data;

        public CustomPayload(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomPayload)) return false;
            CustomPayload that = (CustomPayload) o;
            return data.equals(that.data);
        }

        @Override
        public int hashCode() {
            return data.hashCode();
        }
    }

    /**
     * Helper that serialises an object to a byte array using standard
     * {@link ObjectOutputStream}.
     */
    private static byte[] toByteArray(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /**
     * Helper that deserialises an object using {@link HardenedObjectInputStream}
     * with the supplied whitelist.
     */
    private static Object fromByteArray(byte[] data, String[] whitelist) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, whitelist)) {
            return his.readObject();
        }
    }

    /**
     * Helper that deserialises an object using {@link HardenedObjectInputStream}
     * with the supplied whitelist list.
     */
    private static Object fromByteArray(byte[] data, List<String> whitelist) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, whitelist)) {
            return his.readObject();
        }
    }

    @Test
    public void testJavaLangClassIsAllowedWithoutExplicitWhitelist() throws Exception {
        String original = "Hello, Logback!";
        byte[] payload = toByteArray(original);

        // No whitelist supplied – java.lang classes should be permitted.
        Object result = fromByteArray(payload, (String[]) null);
        assertTrue(result instanceof String);
        assertEquals(original, result);
    }

    @Test
    public void testJavaUtilClassIsAllowedWithoutExplicitWhitelist() throws Exception {
        List<String> original = new ArrayList<>();
        original.add("one");
        original.add("two");
        byte[] payload = toByteArray(original);

        // No whitelist supplied – java.util classes should be permitted.
        Object result = fromByteArray(payload, (String[]) null);
        assertTrue(result instanceof ArrayList);
        assertEquals(original, result);
    }

    @Test(expected = InvalidClassException.class)
    public void testUnauthorizedCustomClassThrowsInvalidClassException() throws Exception {
        CustomPayload original = new CustomPayload("secret");
        byte[] payload = toByteArray(original);

        // Empty whitelist – custom class should be blocked.
        fromByteArray(payload, new String[0]);
    }

    @Test
    public void testWhitelistedCustomClassIsDeserializedSuccessfully() throws Exception {
        CustomPayload original = new CustomPayload("whitelisted");
        byte[] payload = toByteArray(original);

        // Whitelist contains the fully‑qualified name of CustomPayload.
        String[] whitelist = new String[] { CustomPayload.class.getName() };
        Object result = fromByteArray(payload, whitelist);
        assertTrue(result instanceof CustomPayload);
        assertEquals(original, result);
    }

    @Test
    public void testAddToWhitelistViaReflectionEnablesLaterDeserialization() throws Exception {
        CustomPayload original = new CustomPayload("dynamic");
        byte[] payload = toByteArray(original);

        // Start with an empty whitelist.
        List<String> emptyList = new ArrayList<>();
        ByteArrayInputStream bais = new ByteArrayInputStream(payload);
        HardenedObjectInputStream his = new HardenedObjectInputStream(bais, emptyList);

        // Use reflection to invoke the protected addToWhitelist method.
        Method addMethod = HardenedObjectInputStream.class.getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(his, java.util.Collections.singletonList(CustomPayload.class.getName()));

        // Now the same stream should be able to read the object.
        Object read = his.readObject();
        his.close();

        assertTrue(read instanceof CustomPayload);
        assertEquals(original, read);
    }

    @Test
    public void testObjectFilterRejectsArrayLargerThanLimit() throws Exception {
        // Build an int array larger than the ARRAY_LIMIT (10,000) defined in HardenedObjectInputStream.
        int[] largeArray = new int[HardenedObjectInputStreamTestHelper.ARRAY_LIMIT + 1];
        for (int i = 0; i < largeArray.length; i++) {
            largeArray[i] = i;
        }
        byte[] payload = toByteArray(largeArray);

        // java.util is allowed; the array itself is a java.lang object, but the filter should reject it.
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(payload), (String[]) null)) {
            his.readObject();
            fail("Expected an IOException due to array size limit, but deserialization succeeded.");
        } catch (IOException e) {
            // The exact exception type may vary between JDK versions (InvalidClassException,
            // InvalidObjectException, etc.). We only assert that it is an IOException caused by the filter.
            String msg = e.getMessage();
            assertThat(msg, anyOf(
                    containsString("maxarray"),
                    containsString("Array length"),
                    containsString("filter")
            ));
        }
    }

    /**
     * Helper class exposing the internal constants of {@link HardenedObjectInputStream}
     * for test purposes (via reflection). It is not part of production code.
     */
    private static class HardenedObjectInputStreamTestHelper {
        static final int ARRAY_LIMIT;
        static {
            int limit = -1;
            try {
                java.lang.reflect.Field f = HardenedObjectInputStream.class.getDeclaredField("ARRAY_LIMIT");
                f.setAccessible(true);
                limit = f.getInt(null);
            } catch (Exception ignored) {
            }
            ARRAY_LIMIT = limit;
        }
    }
}
