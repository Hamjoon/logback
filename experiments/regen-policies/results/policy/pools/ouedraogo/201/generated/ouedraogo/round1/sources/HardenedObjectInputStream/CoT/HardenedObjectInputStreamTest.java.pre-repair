package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /** Simple serializable bean used for the tests. */
    private static class SimpleBean implements Serializable {
        private static final long serialVersionUID = 1L;
        String message;

        SimpleBean(String message) {
            this.message = message;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleBean)) return false;
            SimpleBean that = (SimpleBean) o;
            return Objects.equals(message, that.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message);
        }
    }

    /** Helper that exposes the protected addToWhitelist method. */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {
        TestableHardenedObjectInputStream(InputStream in, String[] whitelist) throws IOException {
            super(in, whitelist);
        }

        TestableHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        /** Public wrapper for the protected method so the test can call it. */
        public void addToWhitelistPublic(List<String> classes) {
            super.addToWhitelist(classes);
        }
    }

    /** Serialises an object to a byte array using standard ObjectOutputStream. */
    private static byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
        }
        return baos.toByteArray();
    }

    /** Deserialises an object using the supplied HardenedObjectInputStream. */
    private static Object deserialize(HardenedObjectInputStream his) throws IOException, ClassNotFoundException {
        return his.readObject();
    }

    /* ------------------------------------------------------------------- */
    /*  PUBLIC CONSTRUCTORS                                                  */
    /* ------------------------------------------------------------------- */

    @Test
    public void constructorArrayWhitelist_AllowsWhitelistedClass() throws Exception {
        SimpleBean bean = new SimpleBean("hello");
        byte[] data = serialize(bean);

        String[] whitelist = new String[] { SimpleBean.class.getName() };
        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), whitelist)) {
            Object obj = deserialize(his);
            assertThat(obj, instanceOf(SimpleBean.class));
            assertEquals(bean, obj);
        }
    }

    @Test
    public void constructorArrayWhitelist_RejectsNonWhitelistedClass() throws Exception {
        SimpleBean bean = new SimpleBean("bad");
        byte[] data = serialize(bean);

        String[] emptyWhitelist = new String[0];
        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), emptyWhitelist)) {
            try {
                deserialize(his);
                fail("Expected InvalidClassException because class is not whitelisted");
            } catch (InvalidClassException e) {
                assertThat(e.getMessage(), containsString("Unauthorized deserialization attempt"));
                assertEquals(SimpleBean.class.getName(), e.getClassName());
            }
        }
    }

    @Test
    public void constructorArrayWhitelist_NullWhitelistBehavesLikeEmpty() throws Exception {
        SimpleBean bean = new SimpleBean("null");
        byte[] data = serialize(bean);

        // pass null as whitelist
        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), (String[]) null)) {
            try {
                deserialize(his);
                fail("Expected InvalidClassException for null whitelist");
            } catch (InvalidClassException e) {
                // expected
            }
        }
    }

    @Test
    public void constructorListWhitelist_AllowsWhitelistedClass() throws Exception {
        SimpleBean bean = new SimpleBean("list");
        byte[] data = serialize(bean);

        List<String> whitelist = Collections.singletonList(SimpleBean.class.getName());
        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), whitelist)) {
            Object obj = deserialize(his);
            assertEquals(bean, obj);
        }
    }

    @Test
    public void constructorListWhitelist_RejectsWhenNotInList() throws Exception {
        SimpleBean bean = new SimpleBean("reject");
        byte[] data = serialize(bean);

        List<String> whitelist = Collections.emptyList();
        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), whitelist)) {
            try {
                deserialize(his);
                fail("Expected InvalidClassException because class is not in whitelist");
            } catch (InvalidClassException e) {
                // expected
            }
        }
    }

    /* ------------------------------------------------------------------- */
    /*  PROTECTED addToWhitelist (tested via subclass)                      */
    /* ------------------------------------------------------------------- */

    @Test
    public void addToWhitelist_AllowsLaterDeserialization() throws Exception {
        SimpleBean bean = new SimpleBean("dynamic");
        byte[] data = serialize(bean);

        // start with empty whitelist
        TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), new String[0]);

        // add class after construction
        his.addToWhitelistPublic(Collections.singletonList(SimpleBean.class.getName()));

        // now deserialization should succeed
        Object obj = deserialize(his);
        assertEquals(bean, obj);
        his.close();
    }

    /* ------------------------------------------------------------------- */
    /*  Implicit whitelist for java.lang / java.util packages               */
    /* ------------------------------------------------------------------- */

    @Test
    public void javaLangClass_IsAllowedWithoutExplicitWhitelist() throws Exception {
        String original = "just a string";
        byte[] data = serialize(original);

        // empty whitelist, but java.lang.String should be permitted
        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), new String[0])) {
            Object obj = deserialize(his);
            assertEquals(original, obj);
        }
    }

    @Test
    public void javaUtilClass_IsAllowedWithoutExplicitWhitelist() throws Exception {
        List<Integer> original = Arrays.asList(1, 2, 3);
        byte[] data = serialize(original);

        // empty whitelist, java.util.List implementation should be permitted
        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), Collections.emptyList())) {
            @SuppressWarnings("unchecked")
            List<Integer> read = (List<Integer>) deserialize(his);
            assertEquals(original, read);
        }
    }

    /* ------------------------------------------------------------------- */
    /*  Edge case: array size limit (ARRAY_LIMIT = 10000)                  */
    /* ------------------------------------------------------------------- */

    @Test
    public void arrayWithinLimit_IsDeserializedSuccessfully() throws Exception {
        // create an int array smaller than the limit
        int[] smallArray = new int[HardenedObjectInputStream.ARRAY_LIMIT - 1];
        for (int i = 0; i < smallArray.length; i++) {
            smallArray[i] = i;
        }
        byte[] data = serialize(smallArray);

        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), new String[0])) {
            int[] read = (int[]) deserialize(his);
            assertArrayEquals(smallArray, read);
        }
    }

    @Test
    public void arrayExceedingLimit_ThrowsInvalidClassException() throws Exception {
        // array larger than ARRAY_LIMIT should be rejected by the filter
        int[] largeArray = new int[HardenedObjectInputStream.ARRAY_LIMIT + 1];
        byte[] data = serialize(largeArray);

        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), new String[0])) {
            try {
                deserialize(his);
                fail("Expected InvalidClassException due to array size limit");
            } catch (InvalidClassException | StreamCorruptedException e) {
                // JDK may wrap the filter violation in StreamCorruptedException;
                // both indicate the filter blocked the deserialization.
                // Accept either.
            }
        }
    }

    /* ------------------------------------------------------------------- */
    /*  Edge case: depth limit (DEPTH_LIMIT = 16)                             */
    /* ------------------------------------------------------------------- */

    @Test
    public void nestedObjectWithinDepthLimit_IsDeserialized() throws Exception {
        // create a nesting of depth 10 (below the limit of 16)
        Object current = "leaf";
        for (int i = 0; i < 10; i++) {
            List<Object> wrapper = new ArrayList<>();
            wrapper.add(current);
            current = wrapper;
        }
        byte[] data = serialize(current);

        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), new String[0])) {
            Object read = deserialize(his);
            assertNotNull(read);
        }
    }

    @Test
    public void nestedObjectExceedingDepthLimit_ThrowsInvalidClassException() throws Exception {
        // create nesting depth 20 (> DEPTH_LIMIT)
        Object current = "leaf";
        for (int i = 0; i < 20; i++) {
            List<Object> wrapper = new ArrayList<>();
            wrapper.add(current);
            current = wrapper;
        }
        byte[] data = serialize(current);

        try (TestableHardenedObjectInputStream his = new TestableHardenedObjectInputStream(
                new ByteArrayInputStream(data), new String[0])) {
            try {
                deserialize(his);
                fail("Expected exception because object graph depth exceeds limit");
            } catch (InvalidClassException | StreamCorruptedException e) {
                // Filter violation manifests as one of these exceptions.
            }
        }
    }
}
