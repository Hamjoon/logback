package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.LifeCycle;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultDiscriminatorTest {

    /** 
     * Verify that {@code getDiscriminatingValue} always returns the constant {@code DEFAULT}
     * for a non‑null event object. 
     */
    @Test
    public void testGetDiscriminatingValueReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        String value = discriminator.getDiscriminatingValue(new Object());
        assertEquals(DefaultDiscriminator.DEFAULT, value);
    }

    /** 
     * Verify that {@code getDiscriminatingValue} also returns {@code DEFAULT}
     * when the supplied event is {@code null}. The implementation does not
     * dereference the argument, so no {@code NullPointerException} should be thrown.
     */
    @Test
    public void testGetDiscriminatingValueWithNullReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        String value = discriminator.getDiscriminatingValue(null);
        assertEquals(DefaultDiscriminator.DEFAULT, value);
    }

    /** 
     * The discriminator key is a fixed constant; ensure the method returns it.
     */
    @Test
    public void testGetKeyReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /** 
     * The lifecycle methods are inherited from {@link AbstractDiscriminator}.
     * They should not influence the constant return values of the two public
     * methods. This test checks the start/stop behaviour and that the
     * discriminating value remains unchanged.
     */
    @Test
    public void testLifecycleDoesNotAffectReturnedValues() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // By default the component is not started
        assertFalse(discriminator.isStarted());

        // After start(), isStarted() must be true
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // The returned values must still be the default constant
        assertEquals(DefaultDiscriminator.DEFAULT,
                     discriminator.getDiscriminatingValue(new Object()));
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());

        // After stop(), isStarted() must be false again
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }

    /** 
     * Ensure the concrete class implements the expected public interfaces.
     */
    @Test
    public void testImplementsExpectedInterfaces() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertTrue(discriminator instanceof Discriminator);
        assertTrue(discriminator instanceof LifeCycle);
    }

    /** 
     * Verify that the static constant holds the exact string expected by the
     * specification and by the other test cases.
     */
    @Test
    public void testConstantDefaultValue() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }
}
