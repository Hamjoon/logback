package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.naming.NamingException;

/**
 * Tests the {@link MockInitialContext#lookup(String)} method.
 */
public class MockInitialContext_lookup_1_STest {

    @Test
    public void testLookup() throws Exception {
        // ------------------------------------------------------------
        // Arrange – bind a known name to a known object
        // ------------------------------------------------------------
        final String boundName = "my/test/name";
        final String boundValue = "testValue";

        // MockInitialContext provides a static bind method for test setup.
        MockInitialContext.bind(boundName, boundValue);

        // Create a fresh context instance that will perform the lookup.
        MockInitialContext ctx = new MockInitialContext();

        // ------------------------------------------------------------
        // Act – look up the previously bound name
        // ------------------------------------------------------------
        Object result = ctx.lookup(boundName);

        // ------------------------------------------------------------
        // Assert – the lookup should return the exact object that was bound
        // ------------------------------------------------------------
        assertEquals("Lookup should return the object that was bound", boundValue, result);

        // ------------------------------------------------------------
        // Act & Assert – looking up an unknown name must throw NamingException
        // ------------------------------------------------------------
        try {
            ctx.lookup("unknown/name");
            fail("Expected NamingException when looking up an unbound name");
        } catch (NamingException e) {
            // Expected path – the exception confirms correct error handling.
        }

        // ------------------------------------------------------------
        // Clean‑up – remove all bindings so that other tests are not affected.
        // ------------------------------------------------------------
        MockInitialContext.unbindAll();
    }
}
