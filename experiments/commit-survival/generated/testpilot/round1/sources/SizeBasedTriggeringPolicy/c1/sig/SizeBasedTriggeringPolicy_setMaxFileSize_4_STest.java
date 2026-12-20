package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setMaxFileSize_4_STest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // create a policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // obtain the private field that stores the max file size
        Field maxFileSizeField = SizeBasedTriggeringPolicy.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);

        // 1. set a non‑null FileSize and verify the field is updated
        FileSize size = FileSize.valueOf("10MB");
        policy.setMaxFileSize(size);
        Object fieldValue = maxFileSizeField.get(policy);
        assertSame("maxFileSize should be the same instance that was set", size, fieldValue);

        // 2. set null and verify the field becomes null
        policy.setMaxFileSize(null);
        fieldValue = maxFileSizeField.get(policy);
        assertNull("maxFileSize should be null after setting null", fieldValue);
    }
}
