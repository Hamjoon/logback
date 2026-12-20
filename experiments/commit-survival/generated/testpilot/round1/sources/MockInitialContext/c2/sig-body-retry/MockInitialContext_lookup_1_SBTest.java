package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * Tests for {@link MockInitialContext#lookup(String)}.
 */
public class MockInitialContext_lookup_1_SBTest {

    @Test
    public void testLookup() throws NamingException {
        // Create a fresh context
        MockInitialContext ctx = new MockInitialContext();

        // 1. lookup with a null name must return null
        // Cast null to String to avoid ambiguity with the lookup(Name) overload.
        assertNull("lookup(null) should return null", ctx.lookup((String) null));

        // 2. lookup for an unknown name must also return null
        assertNull("lookup of an unmapped name should return null", ctx.lookup("unknown"));

        // 3. bind a name/value pair and verify that lookup returns the bound object
        String name = "myKey";
        String expected = "myValue";

        // MockInitialContext provides a bind method for test purposes.
        ctx.bind(name, expected);

        Object actual = ctx.lookup(name);
        assertNotNull("lookup should return a non‑null object for a bound name", actual);
        assertEquals("lookup should return the object that was bound", expected, actual);
    }
}
