package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefaultDiscriminatorTest {

    /**
     * Verify that the public constant {@code DEFAULT} has the expected value.
     */
    @Test
    public void testDefaultConstant() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    /**
     * The discriminator should always return the constant {@code DEFAULT}
     * for the key, irrespective of the generic type used.
     */
    @Test
    public void testGetKey() {
        DefaultDiscriminator<String> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * {@code getDiscriminatingValue} must always return {@code "default"},
     * even when the supplied event is {@code null} or of an arbitrary type.
     */
    @Test
    public void testGetDiscriminatingValueWithVariousInputs() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // null input
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));

        // String input
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue("any string"));

        // Integer input
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(123));

        // Custom object input
        class Dummy {}
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(new Dummy()));
    }

    /**
     * The class must implement both {@link Discriminator} and {@link LifeCycle}.
     */
    @Test
    public void testImplementsInterfaces() {
        DefaultDiscriminator<Integer> discriminator = new DefaultDiscriminator<>();
        assertTrue(discriminator instanceof Discriminator);
        assertTrue(discriminator instanceof LifeCycle);
    }

    /**
     * Verify the default lifecycle state (not started) and the state transitions
     * after {@code start()} and {@code stop()} calls.
     *
     * The expected behaviour follows the contract of {@link LifeCycle}:
     *   - initially not started,
     *   - {@code start()} sets the state to started,
     *   - {@code stop()} resets the state to not started.
     */
    @Test
    public void testLifecycleTransitions() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // initially not started
        assertFalse(discriminator.isStarted());

        // start -> should be started
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // calling start again must keep the started state
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // stop -> should be not started
        discriminator.stop();
        assertFalse(discriminator.isStarted());

        // calling stop again must keep the not‑started state
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }

    /**
     * {@link ContextAwareBase} (the superclass) provides context handling.
     * Ensure that {@code setContext} and {@code getContext} work as expected.
     */
    @Test
    public void testContextAwareBehaviour() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // By default the context is null
        assertNull(discriminator.getContext());

        // Set a mock context and verify retrieval
        Context mockContext = Mockito.mock(Context.class);
        discriminator.setContext(mockContext);
        assertSame(mockContext, discriminator.getContext());

        // Changing the context again should replace the previous one
        Context anotherMock = Mockito.mock(Context.class);
        discriminator.setContext(anotherMock);
        assertSame(anotherMock, discriminator.getContext());
    }
}
