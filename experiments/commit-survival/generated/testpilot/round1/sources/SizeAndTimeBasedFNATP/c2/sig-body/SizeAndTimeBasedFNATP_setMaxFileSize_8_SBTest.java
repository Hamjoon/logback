package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_SBTest {

    @Test
    public void testSetMaxFileSize() {
        // Create a SizeAndTimeBasedFNATP instance (raw type is sufficient for this test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Define a FileSize instance (e.g., 10 MB)
        FileSize expectedSize = new FileSize(10L * 1024L * 1024L); // 10 MB

        // Invoke the method under test
        policy.setMaxFileSize(expectedSize);

        // Verify that the internal maxFileSize field was updated.
        // SizeAndTimeBasedFNATP provides a public getter for this field.
        FileSize actualSize = policy.getMaxFileSize();

        assertNotNull("maxFileSize should not be null after setting a value", actualSize);
        assertEquals("maxFileSize should be the same instance that was set", expectedSize, actualSize);
        assertEquals("maxFileSize should have the expected size in bytes", expectedSize.getSize(), actualSize.getSize());
    }
}
