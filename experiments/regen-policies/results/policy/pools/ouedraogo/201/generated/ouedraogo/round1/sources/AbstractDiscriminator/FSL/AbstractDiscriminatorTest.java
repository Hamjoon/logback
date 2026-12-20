package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}
     * required only to instantiate the abstract class.  The generic type
     * argument is {@code Object} because the discriminating value is not
     * used in the tests – we are interested only in the lifecycle and
     * {@link ContextAwareBase} behaviour that {@code AbstractDiscriminator}
     * inherits.
     */
    private static final class ConcreteDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object event) {
            return null; // not relevant for the tests
        }

        @Override
        public String getKey() {
            return "testKey";
        }
    }

    @Test
    public void testDefaultNotStarted() {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();
        // By contract a newly created discriminator must not be started
        assertFalse("Discriminator should be not started after construction", disc.isStarted());
    }

    @Test
    public void testStartSetsStartedFlag() {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();
        disc.start();
        assertTrue("Discriminator should be started after calling start()", disc.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();
        disc.start();
        assertTrue(disc.isStarted()); // sanity check
        disc.stop();
        assertFalse("Discriminator should be stopped after calling stop()", disc.isStarted());
    }

    @Test
    public void testStartIsIdempotent() {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();
        disc.start();
        assertTrue(disc.isStarted());
        // second start must leave the flag true and must not throw
        disc.start();
        assertTrue(disc.isStarted());
    }

    @Test
    public void testStopIsIdempotent() {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();
        // stop without a prior start must leave the flag false
        disc.stop();
        assertFalse(disc.isStarted());

        disc.start();
        disc.stop();
        assertFalse(disc.isStarted());

        // second stop must keep the flag false and must not throw
        disc.stop();
        assertFalse(disc.isStarted());
    }

    @Test
    public void testContextPropagation() {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();

        // Create a mock Context – we only need to verify that the same instance
        // is returned by getContext() after being set.
        Context mockContext = Mockito.mock(Context.class);
        disc.setContext(mockContext);

        assertSame("getContext() should return the Context that was set", mockContext, disc.getContext());
    }

    @Test
    public void testStatusManagerInteractionDoesNotThrow() {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();

        // Mock a StatusManager and inject it via reflection because
        // ContextAwareBase does not expose a setter for it.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Status mockStatus = Mockito.mock(Status.class);

        // Use reflection to set the private field "statusManager" in ContextAwareBase.
        try {
            java.lang.reflect.Field smField = ContextAwareBase.class.getDeclaredField("statusManager");
            smField.setAccessible(true);
            smField.set(disc, mockStatusManager);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to inject mock StatusManager: " + e.getMessage());
        }

        // The following calls should simply delegate to the mock StatusManager
        // and must not throw any exception.
        disc.addInfo("info message");
        disc.addWarn("warn message");
        disc.addError("error message");
        disc.addStatus(mockStatus);

        // Verify that the mock was invoked the expected number of times.
        Mockito.verify(mockStatusManager).add(Mockito.any(Status.class));
        Mockito.verify(mockStatusManager).addInfo("info message");
        Mockito.verify(mockStatusManager).addWarn("warn message");
        Mockito.verify(mockStatusManager).addError("error message");
    }

    @Test
    public void testGetDeclaredOriginIsSelf() throws Exception {
        ConcreteDiscriminator disc = new ConcreteDiscriminator();

        // getDeclaredOrigin() is protected; use reflection to invoke it.
        java.lang.reflect.Method m = ContextAwareBase.class.getDeclaredMethod("getDeclaredOrigin");
        m.setAccessible(true);
        Object origin = m.invoke(disc);

        assertSame("Declared origin should be the discriminator instance itself", disc, origin);
    }
}
