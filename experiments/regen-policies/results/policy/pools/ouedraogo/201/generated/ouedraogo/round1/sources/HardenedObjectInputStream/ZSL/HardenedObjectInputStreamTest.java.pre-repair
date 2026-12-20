package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /**
     * Simple serializable class used for testing user‑defined types.
     */
    public static class TestBean implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String message;
        private final int id;

        public TestBean(String message, int id) {
            this.message = message;
            this.id = id;
        }

        public String getMessage() {
            return message;
        }

        public int getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TestBean)) return false;
            TestBean that = (TestBean) o;
            return id == that.id && Objects.equals(message, that.message);
        }

        @Override
        public int hashCode() {
            return Objects.hash(message, id);
        }
    }

    /**
     * Helper that serialises the supplied object into a byte array.
     */
    private byte[] serialize(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(obj);
        oos.flush();
        return baos.toByteArray();
    }

    /**
     * Helper that creates a HardenedObjectInputStream around the given
     * byte array and whitelist specification.
     */
    private HardenedObjectInputStream createHardenedStream(byte[] data, String[] whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    private HardenedObjectInputStream createHardenedStream(byte[] data, List<String> whitelist) throws IOException {
        return new HardenedObjectInputStream(new ByteArrayInputStream(data), whitelist);
    }

    @Test
    public void testConstructorAcceptsNullWhitelist() throws Exception {
        // Serialise a java.lang.String – always allowed.
        byte[] data = serialize("hello world");

        // Pass null whitelist; should not throw and should deserialize correctly.
        HardenedObjectInputStream his = createHardenedStream(data, (String[]) null);
        Object obj = his.readObject();

        assertTrue(obj instanceof String);
        assertEquals("hello world", obj);
    }

    @Test
    public void testWhitelistArrayAllowsWhitelistedClass() throws Exception {
        TestBean bean = new TestBean("test", 42);
        byte[] data = serialize(bean);

        String[] whitelist = new String[] { TestBean.class.getName() };
        HardenedObjectInputStream his = createHardenedStream(data, whitelist);
        Object obj = his.readObject();

        assertTrue(obj instanceof TestBean);
        assertEquals(bean, obj);
    }

    @Test
    public void testWhitelistListAllowsWhitelistedClass() throws Exception {
        TestBean bean = new TestBean("list", 7);
        byte[] data = serialize(bean);

        List<String> whitelist = Collections.singletonList(TestBean.class.getName());
        HardenedObjectInputStream his = createHardenedStream(data, whitelist);
        Object obj = his.readObject();

        assertTrue(obj instanceof TestBean);
        assertEquals(bean, obj);
    }

    @Test
    public void testJavaUtilClassIsAllowedWithoutWhitelist() throws Exception {
        // java.util.ArrayList is in a whitelisted package.
        List<String> original = Arrays.asList("a", "b", "c");
        byte[] data = serialize(original);

        // Empty whitelist – should still allow java.util classes.
        HardenedObjectInputStream his = createHardenedStream(data, new String[0]);
        Object obj = his.readObject();

        assertTrue(obj instanceof ArrayList);
        @SuppressWarnings("unchecked")
        List<String> deserialized = (List<String>) obj;
        assertEquals(original, deserialized);
    }

    @Test
    public void testUnauthorizedDeserializationThrowsInvalidClassException() throws Exception {
        TestBean bean = new TestBean("unauth", 99);
        byte[] data = serialize(bean);

        // Empty whitelist – TestBean is not in java.* or java.util.*.
        HardenedObjectInputStream his = createHardenedStream(data, new String[0]);

        try {
            his.readObject();
            fail("Expected InvalidClassException was not thrown");
        } catch (InvalidClassException e) {
            // Verify that the exception message contains the class name.
            assertTrue(e.getMessage().contains(TestBean.class.getName()));
        }
    }

    @Test
    public void testAddToWhitelistAfterConstruction() throws Exception {
        TestBean bean = new TestBean("dynamic", 123);
        byte[] data = serialize(bean);

        // Start with an empty whitelist.
        HardenedObjectInputStream his = createHardenedStream(data, new String[0]);

        // Dynamically add the class to the whitelist.
        his.addToWhitelist(Collections.singletonList(TestBean.class.getName()));

        Object obj = his.readObject();

        assertTrue(obj instanceof TestBean);
        assertEquals(bean, obj);
    }

    @Test
    public void testMultipleWhitelistedClasses() throws Exception {
        // Two different user classes
        class First implements Serializable {
            private static final long serialVersionUID = 1L;
            final int a = 1;
        }
        class Second implements Serializable {
            private static final long serialVersionUID = 1L;
            final String s = "second";
        }

        First f = new First();
        Second s = new Second();

        byte[] dataFirst = serialize(f);
        byte[] dataSecond = serialize(s);

        String[] whitelist = new String[] { First.class.getName(), Second.class.getName() };
        HardenedObjectInputStream his1 = createHardenedStream(dataFirst, whitelist);
        HardenedObjectInputStream his2 = createHardenedStream(dataSecond, whitelist);

        assertTrue(his1.readObject() instanceof First);
        assertTrue(his2.readObject() instanceof Second);
    }

    @Test
    public void testDepthAndArrayLimitsDoNotInterfereWithAllowedClasses() throws Exception {
        // Create a large array (but below the ARRAY_LIMIT of 10000) of allowed type.
        int size = 5000;
        String[] largeArray = new String[size];
        for (int i = 0; i < size; i++) {
            largeArray[i] = "elem-" + i;
        }
        byte[] data = serialize(largeArray);

        // No whitelist needed because java.lang.String[] is in java.lang package.
        HardenedObjectInputStream his = createHardenedStream(data, new String[0]);
        Object obj = his.readObject();

        assertTrue(obj instanceof String[]);
        assertArrayEquals(largeArray, (String[]) obj);
    }
}
