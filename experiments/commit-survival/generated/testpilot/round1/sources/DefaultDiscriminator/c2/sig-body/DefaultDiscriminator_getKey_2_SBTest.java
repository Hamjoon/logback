package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_SBTest {

    @Test
    public void testGetKey() {
        // Arrange: create an instance of DefaultDiscriminator
        DefaultDiscriminator discriminator = new DefaultDiscriminator();

        // Act: retrieve the key
        String key = discriminator.getKey();

        // Assert: the key should be the DEFAULT constant defined in the class ("default")
        assertEquals("default", key);
    }
}
