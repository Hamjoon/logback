package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * JUnit 4 test suite for {@link MockInitialContext}.
 * <p>
 * The test class covers:
 * <ul>
 *   <li>Public constructor</li>
 *   <li>Public {@code lookup(String)}</li>
 *   <li>Public field {@code map}</li>
 *   <li>Edge‑case handling (null name, unknown name, empty name, special characters)</li>
 *   <li>Behaviour when the underlying map contains null keys/values</li>
 * </ul>
 */
public class MockInitialContextTest {

    /*** 1. Public members extracted from MockInitialContext ***/
    // Constructor:
    // public MockInitialContext() throws NamingException
    //
    // Method:
    // public Object lookup(String name) throws NamingException
    //
    // Field:
    // public Map<String, Object> map

    /*** 2. Basic functionality tests ***/

    @Test
    public void testConstructorDoesNotThrow() throws NamingException {
        // Simple instantiation – should not throw NamingException
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance should not be null", ctx);
        assertNotNull("Internal map should be initialised", ctx.map);
        assertTrue("Map should be empty after construction", ctx.map.isEmpty());
    }

    @Test
    public void testLookupReturnsNullForMissingName() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup("non.existent.name");
        assertNull("Lookup of a name that was never put should return null", result);
    }

    @Test
    public void testLookupReturnsStoredObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "my.service";
        String value = "serviceInstance";
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertEquals("Lookup should return the exact object stored in the map", value, result);
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test
    public void testLookupWithNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        // Even if the map contains a null key, the method returns null because it checks name == null first
        ctx.map.put(null, "shouldBeIgnored");
        Object result = ctx.lookup(null);
        assertNull("lookup(null) must return null according to implementation", result);
    }

    @Test
    public void testLookupWithEmptyStringName() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "";
        String value = "emptyKeyValue";
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertEquals("Lookup with empty string key should behave like any other key", value, result);
    }

    @Test
    public void testLookupWithSpecialCharactersInName() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "a/b\\c@#%$^&*()_+|~`";
        Integer value = 42;
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertEquals("Lookup should correctly handle keys with special characters", value, result);
    }

    @Test
    public void testMapAllowsNullValue() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "keyWithNullValue";
        ctx.map.put(key, null);

        Object result = ctx.lookup(key);
        assertNull("Lookup should return null when the associated value in the map is null", result);
    }

    @Test
    public void testMapAllowsNullKeyButLookupIgnoresIt() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        // Insert a null key directly into the map
        ctx.map.put(null, "nullKeyValue");

        // lookup(null) is defined to return null before accessing the map
        Object result = ctx.lookup(null);
        assertNull("lookup(null) must return null even if map contains a null key", result);
    }

    @Test
    public void testMultipleEntriesDoNotInterfere() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("first", "value1");
        ctx.map.put("second", "value2");
        ctx.map.put("third", "value3");

        assertEquals("value1", ctx.lookup("first"));
        assertEquals("value2", ctx.lookup("second"));
        assertEquals("value3", ctx.lookup("third"));
    }

    @Test
    public void testLookupAfterRemovingEntryReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "tempKey";
        ctx.map.put(key, "tempValue");

        // Ensure it is there first
        assertEquals("tempValue", ctx.lookup(key));

        // Remove and test again
        ctx.map.remove(key);
        assertNull("Lookup after removal should return null", ctx.lookup(key));
    }

    @Test
    public void testLookupIsCaseSensitive() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("CaseSensitive", "upper");
        ctx.map.put("casesensitive", "lower");

        assertEquals("upper", ctx.lookup("CaseSensitive"));
        assertEquals("lower", ctx.lookup("casesensitive"));
        assertNull("Different case should not match existing keys", ctx.lookup("CASESENSITIVE"));
    }
}
