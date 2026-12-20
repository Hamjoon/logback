package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /** Simple serializable class used for whitelist testing */
    public static class Foo implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String data;

        public Foo(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Foo)) return false;
            Foo foo = (Foo) o;
            return Objects.equals(data, foo.data);
        }

        @Override
        public int hashCode() {
            return Objects.hash(data);
        }
    }

    /**
     * Helper that serialises an object to a byte array.
     */
    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /**
     * Helper that creates a HardenedObjectInputStream for the supplied
     * whitelist (array form) and reads a single object.
     */
    private Object deserializeWithWhitelist(byte[] data, String[] whitelist) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, whitelist)) {
            return his.readObject();
        }
    }

    /**
     * Helper that creates a HardenedObjectInputStream for the supplied
     * whitelist (list form) and reads a single object.
     */
    private Object deserializeWithWhitelist(byte[] data, List<String> whitelist) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, whitelist)) {
            return his.readObject();
        }
    }

    @Test
    public void deserializeJavaLangClassWithoutWhitelistSucceeds() throws Exception {
        String original = "Hello, world!";
        byte[] payload = serialize(original);

        // Empty whitelist (null) – java.lang classes must still be allowed
        Object result = deserializeWithWhitelist(payload, (String[]) null);
        assertEquals(String.class, result.getClass());
        assertEquals(original, result);
    }

    @Test
    public void deserializeWhitelistedCustomClassSucceeds() throws Exception {
        Foo original = new Foo("test-data");
        byte[] payload = serialize(original);

        String[] whitelist = new String[] { Foo.class.getName() };
        Object result = deserializeWithWhitelist(payload, whitelist);
        assertTrue(result instanceof Foo);
        assertEquals(original, result);
    }

    @Test(expected = InvalidClassException.class)
    public void deserializeNonWhitelistedCustomClassFails() throws Exception {
        Foo original = new Foo("should‑fail");
        byte[] payload = serialize(original);

        // No whitelist entry for Foo – should be rejected
        deserializeWithWhitelist(payload, (String[]) null);
    }

    @Test
    public void addToWhitelistAfterConstructionAllowsLaterDeserialization() throws Exception {
        Foo original = new Foo("added‑later");
        byte[] payload = serialize(original);

        // Start with an empty whitelist
        ByteArrayInputStream bais = new ByteArrayInputStream(payload);
        HardenedObjectInputStream his = new HardenedObjectInputStream(bais, new String[0]);

        // Dynamically add Foo to the whitelist before reading
        his.addToWhitelist(Collections.singletonList(Foo.class.getName()));
        Object result = his.readObject();
        his.close();

        assertTrue(result instanceof Foo);
        assertEquals(original, result);
    }

    @Test
    public void whitelistConstructorAcceptsListForm() throws Exception {
        Foo original = new Foo("list‑whitelist");
        byte[] payload = serialize(original);

        List<String> list = new ArrayList<>();
        list.add(Foo.class.getName());

        Object result = deserializeWithWhitelist(payload, list);
        assertTrue(result instanceof Foo);
        assertEquals(original, result);
    }

    @Test
    public void objectFilterRejectsArrayLargerThanLimit() throws Exception {
        // Create an array larger than the configured ARRAY_LIMIT (10000)
        int[] largeArray = new int[HardenedObjectInputStream.ARRAY_LIMIT + 1];
        for (int i = 0; i < largeArray.length; i++) {
            largeArray[i] = i;
        }
        byte[] payload = serialize(largeArray);

        // Use an empty whitelist – primitive arrays are in java.lang, but the filter should reject the size
        ByteArrayInputStream bais = new ByteArrayInputStream(payload);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, (String[]) null)) {
            his.readObject();
            fail("Expected InvalidClassException due to array size limit");
        } catch (InvalidClassException e) {
            // The filter rejects the array; message contains "maxarray"
            assertThat(e.getMessage(), containsString("maxarray"));
        }
    }

    @Test
    public void objectFilterAllowsArrayWithinLimit() throws Exception {
        // Array size exactly at the limit should be accepted
        int[] okArray = new int[HardenedObjectInputStream.ARRAY_LIMIT];
        for (int i = 0; i < okArray.length; i++) {
            okArray[i] = i;
        }
        byte[] payload = serialize(okArray);

        Object result = deserializeWithWhitelist(payload, (String[]) null);
        assertTrue(result instanceof int[]);
        assertArrayEquals(okArray, (int[]) result);
    }
}
