package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_SBTest {

    /**
     * Verifies that {@link TimeBasedArchiveRemover#getFilesInPeriod(java.time.Instant)} returns
     * an array containing the file when the resolved file exists and an empty array when it does not.
     */
    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // a real temporary file that definitely exists
        File existingFile = File.createTempFile("logback-test-", ".log");
        existingFile.deleteOnExit();

        // mock FileNamePattern – this is the type expected by TimeBasedArchiveRemover
        @SuppressWarnings("unchecked")
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        // make the pattern return the absolute path of the existing file
        Mockito.when(mockPattern.convert(Mockito.any(Instant.class)))
                .thenReturn(existingFile.getAbsolutePath());

        // mock RollingCalendar – it is not used by the method under test
        RollingCalendar mockCalendar = Mockito.mock(RollingCalendar.class);

        // a concrete subclass that exposes the protected method
        class TestRemover extends TimeBasedArchiveRemover {
            TestRemover() {
                super(mockPattern, mockCalendar);
            }

            // expose the protected method for the test
            File[] invokeGetFilesInPeriod(Instant instant) {
                return getFilesInPeriod(instant);
            }
        }

        TestRemover remover = new TestRemover();
        Instant now = Instant.now();

        // ----- act & assert (existing file) ------------------------------------

        File[] resultWhenExists = remover.invokeGetFilesInPeriod(now);
        assertNotNull("Result must not be null", resultWhenExists);
        assertEquals("Should return exactly one file when it exists", 1, resultWhenExists.length);
        assertEquals("Returned file should be the existing file",
                existingFile.getAbsolutePath(),
                resultWhenExists[0].getAbsolutePath());

        // ----- act & assert (non‑existing file) ---------------------------------

        // re‑program the mock to return a path that does not exist
        String nonExistingPath = existingFile.getAbsolutePath() + ".doesNotExist";
        Mockito.when(mockPattern.convert(Mockito.any(Instant.class))).thenReturn(nonExistingPath);

        File[] resultWhenMissing = remover.invokeGetFilesInPeriod(now);
        assertNotNull("Result must not be null", resultWhenMissing);
        assertEquals("Should return an empty array when the file does not exist", 0, resultWhenMissing.length);
    }
}
