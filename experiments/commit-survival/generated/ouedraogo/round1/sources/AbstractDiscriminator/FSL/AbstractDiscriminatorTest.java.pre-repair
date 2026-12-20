package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link AbstractDiscriminator}.
 *
 * The tests focus on the concrete lifecycle methods provided by the abstract
 * base class (start, stop, isStarted) and on the {@link ContextAwareBase}
 * functionality inherited by {@link AbstractDiscriminator}.
 *
 * A minimal concrete subclass is defined inside the test file because
 * {@code AbstractDiscriminator} is abstract. The subclass implements the two
 * abstract methods with deterministic, trivial behaviour so that the
 * lifecycle logic can be exercised without pulling in any other library code.
 */
public class AbstractDiscriminatorTest {

    /**
     * A tiny concrete implementation of {@link AbstractDiscriminator} used only
     * for testing the non‑abstract behaviour of the base class.
     */
    private static class DummyDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object event) {
            // Return a constant value – the actual value is irrelevant for the
            // lifecycle tests.
            return "dummy";
        }

        @Override
        public String getKey() {
            // Return a constant key.
            return "key";
        }
    }

    /**
     * Verify the initial state of a freshly created discriminator.
     */
    @Test
    public void initiallyNotStarted() {
        DummyDiscriminator d = new DummyDiscriminator();
        assertFalse("A new discriminator should not be started", d.isStarted());
    }

    /**
     * Verify that {@code start()} sets the {@code started} flag to {@code true}
     * and that repeated calls keep the flag true.
     */
    @Test
    public void startSetsStartedFlag() {
        DummyDiscriminator d = new DummyDiscriminator();

        d.start();
        assertTrue("After first start() the discriminator must be started", d.isStarted());

        // calling start again must leave the flag true and must not throw
        d.start();
        assertTrue("Repeated start() must keep the discriminator started", d.isStarted());
    }

    /**
     * Verify that {@code stop()} clears the {@code started} flag and that
     * repeated calls keep the flag false.
     */
    @Test
    public void stopClearsStartedFlag() {
        DummyDiscriminator d = new DummyDiscriminator();

        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse("After stop() the discriminator must not be started", d.isStarted());

        // calling stop again must keep the flag false and must not throw
        d.stop();
        assertFalse("Repeated stop() must keep the discriminator not started", d.isStarted());
    }

    /**
     * Verify the start‑stop sequence toggles the flag as expected.
     */
    @Test
    public void startStopSequence() {
        DummyDiscriminator d = new DummyDiscriminator();

        // start → stop → start → stop
        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse(d.isStarted());

        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse(d.isStarted());
    }

    /**
     * {@link AbstractDiscriminator} inherits the {@link ContextAwareBase}
     * implementation. This test ensures that the context handling works
     * correctly (initially {@code null}, then set/get a mock context).
     */
    @Test
    public void contextAwareBehavior() {
        DummyDiscriminator d = new DummyDiscriminator();

        // By default the context is null
        assertNull("Context should be null before it is set", d.getContext());

        // Use a Mockito mock for Context – we are allowed to use Mockito as per the imports.
        Context mockContext = Mockito.mock(Context.class);
        d.setContext(mockContext);

        assertSame("The context returned by getContext() must be the one that was set",
                mockContext, d.getContext());
    }

    /**
     * The {@code addInfo}, {@code addWarn}, and {@code addError} methods are
     * inherited from {@link ContextAwareBase}. They should not throw
     * NullPointerException when invoked with a {@code null} message.
     * The methods return void, so we only verify that no exception is thrown.
     */
    @Test
    public void addStatusMethodsAcceptNullMessage() {
        DummyDiscriminator d = new DummyDiscriminator();

        // These calls must complete without throwing.
        d.addInfo(null);
        d.addWarn(null);
        d.addError(null);

        // Also test the overloads that accept a Throwable.
        Throwable t = new RuntimeException("test");
        d.addInfo(null, t);
        d.addWarn(null, t);
        d.addError(null, t);
    }

    /**
     * Verify that the discriminator's {@code getKey()} and
     * {@code getDiscriminatingValue(Object)} methods return the values supplied
     * by the concrete implementation.
     */
    @Test
    public void concreteMethodsReturnExpectedValues() {
        DummyDiscriminator d = new DummyDiscriminator();

        assertEquals("key", d.getKey());

        // The dummy implementation always returns "dummy"
        assertEquals("dummy", d.getDiscriminatingValue(new Object()));
    }
}
