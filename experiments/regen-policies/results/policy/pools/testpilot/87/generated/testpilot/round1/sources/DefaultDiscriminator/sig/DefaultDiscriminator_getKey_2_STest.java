package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_STest {

    @Test
    public void testGetKey() {
        // DefaultDiscriminator should return the default key "default"
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals("default", discriminator.getKey());

        // After changing the key via setKey, getKey should reflect the new value
        discriminator.setKey("customKey");
        assertEquals("customKey", discriminator.getKey());
    }
}
