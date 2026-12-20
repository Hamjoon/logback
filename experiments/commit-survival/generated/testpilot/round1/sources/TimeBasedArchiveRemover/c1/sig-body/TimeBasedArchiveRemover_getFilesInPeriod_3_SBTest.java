package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_SBTest {

    /**
     * A thin concrete subclass that makes the protected {@code getFilesInPeriod}
     * method visible for the test.
     */
    private static class TestableRemover extends TimeBasedArchiveRemover {
        public File[] getFilesInPeriodPublic(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        // Use the real implementation of file existence check – this allows us to
        // rely on the actual file system for the two scenarios we test.
        @Override
        protected boolean fileExistsAndIsFile(File file) {
            return file != null && file.isFile();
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
        FileNamePattern mockPattern = org.mockito.Mockito.mock(FileNamePattern.class);
        org.mockito.Mockito.when(mockPattern.convert(instant)).thenReturn(existingFile.getAbsolutePath());

        // --------------------------------------------------------------------
        // 3. Create the remover and inject the mock pattern via reflection.
        // --------------------------------------------------------------------
        TestableRemover remover = new TestableRemover();
        Field patternField = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(remover, mockPattern);

        // --------------------------------------------------------------------
        // 4. Verify that the method returns the existing file.
        // --------------------------------------------------------------------
        File[] result = remover.getFilesInPeriodPublic(instant);
        assertNotNull("Result must not be null", result);
        assertEquals("Exactly one file should be returned for an existing file", 1, result.length);
        assertEquals("Returned file must be the temporary file", existingFile.getAbsolutePath(),
                result[0].getAbsolutePath());

        // --------------------------------------------------------------------
        // 5. Now test the case where the file does NOT exist.
        // --------------------------------------------------------------------
        // Prepare a path that does not exist.
        String nonExistingPath = existingFile.getParent() + File.separator + "non‑existent‑" + System.nanoTime() + ".log";
        org.mockito.Mockito.when(mockPattern.convert(instant)).thenReturn(nonExistingPath);

        File[] emptyResult = remover.getFilesInPeriodPublic(instant);
        assertNotNull("Result must not be null even when no file matches", emptyResult);
        assertEquals("Result should be an empty array when the file does not exist", 0, emptyResult.length);
    }
}
