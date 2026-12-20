package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultDiscriminatorTest {

    /**
     * Verify that the public API of {@link DefaultDiscriminator} contains the expected
     * methods with the correct signatures.
     */
    @Test
    public void testPublicMethodSignatures() throws NoSuchMethodException {
        // getDiscriminatingValue(E)
        assertNotNull(DefaultDiscriminator.class.getMethod("getDiscriminatingValue", Object.class));
        // getKey()
        assertNotNull(DefaultDiscriminator.class.getMethod("getKey"));
        // inherited LifeCycle methods
        assertNotNull(AbstractDiscriminator.class.getMethod("start"));
        assertNotNull(AbstractDiscriminator.class.getMethod("stop"));
        assertNotNull(AbstractDiscriminator.class.getMethod("isStarted"));
    }

    /**
     * The discriminator should always return the constant {@code "default"} for any
     * input, including {@code null}.
     */
    @Test
    public void testGetDiscriminatingValueAlwaysReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // null argument
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));

        // arbitrary object
        String arbitrary = "anyObject";
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(arbitrary));

        // another type (Integer)
        Integer number = 42;
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(number));
    }

    /**
     * The key of the discriminator is also a constant {@code "default"}.
     */
    @Test
    public void testGetKeyReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * Verify the LifeCycle behaviour inherited from {@link AbstractDiscriminator}.
     * The default implementation should toggle the started flag.
     */
    @Test
    public void testLifeCycleStartStop() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // initially not started
        assertFalse(discriminator.isStarted());

        // after start() it should be started
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // calling start() again must keep it started (idempotent)
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // after stop() it should no longer be started
        discriminator.stop();
        assertFalse(discriminator.isStarted());

        // calling stop() again must keep it stopped (idempotent)
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }

    /**
     * Edge‑case: ensure that calling lifecycle methods does not affect the
     * discriminating value or key.
     */
    @Test
    public void testLifecycleDoesNotChangeReturnedValues() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        discriminator.start();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(new Object()));
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());

        discriminator.stop();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * Verify that the class can be instantiated with different generic types.
     */
    @Test
    public void testGenericInstantiation() {
        // Using String as type argument
        DefaultDiscriminator<String> stringDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, stringDiscriminator.getDiscriminatingValue("testString"));
        assertEquals(DefaultDiscriminator.DEFAULT, stringDiscriminator.getKey());

        // Using a custom type
        class Custom {}
        DefaultDiscriminator<Custom> customDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, customDiscriminator.getDiscriminatingValue(new Custom()));
        assertEquals(DefaultDiscriminator.DEFAULT, customDiscriminator.getKey());
    }
}
