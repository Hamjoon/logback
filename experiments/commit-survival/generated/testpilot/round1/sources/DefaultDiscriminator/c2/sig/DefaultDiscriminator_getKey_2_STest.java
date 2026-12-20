package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_STest {

    @Test
    public void testGetKey() {
        // Arrange: create an instance of DefaultDiscriminator
        DefaultDiscriminator discriminator = new DefaultDiscriminator();

        // Act: retrieve the key
        String key = discriminator.getKey();

        // Assert: the default key should be the literal "default"
        assertEquals("default", key);
    }
}
