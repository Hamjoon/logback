package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_STest {

    @Test
    public void testGetKey() {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // By default the key should be "default"
        assertEquals("default", discriminator.getKey());

        // Change the key and verify that the getter reflects the new value
        String newKey = "myCustomKey";
        discriminator.setKey(newKey);
        assertEquals(newKey, discriminator.getKey());
    }
}
