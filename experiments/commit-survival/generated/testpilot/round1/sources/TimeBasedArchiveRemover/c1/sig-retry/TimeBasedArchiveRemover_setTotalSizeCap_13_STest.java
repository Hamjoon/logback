package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.RollingCalendar;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setTotalSizeCap_13_STest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create the required constructor arguments
        ContextBase context = new ContextBase();
        // a simple pattern – the actual pattern does not matter for this test
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        RollingCalendar rollingCalendar = new RollingCalendar();

        // Act: instantiate the remover with the proper constructor
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Act: set a specific total size cap
        long expectedCap = 12_345_678L; // 12 MB + some bytes
        remover.setTotalSizeCap(expectedCap);

        // Assert 1: the private long field `totalSizeCap` must contain the value we set
        Field totalSizeCapField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        long actualCap = totalSizeCapField.getLong(remover);
        assertEquals("The totalSizeCap field should be updated by setTotalSizeCap()", expectedCap, actualCap);

        // Assert 2: the helper FileSize field (if present) must reflect the same size
        // The source code creates a FileSize instance named `totalSizeCapFileSize`.
        // If the field does not exist (different Logback version), the test will simply skip this check.
        try {
            Field fileSizeField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCapFileSize");
            fileSizeField.setAccessible(true);
            Object fileSizeObj = fileSizeField.get(remover);
            assertNotNull("totalSizeCapFileSize should not be null after setting the cap", fileSizeObj);
            assertTrue("totalSizeCapFileSize should be of type FileSize", fileSizeObj instanceof FileSize);
            FileSize fileSize = (FileSize) fileSizeObj;
            assertEquals("FileSize instance should hold the same size as the long cap", expectedCap, fileSize.getSize());
        } catch (NoSuchFieldException ignored) {
            // The field is not present in this Logback version – the primary contract (the long field) has already been verified.
        }
    }
}
