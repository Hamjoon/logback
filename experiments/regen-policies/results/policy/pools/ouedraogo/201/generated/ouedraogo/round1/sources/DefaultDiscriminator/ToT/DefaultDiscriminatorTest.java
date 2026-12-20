package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultDiscriminatorTest {

    /**
     * Verify that the public constant {@code DEFAULT} really holds the
     * expected literal value.
     */
    @Test
    public void testDefaultConstant() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    /**
     * The {@code getKey()} method must always return the same constant
     * irrespective of the generic type argument.
     */
    @Test
    public void testGetKeyAlwaysReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * {@code getDiscriminatingValue(E)} is specified to ignore its argument
     * and always return {@code DEFAULT}.  This test feeds a variety of
     * inputs, including {@code null}, to confirm the contract.
     */
    @Test
    public void testGetDiscriminatingValueIgnoresInput() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // null input
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));

        // plain Object
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(new Object()));

        // primitive wrapper
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(Integer.valueOf(42)));

        // custom type
        class Foo {}
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(new Foo()));
    }

    /**
     * The lifecycle methods are inherited from {@link AbstractDiscriminator}.
     * The default implementation is expected to start in the stopped state,
     * become started after {@code start()}, and return to stopped after
     * {@code stop()}.
     */
    @Test
    public void testLifeCycleBehaviour() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // initially not started
        assertFalse(discriminator.isStarted());

        // after start()
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // after stop()
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }

    /**
     * Verify that the concrete class implements the public interfaces
     * defined by the library.  This is a structural sanity‑check.
     */
    @Test
    public void testImplementsInterfaces() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        assertTrue("Should implement Discriminator", discriminator instanceof Discriminator);
        // LifeCycle is a super‑interface of Discriminator, so the above also covers it.
    }
}
