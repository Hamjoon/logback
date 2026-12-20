package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;

import javax.naming.NamingException;

import static org.junit.Assert.*;

public class MockInitialContext_lookup_1_SBTest {

    @Test
    public void testLookup() throws NamingException {
        // Arrange: create a mock context and bind a known name/value pair
        MockInitialContext ctx = new MockInitialContext();
        String expectedName = "test/name";
        String expectedValue = "testValue";
        ctx.bind(expectedName, expectedValue);

        // Act & Assert: lookup of the bound name returns the associated value
        Object actual = ctx.lookup(expectedName);
        assertEquals("Lookup should return the bound object", expectedValue, actual);

        // Act & Assert: lookup of an unknown name returns null (map.get returns null)
        assertNull("Lookup of an unknown name should return null", ctx.lookup("unknown/name"));

        // Act & Assert: lookup with a null argument returns null (as per implementation)
        // Cast null to String to disambiguate between lookup(Name) and lookup(String)
        assertNull("Lookup with null name should return null", ctx.lookup((String) null));
    }
}
