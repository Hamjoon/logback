package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultDiscriminator}.
 *
 * <p>The class under test is deliberately simple – it always returns the constant
 * {@code "default"} for both {@code getDiscriminatingValue(...)} and {@code getKey()}.
 * Nevertheless we verify the contract thoroughly, covering typical usage,
 * edge‑cases (e.g. {@code null} input), and the {@link LifeCycle} behaviour
 * inherited from {@link AbstractDiscriminator}.</p>
 */
public class DefaultDiscriminatorTest {

    /**
     * Verify that a newly created {@code DefaultDiscriminator} is not started.
     */
    @Test
    public void testInitialLifeCycleState() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertFalse("Discriminator should not be started after construction", discriminator.isStarted());
    }

    /**
     * Verify that {@code start()} puts the discriminator into the started state
     * and that {@code stop()} returns it to the stopped state.
     */
    @Test
    public void testStartStopLifecycle() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());
    }

    /**
     * The {@code getKey()} method must always return the constant {@code "default"}.
     */
    @Test
    public void testGetKeyAlwaysReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals("The key should be the constant DEFAULT", DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * The {@code getDiscriminatingValue(...)} method must always return the constant
     * {@code "default"} regardless of the supplied argument, including {@code null}.
     */
    @Test
    public void testGetDiscriminatingValueAlwaysReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Typical non‑null argument
        String result1 = discriminator.getDiscriminatingValue(new Object());
        assertEquals("Discriminating value should be DEFAULT for non‑null input",
                DefaultDiscriminator.DEFAULT, result1);

        // Edge case: null argument
        String result2 = discriminator.getDiscriminatingValue(null);
        assertEquals("Discriminating value should be DEFAULT for null input",
                DefaultDiscriminator.DEFAULT, result2);
    }

    /**
     * Ensure that the generic type parameter does not affect the behaviour.
     * We instantiate the discriminator with a concrete type and verify the same
     * contract holds.
     */
    @Test
    public void testGenericTypeIrrelevant() {
        // Use a concrete type for the generic parameter
        DefaultDiscriminator<String> stringDiscriminator = new DefaultDiscriminator<>();

        assertEquals("Key must still be DEFAULT for a String‑typed discriminator",
                DefaultDiscriminator.DEFAULT, stringDiscriminator.getKey());

        assertEquals("Discriminating value must still be DEFAULT for a String‑typed discriminator",
                DefaultDiscriminator.DEFAULT, stringDiscriminator.getDiscriminatingValue("any string"));
    }
}
