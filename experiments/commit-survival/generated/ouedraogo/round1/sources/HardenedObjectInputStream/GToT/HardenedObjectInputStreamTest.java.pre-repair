package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /** Simple serializable class used for whitelist testing */
    public static class CustomClass implements Serializable {
        private static final long serialVersionUID = 1L;
        String data;

        public CustomClass(String data) {
            this.data = data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomClass)) return false;
            CustomClass that = (CustomClass) o;
            return Objects.equals(data, that.data);
        }

        @Override
        public int hashCode() {
            return Objects.hash(data);
        }
    }

    /**
     * Sub‑class exposing the protected {@code addToWhitelist} method so the test
     * can manipulate the whitelist after construction.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {
        public TestableHardenedObjectInputStream(InputStream in, String[] whitelist) throws IOException {
            super(in, whitelist);
        }

        public TestableHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        public void exposeAddToWhitelist(List<String> additional) {
            super.addToWhitelist(additional);
        }
    }

    /** Helper: serialises an object to a byte[] */
    private static byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(obj);
        }
        return bos.toByteArray();
    }

    /** Helper: creates a HardenedObjectInputStream that reads from the given byte[] */
    private static HardenedObjectInputStream createStream(byte[] data, String[] whitelist) throws IOException {
        return new TestableHardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    private static HardenedObjectInputStream createStream(byte[] data, List<String> whitelist) throws IOException {
        return new TestableHardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    /* ---------------------------------------------------------------------- */
    /*  PUBLIC METHOD LIST (extracted from HardenedObjectInputStream)        */
    /* ---------------------------------------------------------------------- */
    // 1. public HardenedObjectInputStream(InputStream in, String[] whitelist) throws IOException
    // 2. public HardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException
    // 3. protected Class<?> resolveClass(ObjectStreamClass anObjectStreamClass) throws IOException, ClassNotFoundException
    // 4. protected void addToWhitelist(List<String> additionalAuthorizedClasses)

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithStringArrayWhitelist_AllowsJavaLangClass() throws Exception {
        // Serialise a java.lang.String (always whitelisted)
        String original = "hello world";
        byte[] data = serialize(original);

        // Pass an empty whitelist (null array is also allowed)
        HardenedObjectInputStream hois = createStream(data, new String[0]);

        Object read = hois.readObject();
        assertThat(read, instanceOf(String.class));
        assertEquals(original, read);
    }

    @Test
    public void testConstructorWithListWhitelist_AllowsJavaUtilClass() throws Exception {
        // Serialise a java.util.ArrayList (always whitelisted)
        List<Integer> original = Arrays.asList(1, 2, 3);
        byte[] data = serialize((Serializable) original);

        HardenedObjectInputStream hois = createStream(data, Collections.emptyList());

        Object read = hois.readObject();
        assertThat(read, instanceOf(ArrayList.class));
        assertEquals(original, read);
    }

    @Test
    public void testConstructorWithStringArrayWhitelist_RejectsNonWhitelistedClass() throws Exception {
        CustomClass original = new CustomClass("secret");
        byte[] data = serialize(original);

        // No whitelist entry for CustomClass
        HardenedObjectInputStream hois = createStream(data, new String[0]);

        try {
            hois.readObject();
            fail("Expected InvalidClassException for non‑whitelisted class");
        } catch (InvalidClassException e) {
            assertThat(e.getMessage(), containsString("Unauthorized deserialization attempt"));
            assertThat(e.getMessage(), containsString(CustomClass.class.getName()));
        }
    }

    @Test
    public void testConstructorWithListWhitelist_AllowsWhitelistedCustomClass() throws Exception {
        CustomClass original = new CustomClass("allowed");
        byte[] data = serialize(original);

        // Whitelist contains the fully qualified name of CustomClass
        List<String> whitelist = Collections.singletonList(CustomClass.class.getName());
        HardenedObjectInputStream hois = createStream(data, whitelist);

        Object read = hois.readObject();
        assertThat(read, instanceOf(CustomClass.class));
        assertEquals(original, read);
    }

    /* ---------------------------------------------------------------------- */
    /*  EDGE CASE & EXCEPTION TESTS                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNullWhitelistArray_IsTreatedAsEmpty() throws Exception {
        CustomClass original = new CustomClass("nullArray");
        byte[] data = serialize(original);

        // Pass null whitelist array – constructor should behave like an empty whitelist
        HardenedObjectInputStream hois = new TestableHardenedObjectInputStream(new ByteArrayInputStream(data), (String[]) null);

        try {
            hois.readObject();
            fail("Expected InvalidClassException when whitelist array is null");
        } catch (InvalidClassException e) {
            // expected
        }
    }

    @Test
    public void testAddToWhitelistAfterConstruction_AllowsLaterDeserialization() throws Exception {
        CustomClass original = new CustomClass("addedLater");
        byte[] data = serialize(original);

        // Start with an empty whitelist – deserialization should fail first
        TestableHardenedObjectInputStream hois = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data),
                Collections.emptyList());

        try {
            hois.readObject();
            fail("First read should fail because class is not whitelisted yet");
        } catch (InvalidClassException ignored) {
            // Expected
        }

        // Add the class to the whitelist and retry
        hois.exposeAddToWhitelist(Collections.singletonList(CustomClass.class.getName()));
        // Need a fresh stream because the previous one is exhausted
        hois = new TestableHardenedObjectInputStream(new ByteArrayInputStream(data),
                Collections.emptyList());
        hois.exposeAddToWhitelist(Collections.singletonList(CustomClass.class.getName()));

        Object read = hois.readObject();
        assertThat(read, instanceOf(CustomClass.class));
        assertEquals(original, read);
    }

    @Test
    public void testAddToWhitelistWithEmptyList_DoesNotChangeBehaviour() throws Exception {
        CustomClass original = new CustomClass("emptyAdd");
        byte[] data = serialize(original);

        TestableHardenedObjectInputStream hois = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data),
                Collections.emptyList());

        // Adding an empty list should not make the class whitelisted
        hois.exposeAddToWhitelist(Collections.emptyList());

        try {
            hois.readObject();
            fail("Deserialization should still fail after adding an empty whitelist");
        } catch (InvalidClassException e) {
            // expected
        }
    }

    @Test
    public void testResolveClassThrowsClassNotFoundException_ForNonExistingClass() throws Exception {
        // Craft a bogus ObjectStreamClass name that does not exist.
        // The easiest way is to serialize a proxy that references a missing class,
        // but for simplicity we directly invoke resolveClass via reflection.
        ObjectStreamClass bogus = ObjectStreamClass.lookup(Class.forName("java.lang.String"));
        // Change the internal name via reflection (dangerous but allowed for test)
        java.lang.reflect.Field nameField = ObjectStreamClass.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(bogus, "com.nonexistent.FakeClass");

        TestableHardenedObjectInputStream hois = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]),
                Collections.emptyList());

        try {
            hois.resolveClass(bogus);
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // expected
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  FILTER LIMIT TEST (ensuring initObjectFilter runs)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testObjectFilterIsConfigured_WithDepthAndArrayLimits() throws Exception {
        // The filter is internal to ObjectInputStream; we verify that creating the stream
        // does not throw and that a very large array exceeds the limit.
        // Build an array larger than ARRAY_LIMIT (10000) and attempt deserialization.
        int tooBig = 10001;
        int[] largeArray = new int[tooBig];
        byte[] data = serialize(largeArray);

        HardenedObjectInputStream hois = createStream(data, new String[0]);

        try {
            hois.readObject();
            fail("Expected StreamCorruptedException or InvalidClassException due to maxarray filter");
        } catch (IOException e) {
            // The exact exception type depends on JDK implementation,
            // but it must be an IOException caused by the filter.
            assertThat(e.getMessage(), anyOf(
                    containsString("maxarray"),
                    containsString("array length")
            ));
        }
    }
}
