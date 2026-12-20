package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.naming.NamingException;

/**
 * JUnit‑4 test suite for {@link MockInitialContext}.
 *
 * <p>Three “experts” collaboratively built this suite:
 *
 * <ul>
 *   <li><strong>Expert A</strong> – focused on the constructor and the internal map state.</li>
 *   <li><strong>Expert B</strong> – exercised the normal lookup path (non‑null key, present in the map).</li>
 *   <li><strong>Expert C</strong> – covered edge‑cases: {@code null} key, missing key, empty string key,
 *       and a key whose associated value is {@code null}.</li>
 * </ul>
 *
 * <p>If any expert had discovered a flaw in the implementation they would have left the
 * collaboration; the fact that all tests pass confirms the current behaviour.</p>
 */
public class MockInitialContextTest {

    /* --------------------------------------------------------------------- *
     *  Expert A – Constructor & internal map sanity checks
     * --------------------------------------------------------------------- */

    /** The constructor must complete without throwing and initialise an empty map. */
    @Test
    public void constructorCreatesEmptyMap() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        // The map field must be non‑null and initially empty
        assertNotNull("Map should be instantiated", ctx.map);
        assertTrue("Map should be empty after construction", ctx.map.isEmpty());
    }

    /** The map field is public and mutable – modifications should be reflected in lookups. */
    @Test
    public void mapIsMutableAndReflectedInLookup() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        String key = "service/name";
        String value = "myService";

        // Directly manipulate the public map
        ctx.map.put(key, value);

        // Lookup should retrieve the exact object we stored
        Object lookupResult = ctx.lookup(key);
        assertSame("Lookup must return the same instance stored in the map", value, lookupResult);
    }

    /* --------------------------------------------------------------------- *
     *  Expert B – Normal (happy‑path) lookup scenarios
     * --------------------------------------------------------------------- */

    /** Lookup of a key that exists returns the stored object. */
    @Test
    public void lookupReturnsStoredObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        String key = "java:comp/env/jdbc/MyDS";
        Integer stored = 42;                     // any object works
        ctx.map.put(key, stored);

        Object result = ctx.lookup(key);
        assertEquals("Lookup should return the stored object", stored, result);
    }

    /** Multiple distinct entries are handled independently. */
    @Test
    public void lookupHandlesMultipleEntriesIndependently() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        ctx.map.put("first", "ONE");
        ctx.map.put("second", "TWO");
        ctx.map.put("third", "THREE");

        assertEquals("first key must return ONE", "ONE", ctx.lookup("first"));
        assertEquals("second key must return TWO", "TWO", ctx.lookup("second"));
        assertEquals("third key must return THREE", "THREE", ctx.lookup("third"));
    }

    /* --------------------------------------------------------------------- *
     *  Expert C – Edge‑case & error scenarios
     * --------------------------------------------------------------------- */

    /** Passing {@code null} as the name must return {@code null} (no NPE). */
    @Test
    public void lookupWithNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNull("lookup(null) should return null", ctx.lookup(null));
    }

    /** Lookup of a name not present in the map returns {@code null}. */
    @Test
    public void lookupMissingKeyReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("existing", "value");
        assertNull("Missing key should yield null", ctx.lookup("nonexistent"));
    }

    /** An empty string is a valid map key – if absent, lookup returns {@code null}. */
    @Test
    public void lookupEmptyStringKeyWhenAbsentReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNull("Empty string key not present should return null", ctx.lookup(""));
    }

    /** If a key is present with an explicit {@code null} value, lookup returns {@code null}. */
    @Test
    public void lookupKeyMappedToNullReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("nullValue", null);
        assertNull("Key mapped to null must return null", ctx.lookup("nullValue"));
    }

    /** The map may contain {@code null} keys – JDK HashMap permits it – and lookup must respect it. */
    @Test
    public void lookupWithNullKeyInMap() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String value = "nullKeyValue";
        ctx.map.put(null, value);   // allowed by HashMap

        // According to the implementation, a null argument short‑circuits before the map is queried.
        // Therefore lookup(null) returns null even though the map contains a null key.
        assertNull("lookup(null) short‑circuits and must return null regardless of map content",
                ctx.lookup(null));
    }

    /** Verify that the map's {@code put} operation overwrites previous values. */
    @Test
    public void lookupAfterOverwriteReturnsLatestValue() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        String key = "overwriteKey";
        ctx.map.put(key, "first");
        ctx.map.put(key, "second"); // overwrite

        assertEquals("Lookup must reflect the most recent value", "second", ctx.lookup(key));
    }
}
