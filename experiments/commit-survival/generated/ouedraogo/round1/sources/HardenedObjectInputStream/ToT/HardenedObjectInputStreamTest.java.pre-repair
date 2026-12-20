package ch.qos.logback.core.net;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;
import java.lang.reflect.*;

public class HardenedObjectInputStreamTest {

    // Simple serializable class used in several tests
    public static class Dummy implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String payload;

        public Dummy(String payload) {
            this.payload = payload;
        }

        public String getPayload() {
            return payload;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Dummy)) return false;
            Dummy other = (Dummy) o;
            return Objects.equals(payload, other.payload);
        }

        @Override
        public int hashCode() {
            return Objects.hash(payload);
        }
    }

    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /**
     * Helper that creates a HardenedObjectInputStream with the given whitelist
     * (array form) and returns the deserialized object.
     */
    private Object deserializeWithArrayWhitelist(byte[] data, String[] whitelist)
            throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, whitelist)) {
            return his.readObject();
        }
    }

    /**
     * Helper that creates a HardenedObjectInputStream with the given whitelist
     * (list form) and returns the deserialized object.
     */
    private Object deserializeWithListWhitelist(byte[] data, List<String> whitelist)
            throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, whitelist)) {
            return his.readObject();
        }
    }

    // -------------------------------------------------------------------------
    // Tests for the constructor that takes a String[] whitelist
    // -------------------------------------------------------------------------

    @Test
    public void constructorArrayWhitelist_allowsWhitelistedClass() throws Exception {
        Dummy original = new Dummy("test");
        byte[] data = serialize(original);

        String[] whitelist = new String[] { Dummy.class.getName() };
        Object result = deserializeWithArrayWhitelist(data, whitelist);

        assertThat(result, instanceOf(Dummy.class));
        assertEquals(original, result);
    }

    @Test
    public void constructorArrayWhitelist_rejectsNonWhitelistedClass() throws Exception {
        Dummy original = new Dummy("blocked");
        byte[] data = serialize(original);

        String[] emptyWhitelist = new String[0];
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream his = new HardenedObjectInputStream(bais, emptyWhitelist)) {
            // reading should trigger resolveClass and throw InvalidClassException
            assertThrows(InvalidClassException.class, his::readObject);
        }
    }

    @Test
    public void constructorArrayWhitelist_allowsJavaLangAndUtilClassesByDefault() throws Exception {
        String original = "a java.lang.String";
        byte[] data = serialize(original);

        // null whitelist -> only built‑in packages are allowed
        Object result = deserializeWithArrayWhitelist(data, null);
        assertThat(result, instanceOf(String.class));
        assertEquals(original, result);
    }

    // -------------------------------------------------------------------------
    // Tests for the constructor that takes a List<String> whitelist
    // -------------------------------------------------------------------------

    @Test
    public void constructorListWhitelist_allowsWhitelistedClass() throws Exception {
        Dummy original = new Dummy("list-whitelist");
        byte[] data = serialize(original);

        List<String> whitelist = Collections.singletonList(Dummy.class.getName());
        Object result = deserializeWithListWhitelist(data, whitelist);

        assertThat(result, instanceOf(Dummy.class));
        assertEquals(original, result);
    }

    @Test
    public void constructorListWhitelist_handlesNullListGracefully() throws Exception {
        // The source code does not guard against a null list, but the public API
        // never passes null (the only callers in the library use a non‑null list).
        // This test ensures that if a null is given, a NullPointerException is thrown.
        Dummy original = new Dummy("null-list");
        byte[] data = serialize(original);

        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try {
            new HardenedObjectInputStream(bais, (List<String>) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    // -------------------------------------------------------------------------
    // Tests for resolveClass (indirectly via deserialization)
    // -------------------------------------------------------------------------

    @Test
    public void resolveClass_allowsJavaUtilClassWithoutExplicitWhitelist() throws Exception {
        // java.util.ArrayList is in a permitted package
        List<Integer> original = new ArrayList<>(Arrays.asList(1, 2, 3));
        byte[] data = serialize(original);

        // Empty whitelist – the class should still be allowed
        Object result = deserializeWithArrayWhitelist(data, new String[0]);
        assertThat(result, instanceOf(ArrayList.class));
        assertEquals(original, result);
    }

    // -------------------------------------------------------------------------
    // Tests for the private isWhitelisted method (via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void isWhitelisted_detectsJavaLangPackage() throws Exception {
        HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]), new String[0]);

        Method m = HardenedObjectInputStream.class.getDeclaredMethod("isWhitelisted", String.class);
        m.setAccessible(true);

        boolean result = (boolean) m.invoke(his, "java.lang.String");
        assertTrue(result);
    }

    @Test
    public void isWhitelisted_respectsExplicitWhitelist() throws Exception {
        HardenedObjectInputStream his = new HardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]),
                new String[] { Dummy.class.getName() });

        Method m = HardenedObjectInputStream.class.getDeclaredMethod("isWhitelisted", String.class);
        m.setAccessible(true);

        boolean allowed = (boolean) m.invoke(his, Dummy.class.getName());
        boolean denied = (boolean) m.invoke(his, "java.time.LocalDate"); // not java.* nor whitelisted

        assertTrue(allowed);
        assertFalse(denied);
    }

    // -------------------------------------------------------------------------
    // Tests for addToWhitelist
    // -------------------------------------------------------------------------

    @Test
    public void addToWhitelist_allowsLaterDeserializationOfPreviouslyBlockedClass() throws Exception {
        Dummy original = new Dummy("dynamic");
        byte[] data = serialize(original);

        // Start with an empty whitelist – deserialization must fail
        ByteArrayInputStream bais1 = new ByteArrayInputStream(data);
        HardenedObjectInputStream his1 = new HardenedObjectInputStream(bais1, new ArrayList<String>());
        try {
            his1.readObject();
            fail("Expected InvalidClassException before whitelist expansion");
        } catch (InvalidClassException expected) {
            // expected
        } finally {
            his1.close();
        }

        // Add the class name to the whitelist and try again
        List<String> extra = Collections.singletonList(Dummy.class.getName());
        HardenedObjectInputStream his2 = new HardenedObjectInputStream(
                new ByteArrayInputStream(data), new ArrayList<String>());
        // use protected method via reflection
        Method addMethod = HardenedObjectInputStream.class.getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(his2, extra);

        Object result = his2.readObject();
        assertThat(result, instanceOf(Dummy.class));
        assertEquals(original, result);
        his2.close();
    }

    // -------------------------------------------------------------------------
    // Tests for initObjectFilter (indirectly via array‑size limit)
    // -------------------------------------------------------------------------

    @Test
    public void initObjectFilter_enforcesMaxArrayLimit() throws Exception {
        // Build an array larger than ARRAY_LIMIT (10000) – the filter should reject it.
        int oversized = 12000;
        int[] bigArray = new int[oversized];
        Arrays.fill(bigArray, 42);
        byte[] data = serialize(bigArray);

        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        HardenedObjectInputStream his = new HardenedObjectInputStream(bais, new String[0]);

        // Since the filter is configured with maxarray=10000, reading should throw
        // an InvalidClassException wrapped in an ObjectStreamException.
        try {
            his.readObject();
            fail("Expected java.io.StreamCorruptedException due to array size limit");
        } catch (StreamCorruptedException | InvalidClassException expected) {
            // acceptable – filter prevented the oversized array
        } finally {
            his.close();
        }
    }
}
