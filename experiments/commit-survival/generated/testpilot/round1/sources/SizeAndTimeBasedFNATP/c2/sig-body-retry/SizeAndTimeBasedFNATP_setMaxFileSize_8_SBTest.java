package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Create a SizeAndTimeBasedFNATP instance (raw type is sufficient for this test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Define a FileSize instance (e.g., 10 MB)
        FileSize expectedSize = new FileSize(10L * 1024L * 1024L); // 10 MB

        // Invoke the method under test
        policy.setMaxFileSize(expectedSize);

        // The class does not expose a public getter for maxFileSize,
        // so we retrieve the value via reflection.
        Field maxFileSizeField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        FileSize actualSize = (FileSize) maxFileSizeField.get(policy);

        // Verify that the internal maxFileSize field was updated.
        assertNotNull("maxFileSize should not be null after setting a value", actualSize);
        assertEquals("maxFileSize should be the same instance that was set", expectedSize, actualSize);
        assertEquals("maxFileSize should have the expected size in bytes",
                expectedSize.getSize(), actualSize.getSize());
    }
}
