package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

/**
 * Tests the protected {@code getFilesInPeriod(Instant)} method of
 * {@link TimeBasedArchiveRemover}. The method is exercised via a small
 * subclass that exposes it as a public method.
 */
public class TimeBasedArchiveRemover_getFilesInPeriod_3_SBTest {

    /** Simple subclass that makes the protected method public for testing. */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        /**
         * Calls the {@link TimeBasedArchiveRemover} constructor with dummy
         * arguments (mocked {@link FileNamePattern} and {@link RollingCalendar}).
         * The real {@code fileNamePattern} will be injected later via reflection.
         */
        public TestableTimeBasedArchiveRemover() {
            super(Mockito.mock(FileNamePattern.class), Mockito.mock(RollingCalendar.class));
        }

        /** Exposes the protected method for the test. */
        public File[] publicGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }
    }

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // -------------------------------------------------
        // 1️⃣  File exists – the method should return it.
        // -------------------------------------------------
        File existingFile = File.createTempFile("logback-test", ".log");
        existingFile.deleteOnExit();

        // Mock a FileNamePattern that resolves any Instant to the path of the existing file.
        FileNamePattern patternForExisting = Mockito.mock(FileNamePattern.class);
        Mockito.when(patternForExisting.convert(Mockito.any())).thenReturn(existingFile.getAbsolutePath());

        TestableTimeBasedArchiveRemover removerWithExisting = new TestableTimeBasedArchiveRemover();

        // Inject the mock pattern via reflection (the field is protected in the real class).
        Field patternField = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(removerWithExisting, patternForExisting);

        File[] resultWhenExists = removerWithExisting.publicGetFilesInPeriod(Instant.now());

        assertNotNull("Result must not be null", resultWhenExists);
        assertEquals("Should return exactly one file", 1, resultWhenExists.length);
        assertEquals("Returned file must be the existing one",
                existingFile.getAbsolutePath(),
                resultWhenExists[0].getAbsolutePath());

        // -------------------------------------------------
        // 2️⃣  File does NOT exist – the method should return an empty array.
        // -------------------------------------------------
        File nonExistingFile = new File(existingFile.getParentFile(),
                "nonexistent-" + System.nanoTime());
        assertFalse("The file must not exist on disk", nonExistingFile.exists());

        FileNamePattern patternForMissing = Mockito.mock(FileNamePattern.class);
        Mockito.when(patternForMissing.convert(Mockito.any())).thenReturn(nonExistingFile.getAbsolutePath());

        TestableTimeBasedArchiveRemover removerWithMissing = new TestableTimeBasedArchiveRemover();
        patternField.set(removerWithMissing, patternForMissing);

        File[] resultWhenMissing = removerWithMissing.publicGetFilesInPeriod(Instant.now());

        assertNotNull("Result must not be null", resultWhenMissing);
        assertEquals("Should return an empty array when the file does not exist", 0, resultWhenMissing.length);
    }
}
