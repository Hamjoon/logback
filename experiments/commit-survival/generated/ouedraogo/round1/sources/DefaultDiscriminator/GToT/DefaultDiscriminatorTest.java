package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultDiscriminatorTest {

    /**
     * Verify that the public static constant matches the expected literal.
     */
    @Test
    public void testStaticDefaultConstant() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    /**
     * The {@code getKey()} method must always return the constant {@code DEFAULT}.
     */
    @Test
    public void testGetKeyReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * For a non‑null argument the discriminating value must be {@code DEFAULT}.
     */
    @Test
    public void testGetDiscriminatingValueReturnsDefaultForNonNull() {
        DefaultDiscriminator<String> discriminator = new DefaultDiscriminator<>();
        String result = discriminator.getDiscriminatingValue("any string");
        assertEquals(DefaultDiscriminator.DEFAULT, result);
    }

    /**
     * Null is a valid argument – the method must still return {@code DEFAULT}
     * and must not throw a {@link NullPointerException}.
     */
    @Test
    public void testGetDiscriminatingValueReturnsDefaultForNull() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        String result = discriminator.getDiscriminatingValue(null);
        assertEquals(DefaultDiscriminator.DEFAULT, result);
    }

    /**
     * The generic type does not influence the result; the method should return
     * {@code DEFAULT} for any object type.
     */
    @Test
    public void testGetDiscriminatingValueWithDifferentTypes() {
        DefaultDiscriminator<Integer> intDisc = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, intDisc.getDiscriminatingValue(42));

        DefaultDiscriminator<Object> objDisc = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, objDisc.getDiscriminatingValue(new Object()));
    }

    /**
     * The LifeCycle methods inherited from {@link AbstractDiscriminator} must be
     * callable without throwing.  The contract of {@link LifeCycle} states that
     * {@code start()} should put the component into a started state and
     * {@code stop()} should revert it.  The concrete implementation in the
     * library follows this contract, so we assert the expected flag changes.
     */
    @Test
    public void testLifeCycleMethodsBehaviour() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Initially not started
        assertFalse("Component should be stopped initially", discriminator.isStarted());

        // Start – must not throw and should set the started flag
        discriminator.start();
        assertTrue("Component should be started after start()", discriminator.isStarted());

        // Stop – must not throw and should clear the started flag
        discriminator.stop();
        assertFalse("Component should be stopped after stop()", discriminator.isStarted());
    }
}
