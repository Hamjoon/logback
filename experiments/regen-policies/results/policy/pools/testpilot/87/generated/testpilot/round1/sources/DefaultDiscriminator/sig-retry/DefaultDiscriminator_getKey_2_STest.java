package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_STest {

    @Test
    public void testGetKey() {
        // DefaultDiscriminator should always return the default key "default"
        DefaultDiscriminator discriminator = new DefaultDiscriminator();
        assertEquals("default", discriminator.getKey());
    }
}
