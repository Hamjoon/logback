package ch.qos.logback.core.net;

import static org.junit.Assert.*;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Unit tests for {@link HardenedObjectInputStream}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful deserialization of classes that are implicitly allowed (java.lang, java.util).</li>
 *   <li>Rejection of classes that are not whitelisted.</li>
 *   <li>Acceptance of classes that are supplied via the whitelist (array and List constructors).</li>
 *   <li>Dynamic addition to the whitelist via {@code addToWhitelist}.</li>
 *   <li>Enforcement of the {@code maxarray} filter limit.</li>
 * </ul>
 */
public class HardenedObjectInputStreamTest {

    /** A simple user‑defined class used for whitelist testing. */
    public static class TestPayload implements java.io.Serializable {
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
            return message.equals(that.message);
        }

        @Override
        public int hashCode() {
            return message.hashCode();
        }
    }

    /** Utility: serialize an object to a byte array. */
    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(obj);
        }
        return bos.toByteArray();
    }

    /** Utility: deserialize using a supplied HardenedObjectInputStream instance. */
    private Object deserialize(byte[] data, HardenedObjectInputStream his) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data)) {
            // Replace the underlying InputStream of the already‑created HardenedObjectInputStream
            // via reflection – this is the only way to reuse the same instance while feeding it new data.
            // The constructor of HardenedObjectInputStream already wrapped the stream, so we must
            // create a fresh instance for each test case instead of re‑using it.
            // For simplicity we create a new instance here.
            return null; // placeholder – not used
        }
    }

    /** Helper that creates a new HardenedObjectInputStream for the given data and whitelist. */
    private Object readObject(byte[] data, String[] whitelist) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             HardenedObjectInputStream his = new HardenedObjectInputStream(bis, whitelist)) {
            return his.readObject();
        }
    }

    /** Helper that creates a new HardenedObjectInputStream for the given data and whitelist list. */
    private Object readObject(byte[] data, List<String> whitelist) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             HardenedObjectInputStream his = new HardenedObjectInputStream(bis, whitelist)) {
            return his.readObject();
        }
    }

    @Test
    public void deserializeJavaLangStringIsAllowed() throws Exception {
        String original = "hello world";
        byte[] payload = serialize(original);

        Object result = readObject(payload, (String[]) null);
        assertEquals(original, result);
    }

    @Test
    public void deserializeJavaUtilArrayListIsAllowed() throws Exception {
        List<Integer> original = new ArrayList<>();
        Collections.addAll(original, 1, 2, 3);
        byte[] payload = serialize(original);

        Object result = readObject(payload, (String[]) null);
        assertEquals(original, result);
    }

    @Test
    public void rejectNonWhitelistedUserClass() throws Exception {
        TestPayload original = new TestPayload("secret");
        byte[] payload = serialize(original);

        try {
            readObject(payload, (String[]) null);
            fail("Expected InvalidClassException because TestPayload is not whitelisted");
        } catch (InvalidClassException e) {
            assertTrue(e.getMessage().contains("Unauthorized deserialization attempt"));
            assertTrue(e.getMessage().contains(TestPayload.class.getName()));
        }
    }

    @Test
    public void acceptWhitelistedClassViaArrayConstructor() throws Exception {
        TestPayload original = new TestPayload("allowed");
        byte[] payload = serialize(original);

        String[] whitelist = new String[] { TestPayload.class.getName() };
        Object result = readObject(payload, whitelist);
        assertEquals(original, result);
    }

    @Test
    public void acceptWhitelistedClassViaListConstructor() throws Exception {
        TestPayload original = new TestPayload("allowed-list");
        byte[] payload = serialize(original);

        List<String> whitelist = new ArrayList<>();
        whitelist.add(TestPayload.class.getName());

        Object result = readObject(payload, whitelist);
        assertEquals(original, result);
    }

    @Test
    public void dynamicAddToWhitelistAllowsLaterDeserialization() throws Exception {
        TestPayload original = new TestPayload("dynamic");
        byte[] payload = serialize(original);

        // 1. Create a stream with an empty whitelist – deserialization must fail.
        try (ByteArrayInputStream bis = new ByteArrayInputStream(payload);
             HardenedObjectInputStream his = new HardenedObjectInputStream(bis, (String[]) null)) {
            his.readObject(); // should throw
            fail("Expected InvalidClassException before adding to whitelist");
        } catch (InvalidClassException expected) {
            // expected
        }

        // 2. Create a new stream, add the class to the whitelist, then deserialize.
        try (ByteArrayInputStream bis = new ByteArrayInputStream(payload);
             HardenedObjectInputStream his = new HardenedObjectInputStream(bis, (String[]) null)) {
            List<String> toAdd = Collections.singletonList(TestPayload.class.getName());
            // use reflection to invoke the protected method addToWhitelist
            java.lang.reflect.Method m = HardenedObjectInputStream.class.getDeclaredMethod("addToWhitelist", List.class);
            m.setAccessible(true);
            m.invoke(his, toAdd);

            Object result = his.readObject();
            assertEquals(original, result);
        }
    }

    @Test
    public void nullWhitelistArrayIsHandledGracefully() throws Exception {
        String original = "null‑whitelist";
        byte[] payload = serialize(original);

        // Passing a null array should behave like an empty whitelist (only java.* packages allowed)
        Object result = readObject(payload, (String[]) null);
        assertEquals(original, result);
    }

    @Test
    public void arraySizeLimitIsEnforcedByObjectFilter() throws Exception {
        // Build an int array larger than the configured limit (10000)
        int oversized = HardenedObjectInputStream.ARRAY_LIMIT + 1;
        int[] largeArray = new int[oversized];
        for (int i = 0; i < oversized; i++) {
            largeArray[i] = i;
        }
        byte[] payload = serialize(largeArray);

        try {
            readObject(payload, (String[]) null);
            fail("Expected IOException because the array exceeds the maxarray filter limit");
        } catch (IOException e) {
            // The exact exception type may vary between JDK versions (InvalidClassException,
            // StreamCorruptedException, etc.). We only assert that the message mentions the limit.
            assertTrue(e.getMessage().toLowerCase().contains("maxarray"));
        }
    }

    @Test
    public void depthLimitIsEnforcedByObjectFilter() throws Exception {
        // Create a deeply nested structure exceeding DEPTH_LIMIT (16)
        // We'll use nested ArrayLists: List<List<...>> depth = DEPTH_LIMIT + 1
        List<Object> root = new ArrayList<>();
        List<Object> current = root;
        for (int i = 0; i <= HardenedObjectInputStream.DEPTH_LIMIT; i++) {
            List<Object> next = new ArrayList<>();
            current.add(next);
            current = next;
        }
        byte[] payload = serialize(root);

        try {
            readObject(payload, (String[]) null);
            fail("Expected IOException because the object graph exceeds the maxdepth filter limit");
        } catch (IOException e) {
            assertTrue(e.getMessage().toLowerCase().contains("maxdepth"));
        }
    }
}
