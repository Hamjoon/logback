package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminatorTest {

    @Test
    public void testConstantValue() {
        // The DEFAULT constant should be exactly "default"
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    @Test
    public void testGetKeyReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    @Test
    public void testGetDiscriminatingValueIgnoresInput() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Any non‑null object should yield the default value
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(new Object()));
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue("any string"));
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(Integer.valueOf(42)));

        // Null input should also yield the default value (no NPE expected)
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));
    }

    @Test
    public void testLifeCycleBehaviour() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // By contract a newly created discriminator is not started
        assertFalse("Discriminator should be stopped initially", discriminator.isStarted());

        // Starting it should set the started flag
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Stopping it should clear the started flag
        discriminator.stop();
        assertFalse("Discriminator should be stopped after stop()", discriminator.isStarted());
    }

    @Test
    public void testRepeatedStartStopCallsAreIdempotent() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Call start multiple times – the state should stay started
        discriminator.start();
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // Call stop multiple times – the state should stay stopped
        discriminator.stop();
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }
}
