package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_SBTest {

    @Test
    public void testGetKey() {
        // Arrange: create a DefaultDiscriminator instance (type parameter is irrelevant for this test)
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Act: retrieve the key
        String key = discriminator.getKey();

        // Assert: the key should be the constant DEFAULT ("default")
        assertEquals("default", key);
        // Additionally verify that it matches the public constant defined in the class
        assertEquals(DefaultDiscriminator.DEFAULT, key);
    }
}
