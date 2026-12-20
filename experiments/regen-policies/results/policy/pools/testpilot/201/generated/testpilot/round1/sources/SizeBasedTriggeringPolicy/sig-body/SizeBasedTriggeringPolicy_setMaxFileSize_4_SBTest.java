package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setMaxFileSize_4_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create a policy instance and two distinct FileSize objects
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize firstSize = new FileSize(5L * 1024 * 1024);   // 5 MB
        FileSize secondSize = new FileSize(10L * 1024 * 1024); // 10 MB

        // Act: set the first size and verify the private field reflects it
        policy.setMaxFileSize(firstSize);
        Field maxFileSizeField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize actualFirst = (FileSize) maxFileSizeField.get(policy);
        assertEquals("maxFileSize should be set to the first value", firstSize, actualFirst);

        // Act: set a different size and verify the field is updated
        policy.setMaxFileSize(secondSize);
        FileSize actualSecond = (FileSize) maxFileSizeField.get(policy);
        assertEquals("maxFileSize should be updated to the second value", secondSize, actualSecond);
    }
}
