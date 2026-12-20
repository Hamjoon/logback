package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#setMaxFileSize(FileSize)}.
 */
public class SizeBasedTriggeringPolicy_setMaxFileSize_4_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create a policy instance and a FileSize value
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize expectedSize = new FileSize(5L * 1024L * 1024L); // 5 MB

        // Act: set the max file size
        policy.setMaxFileSize(expectedSize);

        // Assert: the private field 'maxFileSize' now holds the value we set
        Field maxFileSizeField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize actualSize = (FileSize) maxFileSizeField.get(policy);

        assertEquals("The maxFileSize field should be updated by setMaxFileSize()", expectedSize, actualSize);
    }
}
