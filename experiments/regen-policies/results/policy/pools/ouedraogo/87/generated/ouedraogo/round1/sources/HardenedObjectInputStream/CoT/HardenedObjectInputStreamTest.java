package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /**
     * Simple serializable class used for whitelist testing.
     */
    public static class MyData implements Serializable {
        private static final long serialVersionUID = 1L;
        String message;

        public MyData(String message) {
            this.message = message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyData)) return false;
            MyData other = (MyData) o;
            return Objects.equals(message, other.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message);
        }
    }

    /**
     * Helper subclass that makes the protected {@code addToWhitelist}
     * method public for testing purposes.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {

        public TestableHardenedObjectInputStream(InputStream in, String[] whitelist) throws IOException {
            super(in, whitelist);
        }

        public TestableHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        @Override
        public void addToWhitelist(List<String> additionalAuthorizedClasses) {
            super.addToWhitelist(additionalAuthorizedClasses);
        }
    }

    /**
     * Utility method that serializes an object to a byte array.
     */
    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /**
     * PUBLIC METHOD: HardenedObjectInputStream(InputStream in, String[] whitelist)
     *
     * Basic test – deserialization of a java.lang class (String) with a null whitelist.
     */
    @Test
    public void testDeserializeStringWithNullWhitelist() throws Exception {
        String original = "Hello, world!";
        byte[] data = serialize(original);

        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             HardenedObjectInputStream hoin = new HardenedObjectInputStream(bais, null)) {

            Object read = hoin.readObject();
            assertTrue(read instanceof String);
            assertEquals(original, read);
        }
    }

    /**
     * PUBLIC METHOD: HardenedObjectInputStream(InputStream in, String[] whitelist)
     *
     * Test that a whitelisted custom class can be deserialized.
     */
    @Test
    public void testDeserializeWhitelistedClassArrayConstructor() throws Exception {
        MyData original = new MyData("test");
        byte[] data = serialize(original);

        String[] whitelist = new String[] { MyData.class.getName() };
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             HardenedObjectInputStream hoin = new HardenedObjectInputStream(bais, whitelist)) {

            Object read = hoin.readObject();
            assertTrue(read instanceof MyData);
            assertEquals(original, read);
        }
    }

    /**
     * PUBLIC METHOD: HardenedObjectInputStream(InputStream in, String[] whitelist)
     *
     * Edge case – attempting to deserialize a non‑whitelisted custom class should
     * raise InvalidClassException.
     */
    @Test(expected = InvalidClassException.class)
    public void testDeserializeNonWhitelistedClassThrows() throws Exception {
        MyData original = new MyData("should fail");
        byte[] data = serialize(original);

        // Empty whitelist – MyData is not authorized.
        String[] whitelist = new String[0];
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             HardenedObjectInputStream hoin = new HardenedObjectInputStream(bais, whitelist)) {

            hoin.readObject(); // should throw InvalidClassException
        }
    }

    /**
     * PUBLIC METHOD: HardenedObjectInputStream(InputStream in, List<String> whitelist)
     *
     * Verify that a List‑based whitelist works the same as the array version.
     */
    @Test
    public void testDeserializeWhitelistedClassListConstructor() throws Exception {
        MyData original = new MyData("list whitelist");
        byte[] data = serialize(original);

        List<String> whitelist = Collections.singletonList(MyData.class.getName());
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             HardenedObjectInputStream hoin = new HardenedObjectInputStream(bais, whitelist)) {

            Object read = hoin.readObject();
            assertTrue(read instanceof MyData);
            assertEquals(original, read);
        }
    }

    /**
     * PUBLIC METHOD: addToWhitelist (protected)
     *
     * Use the testable subclass to add a class after construction and verify that
     * deserialization now succeeds.
     */
    @Test
    public void testAddToWhitelistAllowsLaterDeserialization() throws Exception {
        MyData original = new MyData("added later");
        byte[] data = serialize(original);

        // Start with an empty whitelist.
        List<String> initialWhitelist = new ArrayList<>();
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             TestableHardenedObjectInputStream hoin = new TestableHardenedObjectInputStream(bais, initialWhitelist)) {

            // First attempt should fail.
            try {
                hoin.readObject();
                fail("Expected InvalidClassException because class is not whitelisted yet");
            } catch (InvalidClassException e) {
                // expected
            }

            // Add the class to the whitelist.
            hoin.addToWhitelist(Collections.singletonList(MyData.class.getName()));

            // Need a new stream because the previous one is exhausted.
            ByteArrayInputStream bais2 = new ByteArrayInputStream(data);
            hoin.close(); // close previous instance
            try (TestableHardenedObjectInputStream hoin2 = new TestableHardenedObjectInputStream(bais2, initialWhitelist)) {
                hoin2.addToWhitelist(Collections.singletonList(MyData.class.getName()));
                Object read = hoin2.readObject();
                assertTrue(read instanceof MyData);
                assertEquals(original, read);
            }
        }
    }

    /**
     * Edge case – passing a null InputStream should result in a NullPointerException
     * from the superclass constructor.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullInputStream() throws IOException {
        new HardenedObjectInputStream(null, (String[]) null);
    }

    /**
     * Edge case – whitelist containing a class name that does not exist should not
     * cause any problem at construction time; the check happens during deserialization.
     */
    @Test
    public void testWhitelistWithNonExistentClassDoesNotAffectOtherDeserialization() throws Exception {
        String original = "still works";
        byte[] data = serialize(original);

        String[] whitelist = new String[] { "non.existent.ClassName" };
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             HardenedObjectInputStream hoin = new HardenedObjectInputStream(bais, whitelist)) {

            Object read = hoin.readObject();
            assertTrue(read instanceof String);
            assertEquals(original, read);
        }
    }

    /**
     * Verify that java.util classes are automatically allowed without being
     * explicitly whitelisted.
     */
    @Test
    public void testDeserializeJavaUtilClassWithoutWhitelist() throws Exception {
        ArrayList<Integer> original = new ArrayList<>(Arrays.asList(1, 2, 3));
        byte[] data = serialize(original);

        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             HardenedObjectInputStream hoin = new HardenedObjectInputStream(bais, null)) {

            @SuppressWarnings("unchecked")
            ArrayList<Integer> read = (ArrayList<Integer>) hoin.readObject();
            assertEquals(original, read);
        }
    }
}
