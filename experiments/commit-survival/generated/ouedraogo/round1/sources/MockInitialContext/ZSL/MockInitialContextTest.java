package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.naming.NamingException;

/**
 * Unit tests for {@link MockInitialContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful construction of the context.</li>
 *   <li>Behaviour of {@code lookup(String)} for {@code null}, unknown and known names.</li>
 *   <li>Interaction with the public {@code map} field (adding, updating and removing entries).</li>
 *   <li>Ensuring that the object returned by {@code lookup} is the exact reference stored in the map.</li>
 * </ul>
 */
public class MockInitialContextTest {

    /**
     * Verify that the constructor does not throw and that the internal map is
     * instantiated (i.e., not {@code null}) and empty.
     */
    @Test
    public void testConstructorInitialState() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance should not be null", ctx);
        assertNotNull("Internal map should be instantiated", ctx.map);
        assertTrue("Map should be empty after construction", ctx.map.isEmpty());
    }

    /**
     * {@code lookup(null)} is defined to return {@code null}.
     */
    @Test
    public void testLookupWithNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("lookup(null) should return null", result);
    }

    /**
     * Looking up a name that has not been bound returns {@code null}.
     */
    @Test
    public void testLookupWithUnknownNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup("non.existent.Name");
        assertNull("lookup for an unknown name should return null", result);
    }

    /**
     * When a name is bound in the public map, {@code lookup} must return the
     * exact object that was stored.
     */
    @Test
    public void testLookupReturnsStoredObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "my.service";
        String expected = "serviceInstance";

        // Bind the object in the map
        ctx.map.put(key, expected);

        Object actual = ctx.lookup(key);
        assertSame("lookup should return the exact object stored in the map", expected, actual);
    }

    /**
     * Updating the map after a successful lookup should be reflected in subsequent
     * lookups.
     */
    @Test
    public void testLookupReflectsMapUpdates() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "dynamic.resource";

        // Initially no entry
        assertNull(ctx.lookup(key));

        // Add entry
        String first = "firstValue";
        ctx.map.put(key, first);
        assertEquals(first, ctx.lookup(key));

        // Replace entry
        String second = "secondValue";
        ctx.map.put(key, second);
        assertEquals(second, ctx.lookup(key));

        // Remove entry
        ctx.map.remove(key);
        assertNull(ctx.lookup(key));
    }

    /**
     * The map may store {@code null} values; {@code lookup} should return {@code null}
     * for such entries, distinguishing them from an absent key.
     */
    @Test
    public void testLookupWhenMapContainsNullValue() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "null.value.key";

        // Put a null value explicitly
        ctx.map.put(key, null);

        // The map now contains the key, but the value is null.
        assertTrue("Map should contain the key even if the value is null", ctx.map.containsKey(key));
        assertNull("lookup should return null for a key whose mapped value is null", ctx.lookup(key));
    }

    /**
     * Verify that multiple independent instances maintain separate maps.
     */
    @Test
    public void testMultipleInstancesIsolation() throws NamingException {
        MockInitialContext ctx1 = new MockInitialContext();
        MockInitialContext ctx2 = new MockInitialContext();

        ctx1.map.put("sharedKey", "valueFromCtx1");
        ctx2.map.put("sharedKey", "valueFromCtx2");

        assertEquals("valueFromCtx1", ctx1.lookup("sharedKey"));
        assertEquals("valueFromCtx2", ctx2.lookup("sharedKey"));
        assertNotEquals("Instances must not share the same map instance",
                ctx1.map, ctx2.map);
    }

    /**
     * Ensure that the map field is a mutable {@link java.util.HashMap}
     * (i.e., it supports put/remove operations without throwing).
     */
    @Test
    public void testMapIsMutableHashMap() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        // The concrete class should be HashMap (as per source)
        assertThat("map should be an instance of HashMap",
                ctx.map, instanceOf(java.util.HashMap.class));

        // Perform typical mutable operations
        ctx.map.put("a", 1);
        ctx.map.put("b", 2);
        assertEquals(Integer.valueOf(1), ctx.map.get("a"));
        assertEquals(Integer.valueOf(2), ctx.map.get("b"));

        ctx.map.remove("a");
        assertFalse("Key 'a' should have been removed", ctx.map.containsKey("a"));
    }
}
