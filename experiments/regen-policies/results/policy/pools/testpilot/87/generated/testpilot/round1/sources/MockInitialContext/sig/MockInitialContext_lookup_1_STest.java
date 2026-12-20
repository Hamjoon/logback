package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.naming.NamingException;

public class MockInitialContext_lookup_1_STest {

    @Test
    public void testLookup() throws NamingException {
        // Arrange: create a mock context and bind a known name/value pair
        MockInitialContext ctx = new MockInitialContext();
        String boundName = "my/test/Object";
        String boundValue = "expectedValue";
        ctx.bind(boundName, boundValue);

        // Act: look up the bound name
        Object result = ctx.lookup(boundName);

        // Assert: the lookup should return the exact object that was bound
        assertEquals("Lookup should return the bound object", boundValue, result);

        // Act & Assert: looking up an unknown name must throw NamingException
        try {
            ctx.lookup("non/existent/Name");
            fail("Expected NamingException when looking up an unknown name");
        } catch (NamingException e) {
            // Expected path – optionally verify the exception message
            assertThat(e.getMessage(), Matchers.containsString("Name not found"));
        }
    }
}
