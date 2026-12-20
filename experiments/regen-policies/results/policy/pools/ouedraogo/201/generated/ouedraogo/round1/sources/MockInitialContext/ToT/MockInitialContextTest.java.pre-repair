package ch.qos.logback.core.testUtil;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.naming.NamingException;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContext}.
 *
 * The suite covers:
 * <ul>
 *   <li>Construction of the context (ensuring no exception and an empty map).</li>
 *   <li>Typical lookup scenarios (value present, value absent).</li>
 *   <li>Edge‑case lookups (null name, empty string, whitespace).</li>
 *   <li>Behaviour of the public {@code map} field (mutability and visibility).</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests exercise the real
 * implementation exactly as required.
 */
public class MockInitialContextTest {

    private MockInitialContext ctx;

    @Before
    public void setUp() throws NamingException {
        ctx = new MockInitialContext();
    }

    /**
     * Verify that the constructor creates a non‑null instance and that the
     * internal map starts out empty.
     */
    @Test
    public void testConstructorCreatesEmptyContext() {
        assertNotNull("Context should be instantiated", ctx);
        assertNotNull("Internal map should be instantiated", ctx.map);
        assertTrue("Map should be empty after construction", ctx.map.isEmpty());
    }

    /**
     * Lookup with a {@code null} name must return {@code null} (as per the
     * implementation contract).
     */
    @Test
    public void testLookupReturnsNullWhenNameIsNull() throws NamingException {
        Object result = ctx.lookup(null);
        assertNull("lookup(null) should return null", result);
    }

    /**
     * Lookup for a name that has never been bound should return {@code null}.
     */
    @Test
    public void testLookupReturnsNullWhenNameNotBound() throws NamingException {
        Object result = ctx.lookup("unboundName");
        assertNull("lookup of an unknown name should return null", result);
    }

    /**
     * Lookup for an empty string – treated like any other key – should return
     * the associated value if one was put into the map.
     */
    @Test
    public void testLookupEmptyStringKey() throws NamingException {
        String key = "";
        String value = "emptyKeyValue";
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertEquals("lookup of empty string key should return the stored value", value, result);
    }

    /**
     * Lookup for a name that has been bound returns the exact object stored
     * in the map.
     */
    @Test
    public void testLookupReturnsBoundValue() throws NamingException {
        String key = "myService";
        Integer value = 42;
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertSame("lookup should return the same instance that was put into the map", value, result);
    }

    /**
     * Verify that modifications to the public {@code map} after the context
     * has been created are reflected in subsequent lookups.
     */
    @Test
    public void testMapMutabilityAffectsLookup() throws NamingException {
        String key = "dynamicKey";
        String firstValue = "first";
        String secondValue = "second";

        // First binding
        ctx.map.put(key, firstValue);
        assertEquals(firstValue, ctx.lookup(key));

        // Change the binding
        ctx.map.put(key, secondValue);
        assertEquals(secondValue, ctx.lookup(key));
    }

    /**
     * Lookup with a name consisting only of whitespace should behave like any
     * other ordinary key.
     */
    @Test
    public void testLookupWhitespaceKey() throws NamingException {
        String key = "   ";
        String value = "whitespaceKeyValue";
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertEquals("lookup with whitespace key should return the stored value", value, result);
    }

    /**
     * Ensure that a {@link NamingException} thrown by the superclass constructor
     * is propagated correctly. This test simply verifies that constructing the
     * context does not unexpectedly throw; any exception would cause the test
     * to fail.
     */
    @Test
    public void testConstructorDoesNotThrowNamingException() {
        try {
            MockInitialContext newCtx = new MockInitialContext();
            assertNotNull(newCtx);
        } catch (NamingException e) {
            fail("Constructor should not throw NamingException: " + e.getMessage());
        }
    }
}
