package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class MockInitialContext_lookup_1_STest {

    @Test
    public void testLookup() throws Exception {
        // Arrange: bind a name/value pair in the mock JNDI context
        String name = "my/test/Object";
        String expected = "expectedValue";

        // The MockInitialContext provides static helper methods for binding.
        // These helpers are part of the Logback test utilities.
        MockInitialContext.bind(name, expected);

        // Act: create a new MockInitialContext and perform the lookup
        MockInitialContext ctx = new MockInitialContext();
        Object actual = ctx.lookup(name);

        // Assert: the object returned by lookup must be the same as the one bound
        assertEquals("lookup should return the object that was bound", expected, actual);

        // Clean‑up: remove all bindings so that other tests are not affected
        MockInitialContext.unbindAll();
    }
}
