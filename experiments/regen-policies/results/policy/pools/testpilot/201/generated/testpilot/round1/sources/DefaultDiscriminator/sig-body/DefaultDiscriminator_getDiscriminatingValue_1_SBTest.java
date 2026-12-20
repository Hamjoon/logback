package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_SBTest {

    @Test
    public void testGetDiscriminatingValue() {
        // Arrange: create a DefaultDiscriminator instance (generic type can be Object)
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Act & Assert: the method should always return the constant DEFAULT,
        // regardless of the supplied argument (including null).
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(new Object()));
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue("any string"));
    }
}
