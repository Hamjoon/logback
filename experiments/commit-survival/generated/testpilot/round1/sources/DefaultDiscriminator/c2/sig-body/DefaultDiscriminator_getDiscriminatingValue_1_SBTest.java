package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_SBTest {

    @Test
    public void testGetDiscriminatingValue() {
        // DefaultDiscriminator is generic; the type argument is irrelevant for the default implementation.
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // The method should always return the constant DEFAULT, regardless of the input (including null).
        String valueWithObject = discriminator.getDiscriminatingValue(new Object());
        String valueWithNull   = discriminator.getDiscriminatingValue(null);

        // Verify that both calls return the same constant defined in the class hierarchy.
        assertEquals("The discriminating value should be the DEFAULT constant",
                     DefaultDiscriminator.DEFAULT, valueWithObject);
        assertEquals("The discriminating value should be the DEFAULT constant even for null input",
                     DefaultDiscriminator.DEFAULT, valueWithNull);
    }
}
