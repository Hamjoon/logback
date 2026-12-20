package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_SBTest {

    @Test
    public void testGetDiscriminatingValue() {
        // Create a discriminator instance (type parameter is irrelevant for the default implementation)
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Verify that a non‑null argument yields the DEFAULT constant
        String valueWithObject = discriminator.getDiscriminatingValue(new Object());
        assertEquals(DefaultDiscriminator.DEFAULT, valueWithObject);

        // Verify that a null argument also yields the DEFAULT constant
        String valueWithNull = discriminator.getDiscriminatingValue(null);
        assertEquals(DefaultDiscriminator.DEFAULT, valueWithNull);
    }
}
