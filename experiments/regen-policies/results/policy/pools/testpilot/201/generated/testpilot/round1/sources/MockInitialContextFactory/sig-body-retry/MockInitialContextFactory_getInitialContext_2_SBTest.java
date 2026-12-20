package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.naming.Context;
import java.util.Hashtable;
import java.lang.reflect.Field;

/**
 * Tests for {@link MockInitialContextFactory#getInitialContext(java.util.Hashtable)}.
 *
 * The original test failed because the field {@code mic} inside {@link MockInitialContextFactory}
 * is declared {@code static}.  Attempting to set a static field on an instance (the
 * {@code factory} object) triggers an {@code IllegalArgumentException}.  The fix consists of
 * two parts:
 *
 * <ul>
 *   <li>Mock the concrete {@link MockInitialContext} type (which implements {@link Context})
 *       rather than mocking {@link Context} directly.  This matches the actual field type.</li>
 *   <li>Set the static field via reflection using a {@code null} target (the required way
 *       to modify static fields).</li>
 * </ul>
 *
 * With these adjustments the factory returns the injected mock for both a non‑null and a
 * {@code null} environment map.
 */
public class MockInitialContextFactory_getInitialContext_2_SBTest {

    @Test
    public void testGetInitialContext() throws Exception {
        // Arrange: create a factory and inject a mock MockInitialContext into its static field 'mic'.
        MockInitialContextFactory factory = new MockInitialContextFactory();

        // Mock the concrete type expected by the factory.
        MockInitialContext mockContext = Mockito.mock(MockInitialContext.class);

        // The field name used by MockInitialContextFactory to store the Context is 'mic'.
        // It is static, therefore we must pass 'null' as the target object when setting it.
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, mockContext);   // static field → target is null

        // Act: call getInitialContext with a non‑null environment.
        Hashtable<?, ?> env = new Hashtable<>();
        Context resultWithEnv = factory.getInitialContext(env);

        // Act: call getInitialContext with a null environment.
        Context resultWithNull = factory.getInitialContext(null);

        // Assert: both calls should return the same mock Context that we injected.
        assertSame("Factory should return the injected mock Context for non‑null env",
                mockContext, resultWithEnv);
        assertSame("Factory should return the injected mock Context for null env",
                mockContext, resultWithNull);
    }
}
