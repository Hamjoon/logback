package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

/**
 * Tests {@link MockInitialContextFactory#getInitialContext(java.util.Hashtable)}.
 *
 * The factory allows a test to inject a {@link Context} instance that will be
 * returned on subsequent calls to {@code getInitialContext}.  This test verifies
 * that the injected mock is indeed returned and that the static state is
 * cleaned up afterwards so that other tests are not polluted.
 */
public class MockInitialContextFactory_getInitialContext_2_STest {

    @Test
    public void testGetInitialContext() throws NamingException {
        // ----- Arrange -------------------------------------------------------
        // Create a Mockito mock for the JNDI Context.
        Context mockContext = Mockito.mock(Context.class);

        // The factory stores the instance in a (static) field.  In the current
        // version of Logback the setter is an *instance* method, not a static
        // one, so we need an instance of the factory to register the mock.
        MockInitialContextFactory factory = new MockInitialContextFactory();
        factory.setContext(mockContext);

        // Prepare a dummy environment Hashtable (the content is irrelevant for
        // this particular factory implementation, but we pass a non‑null value
        // to exercise the method signature).
        Hashtable<String, String> env = new Hashtable<>();
        env.put("someKey", "someValue");

        // ----- Act -----------------------------------------------------------
        Context returnedContext = factory.getInitialContext(env);

        // ----- Assert --------------------------------------------------------
        // The factory must return the exact mock we registered.
        assertSame("Factory should return the previously registered Context",
                mockContext, returnedContext);

        // ----- Clean‑up ------------------------------------------------------
        // Reset the static field so that other tests are not affected.
        factory.setContext(null);
    }
}
