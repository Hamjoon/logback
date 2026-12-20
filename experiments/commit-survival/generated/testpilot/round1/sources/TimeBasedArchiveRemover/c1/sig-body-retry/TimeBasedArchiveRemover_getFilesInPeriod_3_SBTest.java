package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import java.io.File;
import java.time.Instant;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_SBTest {

    /**
     * A thin concrete subclass that makes the protected {@code getFilesInPeriod}
     * method visible for the test.
     */
    private static class TestableRemover extends TimeBasedArchiveRemover {
        TestableRemover(FileNamePattern fileNamePattern, RollingCalendar rollingCalendar) {
            super(fileNamePattern, rollingCalendar);
        }

        public File[] getFilesInPeriodPublic(Instant instant) {
            return super.getFilesInPeriod(instant);
        }
    }

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // --------------------------------------------------------------------
        // 1. Set‑up a temporary file that really exists on disk.
        // --------------------------------------------------------------------
        File existingFile = File.createTempFile("logback-test-", ".log");
        existingFile.deleteOnExit();
        Instant instant = Instant.now();

        // --------------------------------------------------------------------
        // 2. Mock a FileNamePattern that will return the absolute path of the
        //    temporary file when asked to convert the given instant.
        // --------------------------------------------------------------------
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convert(instant)).thenReturn(existingFile.getAbsolutePath());

        // --------------------------------------------------------------------
        // 3. Mock a RollingCalendar – its behaviour is irrelevant for this test.
        // --------------------------------------------------------------------
        RollingCalendar mockCalendar = mock(RollingCalendar.class);

        // --------------------------------------------------------------------
        // 4. Create the remover with the mocked collaborators.
        // --------------------------------------------------------------------
        TestableRemover remover = new TestableRemover(mockPattern, mockCalendar);

        // --------------------------------------------------------------------
        // 5. Verify that the method returns the existing file.
        // --------------------------------------------------------------------
        File[] result = remover.getFilesInPeriodPublic(instant);
        assertNotNull("Result must not be null", result);
        assertEquals("Exactly one file should be returned for an existing file", 1, result.length);
        assertEquals("Returned file must be the temporary file",
                existingFile.getAbsolutePath(),
                result[0].getAbsolutePath());

        // --------------------------------------------------------------------
        // 6. Now test the case where the file does NOT exist.
        // --------------------------------------------------------------------
        String nonExistingPath = existingFile.getParent() + File.separator
                + "non-existent-" + System.nanoTime() + ".log";
        when(mockPattern.convert(instant)).thenReturn(nonExistingPath);

        File[] emptyResult = remover.getFilesInPeriodPublic(instant);
        assertNotNull("Result must not be null even when no file matches", emptyResult);
        assertEquals("Result should be an empty array when the file does not exist", 0, emptyResult.length);
    }
}
