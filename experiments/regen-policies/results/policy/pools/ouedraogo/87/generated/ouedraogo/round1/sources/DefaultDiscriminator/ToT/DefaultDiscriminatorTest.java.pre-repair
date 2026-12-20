package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultDiscriminatorTest {

    /**
     * Verify that {@code getDiscriminatingValue(null)} returns the constant {@code DEFAULT}
     * regardless of the input being {@code null}.
     */
    @Test
    public void testGetDiscriminatingValueReturnsDefaultForNull() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        String value = discriminator.getDiscriminatingValue(null);
        assertEquals("Discriminating value for null should be the DEFAULT constant",
                DefaultDiscriminator.DEFAULT, value);
    }

    /**
     * Verify that {@code getDiscriminatingValue(E)} returns the constant {@code DEFAULT}
     * for a non‑null argument of an arbitrary type.
     */
    @Test
    public void testGetDiscriminatingValueReturnsDefaultForNonNull() {
        DefaultDiscriminator<String> discriminator = new DefaultDiscriminator<>();
        String value = discriminator.getDiscriminatingValue("anyString");
        assertEquals("Discriminating value for a non‑null argument should be the DEFAULT constant",
                DefaultDiscriminator.DEFAULT, value);
    }

    /**
     * Verify that {@code getKey()} always returns the constant {@code DEFAULT}.
     */
    @Test
    public void testGetKeyReturnsDefault() {
        DefaultDiscriminator<Integer> discriminator = new DefaultDiscriminator<>();
        String key = discriminator.getKey();
        assertEquals("Key should be the DEFAULT constant", DefaultDiscriminator.DEFAULT, key);
    }

    /**
     * The {@code DefaultDiscriminator} inherits the lifecycle methods from {@link AbstractDiscriminator}.
     * This test checks the expected contract:
     * <ul>
     *   <li>Before {@code start()} the discriminator is not started.</li>
     *   <li>After {@code start()} the discriminator reports {@code isStarted() == true}.</li>
     *   <li>After {@code stop()} the discriminator reports {@code isStarted() == false}.</li>
     * </ul>
     */
    @Test
    public void testLifecycleStartAndStop() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Initially not started
        assertFalse("Discriminator should not be started before start() is called", discriminator.isStarted());

        // Start and verify
        discriminator.start();
        assertTrue("Discriminator should be started after start() is called", discriminator.isStarted());

        // Stop and verify
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop() is called", discriminator.isStarted());
    }

    /**
     * Demonstrates that {@code DefaultDiscriminator} can be instantiated with any generic type.
     * The test simply creates instances with different type arguments and checks that the
     * behaviour (always returning {@code DEFAULT}) is independent of the generic type.
     */
    @Test
    public void testGenericTypeCompatibility() {
        // Using String as the generic type
        DefaultDiscriminator<String> stringDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, stringDiscriminator.getDiscriminatingValue("test"));
        assertEquals(DefaultDiscriminator.DEFAULT, stringDiscriminator.getKey());

        // Using Integer as the generic type
        DefaultDiscriminator<Integer> intDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, intDiscriminator.getDiscriminatingValue(42));
        assertEquals(DefaultDiscriminator.DEFAULT, intDiscriminator.getKey());

        // Using a custom POJO as the generic type
        class CustomPojo { }
        DefaultDiscriminator<CustomPojo> pojoDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, pojoDiscriminator.getDiscriminatingValue(new CustomPojo()));
        assertEquals(DefaultDiscriminator.DEFAULT, pojoDiscriminator.getKey());
    }
}
