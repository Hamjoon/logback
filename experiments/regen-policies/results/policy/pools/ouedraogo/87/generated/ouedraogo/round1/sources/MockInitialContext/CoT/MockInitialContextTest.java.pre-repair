package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;
import java.util.HashMap;

/**
 * JUnit 4 test suite for {@link MockInitialContext}.
 *
 * The tests cover:
 * 1. Public constructor behavior.
 * 2. The {@code lookup(String)} method under normal, edge‑case and error‑prone inputs.
 * 3. Visibility and mutability of the public {@code map} field.
 */
public class MockInitialContextTest {

    /* -------------------------------------------------
     *  Public methods extracted from MockInitialContext
     * -------------------------------------------------
     * 1) public MockInitialContext() throws NamingException
     * 2) public Object lookup(String name) throws NamingException
     * ------------------------------------------------- */

    /*** Basic constructor test ***/
    @Test
    public void testConstructorCreatesInstance() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Constructor should return a non‑null instance", ctx);
        // The map field is public and should be initialised empty.
        assertTrue("Map should be empty after construction", ctx.map.isEmpty());
    }

    /*** lookup – null name returns null ***/
    @Test
    public void testLookupWithNullNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        Object result = ctx.lookup(null);
        assertNull("lookup(null) must return null", result);
    }

    /*** lookup – returns stored object ***/
    @Test
    public void testLookupReturnsStoredObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "myBean";
        String expected = "helloWorld";
        ctx.map.put(key, expected);

        Object actual = ctx.lookup(key);
        assertEquals("lookup should return the object that was put into the map", expected, actual);
    }

    /*** lookup – unknown name returns null ***/
    @Test
    public void testLookupUnknownNameReturnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("existing", "value");
        assertNull("lookup of a name not present in the map must return null", ctx.lookup("nonExisting"));
    }

    /*** Edge case – empty string as key ***/
    @Test
    public void testLookupEmptyStringKey() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "";
        String expected = "emptyKeyValue";
        ctx.map.put(key, expected);

        assertEquals("lookup should handle empty string keys", expected, ctx.lookup(key));
    }

    /*** Edge case – whitespace key ***/
    @Test
    public void testLookupWhitespaceKey() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "   ";
        String expected = "whitespaceValue";
        ctx.map.put(key, expected);

        assertEquals("lookup should handle keys that consist of whitespace", expected, ctx.lookup(key));
    }

    /*** Edge case – map contains a null value ***/
    @Test
    public void testLookupKeyWithNullValue() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String key = "nullValueKey";
        ctx.map.put(key, null);

        assertNull("lookup should return null when the stored value is null", ctx.lookup(key));
    }

    /*** Public map field mutability ***/
    @Test
    public void testPublicMapFieldIsMutable() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        // Replace the original map with a new instance
        ctx.map = new HashMap<>();
        ctx.map.put("newKey", "newValue");

        assertEquals("After reassigning the public map, lookup must reflect the new content",
                "newValue", ctx.lookup("newKey"));
    }

    /*** No exception is thrown for any legal argument ***/
    @Test
    public void testLookupNeverThrowsNamingException() {
        try {
            MockInitialContext ctx = new MockInitialContext();
            // Normal case
            ctx.lookup("anyName");
            // Null name – already verified to return null
            ctx.lookup(null);
            // Large number of entries – just to exercise the method
            for (int i = 0; i < 1000; i++) {
                ctx.map.put("key" + i, i);
                assertEquals(i, ctx.lookup("key" + i));
            }
        } catch (NamingException e) {
            fail("lookup should not throw NamingException for any input, but it threw: " + e);
        }
    }
}
