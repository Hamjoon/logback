package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create a policy instance and a FileSize value
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        FileSize expectedSize = FileSize.valueOf("10MB");

        // Act: invoke the method under test
        policy.setMaxFileSize(expectedSize);

        // Assert: the private field 'maxFileSize' must now hold the same instance
        Field maxFileSizeField = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        Object actual = maxFileSizeField.get(policy);

        assertNotNull("maxFileSize field should not be null after setting", actual);
        assertTrue("maxFileSize field should be of type FileSize", actual instanceof FileSize);
        assertEquals("maxFileSize field should contain the value passed to setMaxFileSize",
                expectedSize, actual);
    }
}
