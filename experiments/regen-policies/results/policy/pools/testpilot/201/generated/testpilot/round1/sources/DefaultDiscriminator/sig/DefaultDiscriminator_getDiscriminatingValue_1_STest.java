package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_STest {

    @Test
    public void testGetDiscriminatingValue() {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // The default discriminating value defined by Logback is "default"
        assertEquals("default", discriminator.getDiscriminatingValue(new Object()));

        // Change the default value via the public setter
        discriminator.setDefaultValue("myDefault");

        // After changing the default, the same value must be returned for any event,
        // including a null event (the method must not throw NPE)
        assertEquals("myDefault", discriminator.getDiscriminatingValue(null));
        assertEquals("myDefault", discriminator.getDiscriminatingValue(new Object()));
    }
}
