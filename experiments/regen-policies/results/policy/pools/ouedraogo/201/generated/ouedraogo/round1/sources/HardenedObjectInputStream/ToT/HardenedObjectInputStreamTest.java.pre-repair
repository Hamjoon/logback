package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;

public class HardenedObjectInputStreamTest {

    /* -------------------------------------------------------------
     * Helper classes used in the tests
     * ------------------------------------------------------------- */
    /** simple serialisable class – used to test whitelisting */
    public static class WhiteListed implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String data;

        public WhiteListed(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }
    }

    /** another serialisable class – used to test rejection */
    public static class NotWhiteListed implements Serializable {
        private static final long serialVersionUID = 1L;
        private final int number = 42;
    }

    /* -------------------------------------------------------------
     * Utility methods
     * ------------------------------------------------------------- */

    /** Serialises an object to a byte array */
    private static byte[] toBytes(Object o) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(o);
        }
        return bos.toByteArray();
    }

    /** Deserialises an object using a HardenedObjectInputStream built from the supplied whitelist */
    private static Object fromBytes(byte[] data, String[] whitelist) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bis = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream in = new HardenedObjectInputStream(bis, whitelist)) {
            return in.readObject();
        }
    }

    /** Deserialises an object using a HardenedObjectInputStream built from the supplied whitelist (List version) */
    private static Object fromBytes(byte[] data, List<String> whitelist) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bis = new ByteArrayInputStream(data);
        try (HardenedObjectInputStream in = new HardenedObjectInputStream(bis, whitelist)) {
            return in.readObject();
        }
    }

    /* -------------------------------------------------------------
     * Tests for the constructors + resolveClass behaviour
     * ------------------------------------------------------------- */

    @Test
    public void testStringDeserializationIsAlwaysAllowed() throws Exception {
        String original = "logback";
        byte[] payload = toBytes(original);

        // whitelist is empty – still should succeed because java.lang.String is a core package
        Object result = fromBytes(payload, new String[0]);
        assertEquals(original, result);
    }

    @Test
    public void testWhitelistedClassIsAccepted_UsingArrayConstructor() throws Exception {
        WhiteListed original = new WhiteListed("allowed");
        byte[] payload = toBytes(original);

        // whitelist contains the fully‑qualified name of WhiteListed
        String[] whitelist = new String[] { WhiteListed.class.getName() };
        Object result = fromBytes(payload, whitelist);
        assertTrue(result instanceof WhiteListed);
        assertEquals("allowed", ((WhiteListed) result).getData());
    }

    @Test
    public void testWhitelistedClassIsAccepted_UsingListConstructor() throws Exception {
        WhiteListed original = new WhiteListed("allowed‑list");
        byte[] payload = toBytes(original);

        List<String> whitelist = Collections.singletonList(WhiteListed.class.getName());
        Object result = fromBytes(payload, whitelist);
        assertTrue(result instanceof WhiteListed);
        assertEquals("allowed‑list", ((WhiteListed) result).getData());
    }

    @Test(expected = InvalidClassException.class)
    public void testNotWhitelistedClassIsRejected() throws Exception {
        NotWhiteListed original = new NotWhiteListed();
        byte[] payload = toBytes(original);

        // empty whitelist – class is not in java.lang / java.util → must fail
        fromBytes(payload, new String[0]);
    }

    /* -------------------------------------------------------------
     * Test for the protected addToWhitelist method
     * ------------------------------------------------------------- */

    /** Subclass that exposes the protected addToWhitelist method */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {
        public TestableHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        public void exposeAddToWhitelist(List<String> more) {
            super.addToWhitelist(more);
        }
    }

    @Test
    public void testAddToWhitelistMakesLaterDeserializationPossible() throws Exception {
        NotWhiteListed original = new NotWhiteListed();
        byte[] payload = toBytes(original);

        // start with an empty whitelist – deserialization would fail
        ByteArrayInputStream bis = new ByteArrayInputStream(payload);
        TestableHardenedObjectInputStream in = new TestableHardenedObjectInputStream(bis,
                Collections.emptyList());

        // add the class name dynamically
        in.exposeAddToWhitelist(Collections.singletonList(NotWhiteListed.class.getName()));
        Object result = in.readObject();   // should now succeed
        assertTrue(result instanceof NotWhiteListed);
        in.close();
    }

    /* -------------------------------------------------------------
     * Tests for the ObjectInputFilter limits (initObjectFilter)
     * ------------------------------------------------------------- */

    @Test
    public void testArraySizeLimitIsEnforced() throws Exception {
        // create an int array larger than HardenedObjectInputStream.ARRAY_LIMIT (10000)
        int[] hugeArray = new int[HardenedObjectInputStream.ARRAY_LIMIT + 1];
        byte[] payload = toBytes(hugeArray);

        try {
            fromBytes(payload, new String[0]);
            fail("Expected an IOException because the array exceeds the maxarray limit");
        } catch (IOException e) {
            // The exact exception type depends on the JDK, but the message must mention the limit
            String msg = e.getMessage();
            assertTrue("Exception message should mention maxarray", msg != null && msg.contains("maxarray"));
        }
    }

    /* -------------------------------------------------------------
     * Additional sanity test – depth limit (optional, defensive)
     * ------------------------------------------------------------- */

    @Test
    public void testDepthLimitIsNotExceededForShallowObjects() throws Exception {
        // a simple nested structure well below DEPTH_LIMIT (16)
        List<List<String>> shallow = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            List<String> inner = new ArrayList<>();
            inner.add("value");
            shallow.add(inner);
        }
        byte[] payload = toBytes(shallow);
        // whitelist empty – List is in java.util, therefore allowed
        Object result = fromBytes(payload, new String[0]);
        assertTrue(result instanceof List);
    }
}
