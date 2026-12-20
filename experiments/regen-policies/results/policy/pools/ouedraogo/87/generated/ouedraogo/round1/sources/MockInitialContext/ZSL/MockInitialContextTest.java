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
 *   <li>Successful construction of the mock context.</li>
 *   <li>Behaviour of {@code lookup(String)} for {@code null}, known, unknown and {@code null} values.</li>
 *   <li>Direct manipulation of the public {@code map} field and its effect on {@code lookup}.</li>
 * </ul>
 */
public class MockInitialContextTest {

    /**
     * Verify that the constructor does not throw a {@link javax.naming.NamingException}
     * and returns a non‑null instance.
     */
    @Test
    public void testConstructorCreatesInstance() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("MockInitialContext instance should not be null", ctx);
    }

    /**
     * {@code lookup(null)} must return {@code null} according to the implementation.
     */
    @Test
    public void testLookupWithNullNameReturnsNull() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("lookup(null) should return null", result);
    }

    /**
     * When a name is present in the internal map, {@code lookup(name)} must return the associated value.
     */
    @Test
    public void testLookupReturnsStoredObject() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        String key = "my/service";
        String value = "service-instance";

        // Directly put a value into the public map
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertEquals("lookup should return the object stored under the given name", value, result);
    }

    /**
     * Looking up a name that has not been stored must yield {@code null}.
     */
    @Test
    public void testLookupUnknownNameReturnsNull() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        String unknownKey = "nonexistent";

        Object result = ctx.lookup(unknownKey);
        assertNull("lookup of an unknown name should return null", result);
    }

    /**
     * The public {@code map} field is mutable; changes to it must be reflected by subsequent lookups.
     * This test adds, updates, and removes entries and verifies the lookup behaviour at each step.
     */
    @Test
    public void testMapMutabilityAffectsLookup() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        String key = "resource";
        String firstValue = "first";
        String secondValue = "second";

        // Initially absent
        assertNull("Initially, lookup should return null", ctx.lookup(key));

        // Add entry
        ctx.map.put(key, firstValue);
        assertEquals("After adding, lookup should return first value", firstValue, ctx.lookup(key));

        // Update entry
        ctx.map.put(key, secondValue);
        assertEquals("After updating, lookup should return second value", secondValue, ctx.lookup(key));

        // Store a null value explicitly
        ctx.map.put(key, null);
        assertNull("Explicitly storing null should make lookup return null", ctx.lookup(key));

        // Remove entry
        ctx.map.remove(key);
        assertNull("After removal, lookup should return null again", ctx.lookup(key));
    }

    /**
     * Verify that storing {@code null} as a value works the same as an absent entry
     * (both result in {@code null} from {@code lookup}).
     */
    @Test
    public void testLookupWithExplicitNullValue() throws Exception {
        MockInitialContext ctx = new MockInitialContext();
        String key = "nullValueKey";
        ctx.map.put(key, null);

        Object result = ctx.lookup(key);
        assertNull("lookup of a key mapped to null should return null", result);
    }
}
