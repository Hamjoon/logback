package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.JNDIUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;
import java.util.Hashtable;

/**
 * Tests for {@link JNDIUtil#getInitialContext(java.util.Hashtable)}.
 * <p>
 * The test supplies a custom {@code InitialContextFactory} that returns a
 * Mockito‑mocked {@link Context}. The factory class name is passed via the
 * {@code Context.INITIAL_CONTEXT_FACTORY} property, allowing us to verify that
 * {@code JNDIUtil#getInitialContext} correctly creates an {@link InitialContext}
 * using the supplied properties and returns the expected {@link Context}
 * instance.
 * </p>
 */
public class JNDIUtil_getInitialContext_2_STest {

    /**
     * A simple {@link InitialContextFactory} implementation that always returns the
     * same mock {@link Context}. The factory is declared as a static nested class
     * so that it can be referenced by name from the test's property table.
     */
    public static class MockInitialContextFactory implements InitialContextFactory {
        static final Context MOCK_CONTEXT = Mockito.mock(Context.class);

        @Override
        public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
            // The environment is ignored – we always return the same mock.
            return MOCK_CONTEXT;
        }
    }

    @Test
    public void testGetInitialContext() throws Exception {
        // Arrange: build a Hashtable that points to our mock factory.
        Hashtable<String, String> props = new Hashtable<>();
        props.put(Context.INITIAL_CONTEXT_FACTORY,
                MockInitialContextFactory.class.getName());

        // Act: invoke the method under test.
        Context ctx = JNDIUtil.getInitialContext(props);

        // Assert: the returned Context should be the mock supplied by the factory.
        assertSame("JNDIUtil should return the Context produced by the custom factory",
                MockInitialContextFactory.MOCK_CONTEXT, ctx);
    }
}
