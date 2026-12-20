package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_STest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Arrange: create the policy instance and a FileSize value
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        FileSize size = FileSize.valueOf("10MB"); // 10 * 1024 * 1024 bytes

        // Act: invoke the method under test
        fnatp.setMaxFileSize(size);

        // Assert: use reflection to verify the private fields were updated correctly
        // 1. Verify the maxFileSize field holds the same FileSize instance (or an equal one)
        Field maxFileSizeField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        Object maxFileSizeValue = maxFileSizeField.get(fnatp);
        assertNotNull("maxFileSize should not be null after setMaxFileSize", maxFileSizeValue);
        assertTrue("maxFileSize should be of type FileSize", maxFileSizeValue instanceof FileSize);
        assertEquals("maxFileSize should match the value passed to setMaxFileSize",
                size.getSize(), ((FileSize) maxFileSizeValue).getSize());

        // 2. Verify the derived maxFileSizeInBytes field reflects the same size in bytes
        Field maxFileSizeInBytesField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSizeInBytes");
        maxFileSizeInBytesField.setAccessible(true);
        long maxFileSizeInBytes = (Long) maxFileSizeInBytesField.get(fnatp);
        assertEquals("maxFileSizeInBytes should equal the size in bytes of the FileSize argument",
                size.getSize(), maxFileSizeInBytes);
    }
}
