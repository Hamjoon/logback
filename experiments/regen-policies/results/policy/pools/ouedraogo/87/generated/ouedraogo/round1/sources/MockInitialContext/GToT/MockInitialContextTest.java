package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContext}.
 *
 * The test class covers:
 * <ul>
 *   <li>Discovery of public API (constructor and {@code lookup}).</li>
 *   <li>Basic functional verification of each method.</li>
 *   <li>Edge‑case and error‑scenario validation (null arguments, missing bindings,
 *       special‑character keys, null values, etc.).</li>
 * </ul>
 */
public class MockInitialContextTest {

    /**
     * Verify that the no‑arg constructor creates a usable instance and that the
     * internal {@code map} is initially empty.
     */
    @Test
    public void testConstructorCreatesEmptyContext() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance must not be null", ctx);
        assertTrue("Internal map should be empty after construction", ctx.map.isEmpty());
    }

    /**
     * Basic test: lookup a key that has been put into the map and verify the
     * returned object matches the stored value.
     */
    @Test
    public void testLookupReturnsStoredObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "myBean";
        String value = "myValue";
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertSame("lookup should return the exact object stored in the map", value, result);
    }

    /**
     * Edge case: lookup with a {@code null} name must return {@code null}
     * and must not throw an exception.
     */
    @Test
    public void testLookupWithNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("lookup(null) should return null", result);
    }

    /**
     * Edge case: lookup a name that has never been bound returns {@code null}.
     */
    @Test
    public void testLookupMissingKeyReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup("nonExistentKey");
        assertNull("lookup of an unknown key should return null", result);
    }

    /**
     * Edge case: binding a {@code null} value and retrieving it.
     * The map permits null values, so lookup should return null (the stored value)
     * but the key must still be considered present.
     */
    @Test
    public void testLookupKeyWithNullValue() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "nullValueKey";
        ctx.map.put(key, null);

        // The map contains the key, but the associated value is null.
        assertTrue("Map should contain the key even if the value is null", ctx.map.containsKey(key));
        Object result = ctx.lookup(key);
        assertNull("lookup should return null for a key bound to null", result);
    }

    /**
     * Edge case: use an empty string as a name.
     */
    @Test
    public void testLookupEmptyStringKey() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "";
        String value = "emptyKeyValue";
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertSame("lookup should handle empty string keys", value, result);
    }

    /**
     * Edge case: use a key containing whitespace and special characters.
     */
    @Test
    public void testLookupSpecialCharacterKey() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "  spécial!@# $%^&*()_+|~`";
        Integer value = 42;
        ctx.map.put(key, value);

        Object result = ctx.lookup(key);
        assertEquals("lookup must correctly handle keys with whitespace and special characters",
                     value, result);
    }

    /**
     * Edge case: very long key string (stress test for map handling).
     */
    @Test
    public void testLookupVeryLongKey() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longKey = sb.toString();
        String value = "longKeyValue";
        ctx.map.put(longKey, value);

        Object result = ctx.lookup(longKey);
        assertSame("lookup should work with very long keys", value, result);
    }

    /**
     * Verify that the {@code lookup} method does not unexpectedly throw a
     * {@link NamingException}. The method signature declares it, but the
     * implementation never throws it. This test ensures that the declared
     * exception contract is respected (i.e., no hidden runtime exception).
     */
    @Test
    public void testLookupDoesNotThrowNamingException() {
        try {
            MockInitialContext ctx = new MockInitialContext();
            ctx.lookup("anyKey");
        } catch (NamingException e) {
            fail("lookup should not throw NamingException under normal circumstances");
        }
    }

    /**
     * Verify that the constructor propagates {@link NamingException} from the
     * superclass if it occurs. Since {@link InitialContext}'s no‑arg constructor
     * can throw {@code NamingException}, we simply assert that constructing
     * the mock does not throw when the environment is normal. (No mocking is
     * allowed, so we cannot force the superclass to fail; we just confirm the
     * happy path.)
     */
    @Test
    public void testConstructorDoesNotThrowWhenEnvironmentIsNormal() {
        try {
            new MockInitialContext();
        } catch (NamingException e) {
            fail("Constructor should not throw NamingException in the test environment");
        }
    }
}
