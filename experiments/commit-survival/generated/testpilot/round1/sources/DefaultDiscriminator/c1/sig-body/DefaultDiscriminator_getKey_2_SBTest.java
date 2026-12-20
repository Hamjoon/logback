package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefaultDiscriminator_getKey_2_SBTest {

    @Test
    public void testGetKey() throws Exception {
        // Arrange: create the object under test
        DefaultDiscriminator discriminator = new DefaultDiscriminator();

        // Act: retrieve the key via the public method
        String actualKey = discriminator.getKey();

        // Obtain the expected default value via reflection (in case the constant changes)
        Field defaultField = DefaultDiscriminator.class.getDeclaredField("DEFAULT");
        defaultField.setAccessible(true);
        String expectedKey = (String) defaultField.get(null);

        // Assert: the returned key matches the DEFAULT constant
        assertEquals("DefaultDiscriminator#getKey() should return the DEFAULT constant", expectedKey, actualKey);
    }
}
