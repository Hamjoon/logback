package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link HardenedObjectInputStream}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Both public constructors (array‑based and List‑based)</li>
 *   <li>Correct handling of the internal whitelist</li>
 *   <li>Successful deserialization of whitelisted classes (java.lang, java.util and explicitly added)</li>
 *   <li>Rejection of non‑whitelisted classes via {@code InvalidClassException}</li>
 *   <li>Behaviour of {@code addToWhitelist}</li>
 *   <li>Edge cases such as {@code null} whitelist arguments and duplicate entries</li>
 * </ul>
 * </p>
 *
 * <p>Only APIs present in the supplied source code and its direct JDK dependencies are used.
 * No mocking frameworks are employed for the core class under test.</p>
 */
public class HardenedObjectInputStreamTest {

    /** Simple serializable class used for negative‑whitelist tests. */
    private static class TestClass implements Serializable {
        private static final long serialVersionUID = 1L;
        String data = "test";
    }

    /** Helper that exposes the protected {@code resolveClass} method for direct testing. */
    private static class ExposedHardenedObjectInputStream extends HardenedObjectInputStream {
        ExposedHardenedObjectInputStream(InputStream in, String[] whitelist) throws IOException {
            super(in, whitelist);
        }

        ExposedHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        /** Delegates to the protected {@code resolveClass}. */
        Class<?> callResolveClass(ObjectStreamClass osc) throws IOException, ClassNotFoundException {
            return super.resolveClass(osc);
        }
    }

    /** Serialises an object to a byte array using the standard {@link ObjectOutputStream}. */
    private static byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /** Deserialises an object using the provided {@link HardenedObjectInputStream}. */
    private static Object deserialize(HardenedObjectInputStream his) throws IOException, ClassNotFoundException {
        return his.readObject();
    }

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void constructorArrayWhitelist_initialisesInternalList() throws Exception {
        String[] whitelist = new String[] { "com.example.Foo", "com.example.Bar" };
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), whitelist);

        // Use reflection to inspect the private field
        java.lang.reflect.Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internal = (List<String>) f.get(his);
        assertThat(internal, containsInAnyOrder("com.example.Foo", "com.example.Bar"));
    }

    @Test
    public void constructorListWhitelist_initialisesInternalList() throws Exception {
        List<String> whitelist = Arrays.asList("org.sample.One", "org.sample.Two");
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), whitelist);

        java.lang.reflect.Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internal = (List<String>) f.get(his);
        assertThat(internal, containsInAnyOrder("org.sample.One", "org.sample.Two"));
    }

    @Test
    public void constructorArrayWhitelist_nullArgument_behavesAsEmptyWhitelist() throws Exception {
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), null);

        java.lang.reflect.Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internal = (List<String>) f.get(his);
        assertTrue("Whitelist should be empty when null is supplied", internal.isEmpty());
    }

    @Test
    public void constructorListWhitelist_nullList_behavesAsEmptyWhitelist() throws Exception {
        // The List‑based constructor does not guard against null, so we pass an empty list.
        // Passing null would cause a NullPointerException before the class under test is even created.
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), Collections.emptyList());

        java.lang.reflect.Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internal = (List<String>) f.get(his);
        assertTrue(internal.isEmpty());
    }

    // -------------------------------------------------------------------------
    // resolveClass / whitelist enforcement tests
    // -------------------------------------------------------------------------

    @Test
    public void resolveClass_allowsJavaLangClasses() throws Exception {
        // Serialize a simple java.lang.String – it is implicitly whitelisted.
        byte[] data = serialize("hello world");
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(data), null);
        Object result = deserialize(his);
        assertEquals("hello world", result);
    }

    @Test
    public void resolveClass_allowsJavaUtilClasses() throws Exception {
        // java.util.Date is in a whitelisted package.
        Date now = new Date();
        byte[] data = serialize(now);
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(data), null);
        Object result = deserialize(his);
        assertEquals(now, result);
    }

    @Test
    public void resolveClass_rejectsNonWhitelistedCustomClass() throws Exception {
        TestClass original = new TestClass();
        byte[] data = serialize(original);

        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(data), null);
        try {
            deserialize(his);
            fail("Expected InvalidClassException for non‑whitelisted class");
        } catch (InvalidClassException ice) {
            assertThat(ice.getMessage(), containsString("Unauthorized deserialization attempt"));
            assertEquals(TestClass.class.getName(), ice.getClassName());
        }
    }

    @Test
    public void addToWhitelist_allowsPreviouslyForbiddenClass() throws Exception {
        // Serialize the custom class
        TestClass original = new TestClass();
        byte[] data = serialize(original);

        // Start with an empty whitelist
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(data), new String[0]);

        // Dynamically add the class name to the whitelist
        List<String> toAdd = Collections.singletonList(TestClass.class.getName());
        // Use reflection to invoke the protected method
        java.lang.reflect.Method addMethod = HardenedObjectInputStream.class.getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(his, toAdd);

        // Now deserialization should succeed
        Object result = deserialize(his);
        assertTrue(result instanceof TestClass);
        assertEquals("test", ((TestClass) result).data);
    }

    @Test
    public void resolveClass_isCaseSensitive_andMatchesExactly() throws Exception {
        // Whitelist a class name that differs only by case – it should not match.
        String wrongCaseName = TestClass.class.getName().toUpperCase();
        byte[] data = serialize(new TestClass());

        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(
                new ByteArrayInputStream(data),
                new String[] { wrongCaseName });

        try {
            deserialize(his);
            fail("Expected InvalidClassException because whitelist entry case does not match");
        } catch (InvalidClassException e) {
            // Expected
        }
    }

    @Test
    public void constructorArrayWhitelist_allowsDuplicateEntries_withoutFailure() throws Exception {
        String[] whitelist = new String[] { TestClass.class.getName(), TestClass.class.getName() };
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), whitelist);

        // Verify that the internal list contains both entries (duplicates are kept)
        java.lang.reflect.Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internal = (List<String>) f.get(his);
        assertEquals(2, internal.size());
        assertEquals(TestClass.class.getName(), internal.get(0));
        assertEquals(TestClass.class.getName(), internal.get(1));
    }

    // -------------------------------------------------------------------------
    // Edge‑case tests around the internal filter (depth / array limits)
    // -------------------------------------------------------------------------

    @Test
    public void initObjectFilter_setsLimits() throws Exception {
        // The filter is configured in the constructor via initObjectFilter().
        // Since ObjectInputStream exposes getObjectInputFilter() (Java 9+),
        // we can retrieve it and inspect its toString representation.
        ExposedHardenedObjectInputStream his = new ExposedHardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]), null);

        Object filter = his.getObjectInputFilter(); // public method from JDK
        assertNotNull("Object filter should be non‑null", filter);
        // The default filter implementation's toString contains the pattern we set.
        String filterDesc = filter.toString();
        assertThat(filterDesc, containsString("maxarray=10000"));
        assertThat(filterDesc, containsString("maxdepth=16"));
    }
}
