package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_SBTest {

    @Test
    public void testGetDiscriminatingValue() {
        // Arrange: create a DefaultDiscriminator for any type (Object)
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Act & Assert: passing a non‑null event should return the default value
        String nonNullResult = discriminator.getDiscriminatingValue(new Object());
        assertEquals(DefaultDiscriminator.DEFAULT, nonNullResult);

        // Act & Assert: passing a null event should also return the default value
        String nullResult = discriminator.getDiscriminatingValue(null);
        assertEquals(DefaultDiscriminator.DEFAULT, nullResult);
    }
}
