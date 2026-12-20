package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

public class MockInitialContext_lookup_1_STest {

    @Test
    public void testLookup() throws Exception {
        // Arrange: bind a name/value pair in the mock JNDI context
        String name = "my/test/Object";
        String expected = "expectedValue";

        // Create a new MockInitialContext instance and bind the value.
        MockInitialContext ctx = new MockInitialContext();
        ctx.bind(name, expected);

        try {
            // Act: perform the lookup
            Object actual = ctx.lookup(name);

            // Assert: the object returned by lookup must be the same as the one bound
            assertEquals("lookup should return the object that was bound", expected, actual);
        } finally {
            // Clean‑up: remove all bindings so that other tests are not affected
            ctx.unbindAll();
        }
    }
}
