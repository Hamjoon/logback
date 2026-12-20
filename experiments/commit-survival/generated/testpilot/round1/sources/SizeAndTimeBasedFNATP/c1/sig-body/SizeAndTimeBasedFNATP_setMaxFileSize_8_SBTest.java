package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Create the policy instance (generic type is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Verify the initial state (maxFileSize should be null)
        Field maxFileSizeField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        assertNull("maxFileSize should be null before any setter call", maxFileSizeField.get(policy));

        // First size assignment
        FileSize firstSize = new FileSize(5L * 1024 * 1024); // 5 MB
        policy.setMaxFileSize(firstSize);
        assertEquals("maxFileSize should be set to firstSize", firstSize, maxFileSizeField.get(policy));

        // Change to a different size and verify the field updates
        FileSize secondSize = new FileSize(10L * 1024 * 1024); // 10 MB
        policy.setMaxFileSize(secondSize);
        assertEquals("maxFileSize should be updated to secondSize", secondSize, maxFileSizeField.get(policy));

        // Setting null should result in a null field (the setter does not guard against null)
        policy.setMaxFileSize(null);
        assertNull("maxFileSize should be null after setting null", maxFileSizeField.get(policy));
    }
}
