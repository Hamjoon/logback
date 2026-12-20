package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_STest {

    @Test
    public void testGetKey() {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // The default key should be "default"
        assertEquals("default", discriminator.getKey());

        // Change the key using the public setter and verify that getKey reflects the change
        discriminator.setKey("myCustomKey");
        assertEquals("myCustomKey", discriminator.getKey());
    }
}
