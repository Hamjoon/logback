package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.naming.NamingException;

/**
 * Unit tests for {@link MockInitialContext}.
 *
 * <p>These tests exercise the public contract of {@code MockInitialContext} without
 * relying on any external libraries other than JUnit and Hamcrest.  They verify
 * the behavior of the constructor, the {@code lookup(String)} method, and the
 * public {@code map} field that backs the lookup.</p>
 */
public class MockInitialContextTest {

    /**
     * Verify that the constructor can be invoked without throwing a
     * {@link NamingException}.  The {@code InitialContext} super‑constructor may
     * throw, so we explicitly fail the test if it does.
     */
    @Test
    public void constructorDoesNotThrow() {
        try {
            MockInitialContext ctx = new MockInitialContext();
            assertNotNull("Context instance should not be null", ctx);
        } catch (NamingException e) {
            fail("Constructor should not have thrown NamingException: " + e.getMessage());
        }
    }

    /**
     * {@code lookup(null)} must return {@code null} – the implementation checks
     * for a {@code null} name before consulting the map.
     */
    @Test
    public void lookupReturnsNullWhenNameIsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNull("lookup(null) should return null", ctx.lookup(null));
    }

    /**
     * When the requested name is not present in the internal map, {@code lookup}
     * should return {@code null}.
     */
    @Test
    public void lookupReturnsNullWhenNameNotFound() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("existing", "value");
        assertNull("lookup of unknown name should return null", ctx.lookup("unknown"));
    }

    /**
     * When a name is present in the map, the same object must be returned.
     */
    @Test
    public void lookupReturnsObjectWhenNameExists() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        String expected = "myObject";
        ctx.map.put("myKey", expected);

        Object actual = ctx.lookup("myKey");
        assertSame("lookup should return the exact object stored in the map", expected, actual);
    }

    /**
     * The map may contain a {@code null} value.  The contract of {@code Map#get}
     * is to return {@code null} for both “missing key” and “key mapped to null”.
     * This test distinguishes the two situations.
     */
    @Test
    public void lookupReturnsNullWhenKeyMappedToNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("nullValue", null);

        // The key exists but the associated value is null.
        assertNull("lookup should return null for a key explicitly mapped to null", ctx.lookup("nullValue"));
    }

    /**
     * Verify that an empty string is handled like any other key.
     */
    @Test
    public void lookupHandlesEmptyStringKey() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("", "emptyKeyValue");

        assertEquals("lookup should return value for empty string key", "emptyKeyValue", ctx.lookup(""));
    }

    /**
     * Ensure that each {@code MockInitialContext} instance maintains its own map.
     */
    @Test
    public void eachInstanceHasIndependentMap() throws NamingException {
        MockInitialContext ctx1 = new MockInitialContext();
        MockInitialContext ctx2 = new MockInitialContext();

        ctx1.map.put("shared", "value1");
        ctx2.map.put("shared", "value2");

        assertEquals("ctx1 should return its own value", "value1", ctx1.lookup("shared"));
        assertEquals("ctx2 should return its own value", "value2", ctx2.lookup("shared"));
    }

    /**
     * Stress test: put several entries and verify that all can be looked up.
     */
    @Test
    public void lookupMultipleEntries() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        // Populate the map with diverse object types.
        ctx.map.put("string", "aString");
        ctx.map.put("integer", Integer.valueOf(42));
        ctx.map.put("boolean", Boolean.TRUE);
        ctx.map.put("customObject", new Dummy());

        assertThat(ctx.lookup("string"), Matchers.instanceOf(String.class));
        assertEquals("aString", ctx.lookup("string"));

        assertThat(ctx.lookup("integer"), Matchers.instanceOf(Integer.class));
        assertEquals(Integer.valueOf(42), ctx.lookup("integer"));

        assertThat(ctx.lookup("boolean"), Matchers.instanceOf(Boolean.class));
        assertEquals(Boolean.TRUE, ctx.lookup("boolean"));

        assertThat(ctx.lookup("customObject"), Matchers.instanceOf(Dummy.class));
        assertSame("customObject should be the same instance stored", ctx.map.get("customObject"), ctx.lookup("customObject"));
    }

    /**
     * Simple POJO used in {@link #lookupMultipleEntries()} to verify that
     * arbitrary objects can be stored and retrieved.
     */
    private static class Dummy {
        // No state needed; existence is sufficient.
    }
}
