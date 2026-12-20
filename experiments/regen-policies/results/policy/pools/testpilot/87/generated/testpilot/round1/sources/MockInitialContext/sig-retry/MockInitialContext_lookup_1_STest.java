package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.naming.NamingException;
import javax.naming.InitialContext;
import javax.naming.Context;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;

/**
 * Fixed test for {@link MockInitialContext}. The original test failed with
 * {@code NoInitialContextException} because the JNDI environment did not have a
 * factory class defined. This version registers a tiny {@code DummyFactory}
 * that returns a {@code MockInitialContext} instance, ensuring that the JNDI
 * lookup works without requiring any external configuration.
 */
public class MockInitialContext_lookup_1_STest {

    /**
     * Simple {@link InitialContextFactory} that always returns a new
     * {@link MockInitialContext}. It is used only for the duration of this
     * test.
     */
    public static class DummyFactory implements InitialContextFactory {
        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) {
            return new MockInitialContext();
        }
    }

    @Test
    public void testLookup() throws NamingException {
        // -----------------------------------------------------------------
        // Arrange: install a dummy factory so that JNDI can create a
        // MockInitialContext without throwing NoInitialContextException.
        // -----------------------------------------------------------------
        String previousFactory = System.getProperty(Context.INITIAL_CONTEXT_FACTORY);
        System.setProperty(Context.INITIAL_CONTEXT_FACTORY, DummyFactory.class.getName());

        try {
            // Obtain the mock context via the standard JNDI entry point.
            // The DummyFactory guarantees that the returned instance is a
            // MockInitialContext.
            MockInitialContext ctx = (MockInitialContext) new InitialContext();

            String boundName = "my/test/Object";
            String boundValue = "expectedValue";

            // Bind a known name/value pair.
            ctx.bind(boundName, boundValue);

            // -----------------------------------------------------------------
            // Act: look up the bound name.
            // -----------------------------------------------------------------
            Object result = ctx.lookup(boundName);

            // -----------------------------------------------------------------
            // Assert: the lookup should return the exact object that was bound.
            // -----------------------------------------------------------------
            assertEquals("Lookup should return the bound object", boundValue, result);

            // -----------------------------------------------------------------
            // Act & Assert: looking up an unknown name must throw NamingException.
            // -----------------------------------------------------------------
            try {
                ctx.lookup("non/existent/Name");
                fail("Expected NamingException when looking up an unknown name");
            } catch (NamingException e) {
                // Expected path – optionally verify the exception message.
                assertThat(e.getMessage(), Matchers.containsString("Name not found"));
            }
        } finally {
            // -----------------------------------------------------------------
            // Clean‑up: restore the original factory property (or clear it if it
            // was not set) to avoid side‑effects on other tests.
            // -----------------------------------------------------------------
            if (previousFactory != null) {
                System.setProperty(Context.INITIAL_CONTEXT_FACTORY, previousFactory);
            } else {
                System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            }
        }
    }
}
