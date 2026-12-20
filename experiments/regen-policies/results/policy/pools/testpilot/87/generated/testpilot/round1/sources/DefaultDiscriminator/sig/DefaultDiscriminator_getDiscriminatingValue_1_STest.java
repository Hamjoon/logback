package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_STest {

    @Test
    public void testGetDiscriminatingValue() {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // By default the discriminating value should be the constant "default"
        assertEquals("default", discriminator.getDiscriminatingValue(new Object()));
        assertEquals("default", discriminator.getDiscriminatingValue(null));

        // Change the default value and verify that the new value is returned
        discriminator.setDefaultValue("myCustomValue");

        assertEquals("myCustomValue", discriminator.getDiscriminatingValue(new Object()));
        assertEquals("myCustomValue", discriminator.getDiscriminatingValue(null));
    }
}
