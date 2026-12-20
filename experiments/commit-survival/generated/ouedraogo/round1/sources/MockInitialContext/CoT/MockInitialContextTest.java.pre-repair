package ch.qos.logback.core.testUtil;

// ---------------------------------------------------------------------------
// 1. Public methods of MockInitialContext (including signatures)
// ---------------------------------------------------------------------------
//  public MockInitialContext() throws NamingException
//  public Object lookup(String name) throws NamingException
// ---------------------------------------------------------------------------

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * JUnit4 test suite for {@link MockInitialContext}.
 *
 * The tests are divided into two logical groups:
 *
 * <ul>
 *   <li><b>Basic functionality tests</b> – verify that the constructor
 *       creates an object without throwing, and that {@code lookup}
 *       returns the expected values for normal inputs.</li>
 *   <li><b>Edge‑case / exception tests</b> – cover null arguments,
 *       missing bindings, and bindings whose value is {@code null}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; the tests work with real
 * instances of {@link MockInitialContext} and the underlying {@code HashMap}
 * exposed as the public field {@code map}.
 */
public class MockInitialContextTest {

    // -----------------------------------------------------------------------
    // 2. Basic test cases
    // -----------------------------------------------------------------------

    /** Verify that the no‑arg constructor creates an instance without throwing. */
    @Test
    public void testConstructorCreatesInstance() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance should not be null", ctx);
        // The internal map should be instantiated and initially empty
        assertTrue("Internal map should be empty after construction", ctx.map.isEmpty());
    }

    /** Verify that a lookup for a name that has been bound returns the exact object. */
    @Test
    public void testLookupReturnsBoundObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "myBean";
        String value = "hello";

        ctx.map.put(key, value); // simulate a JNDI binding
        Object result = ctx.lookup(key);

        assertEquals("Lookup should return the object that was put into the map", value, result);
    }

    /** Verify that lookup for a name that is not present returns {@code null}. */
    @Test
    public void testLookupMissingNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup("nonExistent");
        assertNull("Lookup of an unknown name should return null", result);
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    /** Lookup with a {@code null} name should return {@code null} (no exception). */
    @Test
    public void testLookupNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("Lookup with null name should return null", result);
    }

    /**
     * Verify that a binding whose value is {@code null} is distinguished from
     * a missing binding. Both cases return {@code null}, but we can prove the
     * difference by checking the map directly.
     */
    @Test
    public void testLookupNameBoundToNullReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "nullValue";

        // Explicitly bind the key to a null value
        ctx.map.put(key, null);
        assertTrue("Map must contain the key even though the value is null", ctx.map.containsKey(key));

        Object result = ctx.lookup(key);
        assertNull("Lookup of a name bound to null should return null", result);
    }

    /**
     * Ensure that modifications to the underlying map after the context has
     * been created are reflected in subsequent lookups.
     */
    @Test
    public void testLookupReflectsDynamicMapChanges() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "dynamicKey";

        // Initially missing
        assertNull("Initially, lookup should return null", ctx.lookup(key));

        // Add a binding
        String value1 = "first";
        ctx.map.put(key, value1);
        assertEquals("After adding, lookup should return the new value", value1, ctx.lookup(key));

        // Change the binding
        String value2 = "second";
        ctx.map.put(key, value2);
        assertEquals("After updating, lookup should return the updated value", value2, ctx.lookup(key));

        // Remove the binding
        ctx.map.remove(key);
        assertNull("After removal, lookup should return null again", ctx.lookup(key));
    }

    /**
     * Although {@code lookup} declares {@link NamingException}, the current
     * implementation never throws it. This test confirms that no exception is
     * thrown for a typical call, reinforcing the contract for callers.
     */
    @Test
    public void testLookupDoesNotThrowNamingException() {
        try {
            MockInitialContext ctx = new MockInitialContext();
            ctx.map.put("someKey", "someValue");
            Object result = ctx.lookup("someKey");
            assertEquals("someValue", result);
        } catch (NamingException ex) {
            fail("lookup should not throw NamingException for normal usage");
        }
    }
}
