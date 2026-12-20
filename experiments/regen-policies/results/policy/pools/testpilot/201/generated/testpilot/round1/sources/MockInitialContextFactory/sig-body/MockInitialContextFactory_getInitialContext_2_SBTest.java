package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;
import java.lang.reflect.Field;

/**
 * Tests for {@link MockInitialContextFactory#getInitialContext(java.util.Hashtable)}.
 */
public class MockInitialContextFactory_getInitialContext_2_SBTest {

    @Test
    public void testGetInitialContext() throws Exception {
        // Arrange: create a factory and inject a mock Context into its private field 'mic'.
        MockInitialContextFactory factory = new MockInitialContextFactory();
        Context mockContext = Mockito.mock(Context.class);

        // The field name used by MockInitialContextFactory to store the Context is 'mic'.
        // Use reflection to set it, regardless of its visibility.
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(factory, mockContext);

        // Act: call getInitialContext with a non‑null environment.
        Hashtable<?, ?> env = new Hashtable<>();
        Context resultWithEnv = factory.getInitialContext(env);

        // Act: call getInitialContext with a null environment.
        Context resultWithNull = factory.getInitialContext(null);

        // Assert: both calls should return the same mock Context that we injected.
        assertSame("Factory should return the injected mock Context for non‑null env", mockContext, resultWithEnv);
        assertSame("Factory should return the injected mock Context for null env", mockContext, resultWithNull);
    }
}
