package ch.qos.logback.core.testUtil;

// Required imports
import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * JUnit‑4 test suite for {@link MockInitialContext}.
 *
 * The tests cover:
 * 1. Successful construction of the mock context.
 * 2. Normal lookup behaviour for existing, missing and {@code null} keys.
 * 3. Edge‑case handling when the lookup name itself is {@code null}.
 * 4. Behaviour when the stored value is {@code null}.
 */
public class MockInitialContextTest {

    /**
     * Verify that the constructor does not throw and returns a usable instance.
     */
    @Test
    public void testConstructorCreatesInstance() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance should not be null", ctx);
        // the internal map must be instantiated
        assertNotNull("Internal map should be instantiated", ctx.map);
        assertTrue("Internal map should be initially empty", ctx.map.isEmpty());
    }

    /**
     * Lookup with a {@code null} name must return {@code null}
     * (the implementation checks for null before accessing the map).
     */
    @Test
    public void testLookupWithNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("lookup(null) should return null", result);
    }

    /**
     * Lookup for a name that has never been bound must return {@code null}.
     */
    @Test
    public void testLookupMissingNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup("nonexistent");
        assertNull("lookup of an unknown name should return null", result);
    }

    /**
     * When a name is bound to a non‑null object, lookup must return the same object.
     */
    @Test
    public void testLookupExistingNameReturnsObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "myService";
        String value = "serviceInstance";

        // bind a value via the public map
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertSame("lookup should return the exact object that was put into the map", value, result);
    }

    /**
     * When a name is bound to {@code null}, lookup must still return {@code null}.
     * This distinguishes the “key present with null value” case from “key absent”.
     */
    @Test
    public void testLookupNameBoundToNullReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "nullValueKey";

        // explicitly store a null value
        ctx.map.put(key, null);
        assertTrue("Map must contain the key even if the value is null", ctx.map.containsKey(key));

        Object result = ctx.lookup(key);
        assertNull("lookup should return null for a key whose value is null", result);
    }

    /**
     * Verify that modifications to the internal map after construction are reflected
     * in subsequent lookups (i.e., the map is not a copy).
     */
    @Test
    public void testMapIsLiveAndMutable() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        // initially missing
        assertNull(ctx.lookup("dynamicKey"));

        // add entry later
        ctx.map.put("dynamicKey", 12345);
        assertEquals("lookup should see newly added entries", 12345, ctx.lookup("dynamicKey"));
    }
}
