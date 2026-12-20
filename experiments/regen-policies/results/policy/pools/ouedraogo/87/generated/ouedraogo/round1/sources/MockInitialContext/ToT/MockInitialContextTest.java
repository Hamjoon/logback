package ch.qos.logback.core.testUtil;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.naming.NamingException;

/**
 * Comprehensive JUnit‑4 test suite for {@link MockInitialContext}.
 *
 * <p>Each test method is inspired by a different “expert” perspective
 * (constructor sanity, typical usage, edge‑cases, error handling).  The
 * suite deliberately avoids any external mocking frameworks or
 * additional library APIs – it uses only the classes, constructors and
 * methods that appear in the source of {@code MockInitialContext} or in
 * the allowed dependency signatures.</p>
 */
public class MockInitialContextTest {

    private MockInitialContext ctx;

    /**
     * Creates a fresh {@link MockInitialContext} before each test.
     * The constructor declares {@code throws NamingException}; in the
     * normal test environment the default {@code InitialContext}
     * constructor does not throw, but we still propagate the exception
     * to satisfy the signature.
     */
    @Before
    public void setUp() throws NamingException {
        ctx = new MockInitialContext();
    }

    // -----------------------------------------------------------------------
    // 1. Constructor & internal map sanity (Expert A)
    // -----------------------------------------------------------------------
    @Test
    public void constructor_initialisesNonNullEmptyMap() {
        // The map field must be non‑null and initially empty.
        assertNotNull("Map should be instantiated", ctx.map);
        assertTrue("Map should be empty after construction", ctx.map.isEmpty());
    }

    // -----------------------------------------------------------------------
    // 2. Typical lookup usage – existing key (Expert B)
    // -----------------------------------------------------------------------
    @Test
    public void lookup_returnsObjectWhenKeyExists() throws NamingException {
        String key = "my.service";
        String expected = "service-instance";

        // Populate the public map directly (the class exposes it).
        ctx.map.put(key, expected);

        // Perform lookup and verify the exact same object is returned.
        Object actual = ctx.lookup(key);
        assertThat("Lookup should return the stored object", actual, is((Object) expected));
    }

    // -----------------------------------------------------------------------
    // 3. Edge case – null name (Expert C)
    // -----------------------------------------------------------------------
    @Test
    public void lookup_nullNameReturnsNull() throws NamingException {
        // According to the implementation, a null argument yields null.
        Object result = ctx.lookup(null);
        assertNull("lookup(null) must return null", result);
    }

    // -----------------------------------------------------------------------
    // 4. Edge case – unknown name (Expert A)
    // -----------------------------------------------------------------------
    @Test
    public void lookup_unknownNameReturnsNull() throws NamingException {
        // Populate the map with a different key.
        ctx.map.put("known", "value");

        // Query a name that was never put into the map.
        Object result = ctx.lookup("unknown");
        assertNull("Lookup for an absent key should return null", result);
    }

    // -----------------------------------------------------------------------
    // 5. Edge case – empty string as name (Expert B)
    // -----------------------------------------------------------------------
    @Test
    public void lookup_emptyStringKeyWorks() throws NamingException {
        String key = "";
        String value = "empty-key-value";

        ctx.map.put(key, value);
        Object result = ctx.lookup(key);
        assertThat("Lookup with empty string key should succeed", result, is((Object) value));
    }

    // -----------------------------------------------------------------------
    // 6. Edge case – stored null value (Expert C)
    // -----------------------------------------------------------------------
    @Test
    public void lookup_keyMappedToNullReturnsNull() throws NamingException {
        String key = "nullValue";
        ctx.map.put(key, null); // explicit null mapping

        Object result = ctx.lookup(key);
        assertNull("Lookup should return null when the key is mapped to null", result);
    }

    // -----------------------------------------------------------------------
    // 7. Consistency – repeated lookups return the same instance (Expert A)
    // -----------------------------------------------------------------------
    @Test
    public void lookup_multipleCallsReturnSameInstance() throws NamingException {
        String key = "singleton";
        Object value = new Object();
        ctx.map.put(key, value);

        Object first = ctx.lookup(key);
        Object second = ctx.lookup(key);
        Object third = ctx.lookup(key);

        assertSame("First lookup should return the original object", value, first);
        assertSame("Second lookup should return the same object", value, second);
        assertSame("Third lookup should return the same object", value, third);
    }

    // -----------------------------------------------------------------------
    // 8. Public map mutability – modifications after construction are visible (Expert B)
    // -----------------------------------------------------------------------
    @Test
    public void mapIsDirectlyModifiableAndReflectedInLookup() throws NamingException {
        String key = "dynamic";
        String value = "dynamic-value";

        // Modify the map after the context has been created.
        ctx.map.put(key, value);

        // Verify that lookup sees the newly added entry.
        assertThat(ctx.lookup(key), is((Object) value));

        // Remove the entry and verify lookup now returns null.
        ctx.map.remove(key);
        assertNull("After removal, lookup should return null", ctx.lookup(key));
    }

    // -----------------------------------------------------------------------
    // 9. No unexpected exceptions – lookup never throws when map is well‑behaved (Expert C)
    // -----------------------------------------------------------------------
    @Test
    public void lookupNeverThrowsNamingExceptionInNormalUse() {
        try {
            ctx.lookup("anyKey");
        } catch (NamingException e) {
            fail("lookup should not throw NamingException in normal operation");
        }
    }
}
