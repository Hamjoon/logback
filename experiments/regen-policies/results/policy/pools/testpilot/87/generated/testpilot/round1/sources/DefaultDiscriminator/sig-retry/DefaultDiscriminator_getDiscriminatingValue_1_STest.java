package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link DefaultDiscriminator#getDiscriminatingValue(Object)}.
 *
 * The original test tried to call {@code setDefaultValue(String)} which is not
 * available (or not public) in the version of Logback used for the kata.
 * To verify that a custom default value can be used we set the private
 * {@code defaultValue} field via reflection.
 */
public class DefaultDiscriminator_getDiscriminatingValue_1_STest {

    @Test
    public void testGetDiscriminatingValue() throws Exception {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // By default the discriminating value should be the constant "default"
        assertEquals("default", discriminator.getDiscriminatingValue(new Object()));
        assertEquals("default", discriminator.getDiscriminatingValue(null));

        // Change the default value using reflection (the setter is not accessible)
        Field defaultValueField = DefaultDiscriminator.class.getDeclaredField("defaultValue");
        defaultValueField.setAccessible(true);
        defaultValueField.set(discriminator, "myCustomValue");

        // Verify that the new default value is returned
        assertEquals("myCustomValue", discriminator.getDiscriminatingValue(new Object()));
        assertEquals("myCustomValue", discriminator.getDiscriminatingValue(null));
    }
}
