package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * Comprehensive JUnit4 test suite for {@link MockInitialContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful construction of the context.</li>
 *   <li>Lookup behavior for {@code null}, unknown and known names.</li>
 *   <li>Interaction with the public {@code map} field (add, overwrite, store {@code null} values).</li>
 *   <li>Isolation between multiple instances.</li>
 * </ul>
 */
public class MockInitialContextTest {

    /**
     * Verify that the constructor does not throw and returns a non‑null instance.
     */
    @Test
    public void testConstructorCreatesInstance() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context should be instantiated", ctx);
    }

    /**
     * {@code lookup(null)} must return {@code null} (guard clause in the implementation).
     */
    @Test
    public void testLookupNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNull("lookup(null) should return null", ctx.lookup(null));
    }

    /**
     * Looking up a name that has never been put into the map must return {@code null}.
     */
    @Test
    public void testLookupUnknownNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNull("lookup of unknown name should return null", ctx.lookup("unknown"));
    }

    /**
     * After inserting an entry into the public {@code map}, {@code lookup} must return the same object.
     */
    @Test
    public void testLookupExistingNameReturnsObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "myKey";
        String value = "myValue";
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertSame("lookup should return the exact object stored in the map", value, result);
    }

    /**
     * The map may hold {@code null} values. The lookup should return {@code null}
     * but the map must still contain the key.
     */
    @Test
    public void testLookupKeyWithNullValue() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "nullValueKey";
        ctx.map.put(key, null);

        assertTrue("Map should contain the key even if the value is null", ctx.map.containsKey(key));
        assertNull("lookup should return null for a key whose value is null", ctx.lookup(key));
    }

    /**
     * Modifying the public {@code map} after the context has been created must be reflected
     * immediately in subsequent {@code lookup} calls.
     */
    @Test
    public void testMapIsLiveReference() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        // Initially the map is empty.
        assertTrue("Map should be empty initially", ctx.map.isEmpty());

        // Add an entry.
        ctx.map.put("first", "1");
        assertEquals("1", ctx.lookup("first"));

        // Overwrite the same entry.
        ctx.map.put("first", "one");
        assertEquals("one", ctx.lookup("first"));
    }

    /**
     * Each {@link MockInitialContext} instance must maintain its own independent map.
     */
    @Test
    public void testMultipleInstancesAreIndependent() throws NamingException {
        MockInitialContext ctx1 = new MockInitialContext();
        MockInitialContext ctx2 = new MockInitialContext();

        ctx1.map.put("sharedKey", "valueFromCtx1");
        ctx2.map.put("sharedKey", "valueFromCtx2");

        assertEquals("valueFromCtx1", ctx1.lookup("sharedKey"));
        assertEquals("valueFromCtx2", ctx2.lookup("sharedKey"));
    }

    /**
     * Verify that the map can store heterogeneous object types and that lookup returns them unchanged.
     */
    @Test
    public void testLookupVariousObjectTypes() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        Integer intKey = 42;
        String strKey = "stringKey";
        java.util.Date dateKey = new java.util.Date();

        ctx.map.put("int", intKey);
        ctx.map.put("string", strKey);
        ctx.map.put("date", dateKey);

        assertEquals(intKey, ctx.lookup("int"));
        assertEquals(strKey, ctx.lookup("string"));
        assertEquals(dateKey, ctx.lookup("date"));
    }
}
