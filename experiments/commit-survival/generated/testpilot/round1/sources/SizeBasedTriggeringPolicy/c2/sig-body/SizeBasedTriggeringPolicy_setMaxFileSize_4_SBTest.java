package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setMaxFileSize_4_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create a policy instance and a FileSize to set
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        FileSize expectedSize = new FileSize(12345L); // 12 345 bytes

        // Act: invoke the method under test
        policy.setMaxFileSize(expectedSize);

        // Assert: the private field 'maxFileSize' must now reference the same object
        Field maxFileSizeField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        Object actual = maxFileSizeField.get(policy);

        assertSame("setMaxFileSize should store the exact FileSize instance provided", expectedSize, actual);
    }
}
