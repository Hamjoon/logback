package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * Comprehensive unit tests for {@link MockInitialContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>Successful construction of the context.</li>
 *   <li>Lookup behavior for {@code null}, unknown, and known names.</li>
 *   <li>Handling of different object types stored in the backing map.</li>
 *   <li>Dynamic updates to the map after the context has been created.</li>
 *   <li>Edge‑case names such as empty strings and whitespace.</li>
 * </ul>
 */
public class MockInitialContextTest {

    /**
     * Verifies that the constructor does not throw an exception and that the internal map
     * is initially empty.
     */
    @Test
    public void constructor_initialState() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        assertNotNull("Context instance should not be null", ctx);
        assertTrue("Backing map should be empty after construction", ctx.map.isEmpty());
    }

    /**
     * lookup(null) must return {@code null} and must not modify the map.
     */
    @Test
    public void lookup_nullName_returnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("someKey", "someValue"); // pre‑populate to ensure map is not altered
        Object result = ctx.lookup(null);
        assertNull("Lookup with null name should return null", result);
        assertEquals("Map size must remain unchanged after null lookup", 1, ctx.map.size());
    }

    /**
     * lookup for a name that is not present in the map should return {@code null}.
     */
    @Test
    public void lookup_unknownName_returnsNull() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();
        ctx.map.put("known", "value");
        Object result = ctx.lookup("unknown");
        assertNull("Lookup of an unknown name should return null", result);
    }

    /**
     * lookup for a name that is present should return the exact object stored.
     */
    @Test
    public void lookup_knownName_returnsObject() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        String stringValue = "stringValue";
        Integer intValue = 42;
        DummyObject dummy = new DummyObject("dummy");

        ctx.map.put("str", stringValue);
        ctx.map.put("int", intValue);
        ctx.map.put("obj", dummy);

        assertSame("String value should be returned unchanged", stringValue, ctx.lookup("str"));
        assertSame("Integer value should be returned unchanged", intValue, ctx.lookup("int"));
        assertSame("Custom object should be returned unchanged", dummy, ctx.lookup("obj"));
    }

    /**
     * The map can be modified after the context is created; subsequent lookups must reflect the changes.
     */
    @Test
    public void lookup_afterMapModification_reflectsChanges() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        // Initially absent
        assertNull("Initial lookup should be null", ctx.lookup("dynamic"));

        // Add entry
        String value = "dynamicValue";
        ctx.map.put("dynamic", value);
        assertSame("Lookup after adding entry should return new value", value, ctx.lookup("dynamic"));

        // Replace entry
        String newValue = "newDynamicValue";
        ctx.map.put("dynamic", newValue);
        assertSame("Lookup after replacing entry should return updated value", newValue, ctx.lookup("dynamic"));

        // Remove entry
        ctx.map.remove("dynamic");
        assertNull("Lookup after removal should return null", ctx.lookup("dynamic"));
    }

    /**
     * Edge‑case names: empty string and whitespace‑only string.
     */
    @Test
    public void lookup_edgeCaseNames() throws NamingException {
        MockInitialContext ctx = new MockInitialContext();

        ctx.map.put("", "emptyKey");
        ctx.map.put("   ", "whitespaceKey");

        assertEquals("Lookup with empty string key should return associated value", "emptyKey", ctx.lookup(""));
        assertEquals("Lookup with whitespace key should return associated value", "whitespaceKey", ctx.lookup("   "));
    }

    /**
     * A simple POJO used to verify that arbitrary objects can be stored and retrieved.
     */
    private static class DummyObject {
        private final String name;

        DummyObject(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof DummyObject)) return false;
            DummyObject that = (DummyObject) o;
            return name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return "DummyObject{name='" + name + "'}";
        }
    }
}
