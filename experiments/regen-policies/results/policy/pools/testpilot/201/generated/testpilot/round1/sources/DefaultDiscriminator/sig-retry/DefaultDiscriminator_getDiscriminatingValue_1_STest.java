package ch.qos.logback.core.sift;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_STest {

    @Test
    public void testGetDiscriminatingValue() throws Exception {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // The default discriminating value defined by Logback is "default"
        assertEquals("default", discriminator.getDiscriminatingValue(new Object()));

        // Change the default value via reflection (the public setter is not available in this version)
        Field defaultValueField = DefaultDiscriminator.class.getDeclaredField("defaultValue");
        defaultValueField.setAccessible(true);
        defaultValueField.set(discriminator, "myDefault");

        // After changing the default, the same value must be returned for any event,
        // including a null event (the method must not throw NPE)
        assertEquals("myDefault", discriminator.getDiscriminatingValue(null));
        assertEquals("myDefault", discriminator.getDiscriminatingValue(new Object()));
    }
}
