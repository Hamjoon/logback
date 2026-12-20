package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class DefaultDiscriminator_getKey_2_STest {

    @Test
    public void testGetKey() throws Exception {
        // Create a discriminator with the default configuration
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // The default key should be "default"
        assertEquals("default", discriminator.getKey());

        // The current Logback version does not expose a public setter for the key.
        // Use reflection to change the private 'key' field and verify that getKey reflects the change.
        Field keyField = DefaultDiscriminator.class.getDeclaredField("key");
        keyField.setAccessible(true);
        keyField.set(discriminator, "myCustomKey");

        assertEquals("myCustomKey", discriminator.getKey());
    }
}
