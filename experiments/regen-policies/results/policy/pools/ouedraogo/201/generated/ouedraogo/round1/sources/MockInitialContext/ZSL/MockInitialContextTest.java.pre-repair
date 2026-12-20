package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link MockInitialContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful construction of the context.</li>
 *   <li>Behaviour of {@code lookup} when the name argument is {@code null}.</li>
 *   <li>Behaviour of {@code lookup} when the requested name is not present in the internal map.</li>
 *   <li>Successful retrieval of objects that have been placed into the public {@code map} field.</li>
 *   <li>Handling of an empty string as a lookup key.</li>
 * </ul>
 */
public class MockInitialContextTest {

    /**
     * Verifies that the constructor does not throw and that the internal map is initially empty.
     */
    @Test
    public void testConstructorCreatesInstance() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance should not be null", ctx);
        // The map field should be a non‑null, empty HashMap.
        assertNotNull("Internal map must be instantiated", ctx.map);
        assertTrue("Internal map should be empty after construction", ctx.map.isEmpty());
    }

    /**
     * {@code lookup(null)} must return {@code null} (the contract of the mock implementation).
     */
    @Test
    public void testLookupReturnsNullForNullName() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("lookup(null) should return null", result);
    }

    /**
     * When a name is not present in the map, {@code lookup} should return {@code null}.
     */
    @Test
    public void testLookupReturnsNullWhenNameNotFound() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        // Ensure the map does not contain the key "missing"
        assertFalse("Pre‑condition: map must not contain the key", ctx.map.containsKey("missing"));
        Object result = ctx.lookup("missing");
        assertNull("lookup of an unknown name should return null", result);
    }

    /**
     * Verify that an object placed into the public {@code map} field can be retrieved via {@code lookup}.
     */
    @Test
    public void testLookupReturnsValueWhenPresent() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        String key = "myService";
        String expected = "serviceInstance";

        // Put a value into the map directly (the field is public)
        ctx.map.put(key, expected);

        Object result = ctx.lookup(key);
        assertNotNull("lookup should return a non‑null value for an existing key", result);
        assertSame("lookup should return the exact object stored in the map", expected, result);
    }

    /**
     * The implementation uses {@code Map#get} directly, so an empty string is a valid key.
     */
    @Test
    public void testLookupWithEmptyStringKey() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        String emptyKey = "";
        Integer expected = 42;

        ctx.map.put(emptyKey, expected);

        Object result = ctx.lookup(emptyKey);
        assertEquals("lookup with empty string key should return the associated value", expected, result);
    }

    /**
     * Demonstrates that modifications to the map after construction are reflected
     * immediately by subsequent {@code lookup} calls.
     */
    @Test
    public void testDynamicMapModificationIsVisible() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        String key = "dynamicKey";

        // Initially the key is absent.
        assertNull("Before insertion, lookup should return null", ctx.lookup(key));

        // Add the entry.
        ctx.map.put(key, "firstValue");
        assertEquals("After first insertion, lookup must return the first value", "firstValue", ctx.lookup(key));

        // Change the entry.
        ctx.map.put(key, "secondValue");
        assertEquals("After updating the entry, lookup must return the new value", "secondValue", ctx.lookup(key));
    }

    /**
     * Ensure that the internal map is indeed a {@link java.util.HashMap} (as declared in the source).
     */
    @Test
    public void testMapIsHashMapInstance() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        assertThat("The map field should be an instance of HashMap",
                ctx.map, Matchers.instanceOf(java.util.HashMap.class));
    }
}
