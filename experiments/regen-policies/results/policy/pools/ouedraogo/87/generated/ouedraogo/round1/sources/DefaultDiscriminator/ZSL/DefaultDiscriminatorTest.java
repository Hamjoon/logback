package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultDiscriminator}.
 *
 * The class under test is deliberately simple – it always returns the constant
 * {@code "default"} for both the discriminator key and the discriminating value,
 * regardless of the supplied event object.  It also inherits the LifeCycle
 * behaviour (start/stop/isStarted) from {@link AbstractDiscriminator}.
 *
 * The tests below verify:
 * <ul>
 *   <li>the public constant {@code DEFAULT}</li>
 *   <li>that {@code getKey()} returns the constant</li>
 *   <li>that {@code getDiscriminatingValue(..)} always returns the constant,
 *       even when the argument is {@code null} or an arbitrary object</li>
 *   <li>the LifeCycle contract (start, stop and isStarted) inherited from the
 *       abstract superclass</li>
 * </ul>
 */
public class DefaultDiscriminatorTest {

    /**
     * Verify that the public constant matches the expected literal.
     */
    @Test
    public void constantDefaultShouldBeCorrect() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    /**
     * The discriminator key is defined to be the same constant.
     */
    @Test
    public void getKeyShouldReturnDefaultConstant() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * getDiscriminatingValue should always return the constant, no matter what
     * argument is supplied – including {@code null}.
     */
    @Test
    public void getDiscriminatingValueShouldAlwaysReturnDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Null input
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));

        // A simple String
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue("any string"));

        // An arbitrary custom object
        class Dummy {}
        Dummy dummy = new Dummy();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(dummy));
    }

    /**
     * The LifeCycle methods are inherited from {@link AbstractDiscriminator}.
     * The default implementation toggles an internal started flag.
     * This test checks the expected state transitions.
     */
    @Test
    public void lifeCycleMethodsShouldToggleStartedFlag() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Initially not started
        assertFalse("Should be stopped initially", discriminator.isStarted());

        // After start it must be started
        discriminator.start();
        assertTrue("Should be started after start()", discriminator.isStarted());

        // Starting again must keep it started (idempotent)
        discriminator.start();
        assertTrue("Should remain started after a second start()", discriminator.isStarted());

        // After stop it must be stopped
        discriminator.stop();
        assertFalse("Should be stopped after stop()", discriminator.isStarted());

        // Stopping again must keep it stopped (idempotent)
        discriminator.stop();
        assertFalse("Should remain stopped after a second stop()", discriminator.isStarted());
    }

    /**
     * Ensure that the discriminator can be used as a {@link Discriminator}
     * reference without loss of behaviour.
     */
    @Test
    public void canBeUsedThroughDiscriminatorInterface() {
        Discriminator<String> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue("test"));
    }
}
