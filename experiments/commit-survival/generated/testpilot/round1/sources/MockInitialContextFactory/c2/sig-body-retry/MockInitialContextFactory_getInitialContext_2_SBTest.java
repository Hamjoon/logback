package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

/**
 * Tests the {@link MockInitialContextFactory#getInitialContext(java.util.Hashtable)} method.
 * The factory is expected to return the static {@code mic} instance regardless of the
 * supplied environment.
 */
public class MockInitialContextFactory_getInitialContext_2_SBTest {

    @Test
    public void testGetInitialContext() throws NamingException {
        // Arrange: create a mock MockInitialContext and install it into the factory.
        Hashtable<Object, Object> env = new Hashtable<>();
        MockInitialContext mockContext = Mockito.mock(MockInitialContext.class);
        // The factory stores the Context in a public static field named "mic".
        MockInitialContextFactory.mic = mockContext;

        // Act: request an initial context from the factory.
        Context result = new MockInitialContextFactory().getInitialContext(env);

        // Assert: the returned Context must be the same instance we installed.
        assertSame("The factory should return the static mock context (mic).", mockContext, result);
    }
}
