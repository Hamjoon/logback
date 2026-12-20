package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#setMaxFileSize(FileSize)}.
 */
public class SizeBasedTriggeringPolicy_setMaxFileSize_4_SBTest {

    @Test
    public void testSetMaxFileSize() {
        // Arrange: create a policy instance and a FileSize value.
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize expectedSize = new FileSize(5L * 1024L * 1024L); // 5 MiB

        // Act: set the max file size.
        policy.setMaxFileSize(expectedSize);

        // Assert: the private field 'maxFileSize' now references the same instance.
        try {
            Field maxFileSizeField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
            maxFileSizeField.setAccessible(true);
            FileSize actualSize = (FileSize) maxFileSizeField.get(policy);
            assertSame("setMaxFileSize should store the exact FileSize instance supplied", expectedSize, actualSize);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on SizeBasedTriggeringPolicy failed: " + e);
        }
    }
}
