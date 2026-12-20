package ch.qos.logback.core.sift;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DefaultDiscriminator_getKey_2_STest {

    @Test
    public void testGetKey() throws Exception {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // By default the key should be "default"
        assertEquals("default", discriminator.getKey());

        // Change the key via reflection (the API does not expose a setter in this version)
        String newKey = "myCustomKey";
        Field keyField = DefaultDiscriminator.class.getDeclaredField("key");
        keyField.setAccessible(true);
        keyField.set(discriminator, newKey);

        // Verify that the getter reflects the new value
        assertEquals(newKey, discriminator.getKey());
    }
}
