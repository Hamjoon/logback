package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;

import javax.naming.NamingException;

import static org.junit.Assert.*;

public class MockInitialContext_lookup_1_STest {

    @Test
    public void testLookup() throws NamingException {
        // Arrange: create a mock context and bind a known name
        MockInitialContext ctx = new MockInitialContext();
        String boundName = "myResource";
        String boundValue = "expectedValue";
        ctx.bind(boundName, boundValue);

        // Act: look up the bound name
        Object result = ctx.lookup(boundName);

        // Assert: the lookup returns the exact object that was bound
        assertEquals("lookup should return the object that was bound", boundValue, result);

        // Act & Assert: looking up an unknown name must throw NamingException
        try {
            ctx.lookup("unknownResource");
            fail("Expected NamingException when looking up an unbound name");
        } catch (NamingException e) {
            // expected path – optionally verify the message
            assertTrue(e.getMessage().contains("unknownResource"));
        }
    }
}
