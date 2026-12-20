package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_SBTest {

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Create the object under test (raw type is sufficient for this unit test)
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // Define a FileSize instance (e.g., 5 MB)
        FileSize expectedSize = new FileSize(5L * 1024L * 1024L); // 5 MB

        // Invoke the method under test
        fnatp.setMaxFileSize(expectedSize);

        // Use reflection to read the private field 'maxFileSize'
        Field maxFileSizeField = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        Object actualSize = maxFileSizeField.get(fnatp);

        // Verify that the field was correctly updated
        assertSame("maxFileSize should be set to the instance passed to setMaxFileSize",
                expectedSize, actualSize);
    }
}
