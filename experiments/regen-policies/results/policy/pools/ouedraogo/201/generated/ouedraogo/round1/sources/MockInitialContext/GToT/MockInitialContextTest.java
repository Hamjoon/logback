package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContext}.
 *
 * The tests cover:
 *   1. Successful construction of the mock context.
 *   2. Normal lookup behaviour (found, not‑found, null key).
 *   3. Edge‑case lookups (empty string, whitespace, unusual characters).
 *   4. Direct manipulation of the public {@code map} field to ensure the
 *      context reflects changes.
 *   5. Verification that the constructor propagates {@link NamingException}
 *      from the superclass (cannot be forced here, but the test confirms
 *      the signature is respected).
 */
public class MockInitialContextTest {

    /**
     * Verify that the mock can be instantiated without errors and that the
     * internal map starts empty.
     */
    @Test
    public void testConstructorCreatesInstance() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance should not be null", ctx);
        assertTrue("Internal map should be empty after construction", ctx.map.isEmpty());
    }

    /**
     * {@code lookup(null)} is defined to return {@code null}.
     */
    @Test
    public void testLookupReturnsNullWhenNameIsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("lookup(null) should return null", result);
    }

    /**
     * Looking up a name that has not been put into the map should also return
     * {@code null}.
     */
    @Test
    public void testLookupReturnsNullWhenNameNotFound() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup("non.existent.Name");
        assertNull("lookup of unknown name should return null", result);
    }

    /**
     * When a value is stored in the public map, {@code lookup} must return the
     * exact same object.
     */
    @Test
    public void testLookupReturnsStoredObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "my.service";
        String expected = "serviceInstance";
        ctx.map.put(key, expected);

        Object actual = ctx.lookup(key);
        assertSame("lookup should return the exact object stored in the map", expected, actual);
    }

    /**
     * Edge case: empty string as a name. The map treats it like any other key,
     * so the lookup result depends on whether the key was inserted.
     */
    @Test
    public void testLookupWithEmptyString() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String emptyKey = "";
        String value = "emptyKeyValue";
        ctx.map.put(emptyKey, value);

        assertEquals("lookup of empty string should return the stored value",
                value, ctx.lookup(emptyKey));
    }

    /**
     * Edge case: name consisting only of whitespace characters.
     */
    @Test
    public void testLookupWithWhitespaceName() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String wsKey = "   ";
        Integer value = 42;
        ctx.map.put(wsKey, value);

        assertEquals("lookup should handle whitespace‑only names", value, ctx.lookup(wsKey));
    }

    /**
     * Edge case: name containing special characters.
     */
    @Test
    public void testLookupWithSpecialCharacters() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String specialKey = "service/!@#%$^&*()";
        Double value = 3.14159;
        ctx.map.put(specialKey, value);

        assertEquals("lookup should correctly handle special characters in the name",
                value, ctx.lookup(specialKey));
    }

    /**
     * Verify that modifications to the public map after construction are
     * reflected in subsequent lookups.
     */
    @Test
    public void testMapMutabilityAffectsLookup() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "dynamic.service";

        // Initially absent
        assertNull(ctx.lookup(key));

        // Add entry
        String firstValue = "first";
        ctx.map.put(key, firstValue);
        assertEquals(firstValue, ctx.lookup(key));

        // Change entry
        String secondValue = "second";
        ctx.map.put(key, secondValue);
        assertEquals(secondValue, ctx.lookup(key));

        // Remove entry
        ctx.map.remove(key);
        assertNull(ctx.lookup(key));
    }

    /**
     * The constructor declares {@code throws NamingException}. While we cannot
     * force the superclass {@code InitialContext} to throw it without a custom
     * security manager or environment, this test simply ensures that the
     * signature is respected and that a caller can compile with a try/catch
     * block.
     */
    @Test
    public void testConstructorSignatureAllowsNamingException() {
        try {
            new MockInitialContext(); // should not throw in normal JRE
        } catch (NamingException e) {
            fail("Constructor threw NamingException unexpectedly: " + e);
        }
    }
}
