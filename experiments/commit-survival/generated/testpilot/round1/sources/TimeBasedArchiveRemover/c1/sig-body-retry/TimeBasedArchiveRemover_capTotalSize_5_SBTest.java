package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_capTotalSize_5_SBTest {

    /**
     * Verify that {@code capTotalSize(Instant)} deletes files only when the accumulated
     * size would exceed the configured {@code totalSizeCap}. The test creates two temporary
     * files (60 bytes and 50 bytes) and sets the cap to 100 bytes. The first file should be kept,
     * the second one must be deleted.
     */
    @Test
    public void testCapTotalSize() throws Exception {
        // ----- create two temporary files with known sizes -----
        File fileSmall = File.createTempFile("logback-test-small", ".log");
        File fileLarge = File.createTempFile("logback-test-large", ".log");
        writeBytes(fileSmall, 60);
        writeBytes(fileLarge, 50);
        // ensure they exist before the test runs
        assertTrue(fileSmall.exists());
        assertTrue(fileLarge.exists());

        // ----- mock RollingCalendar so that every call returns the same instant -----
        RollingCalendar rc = Mockito.mock(RollingCalendar.class);
        Mockito.when(rc.getEndOfNextNthPeriod(Mockito.any(Instant.class), Mockito.anyInt()))
               .thenAnswer(invocation -> invocation.getArgument(0, Instant.class));

        // ----- prepare a TimeBasedArchiveRemover with controllable behaviour -----
        TestableRemover remover = new TestableRemover(rc);
        remover.setMaxHistory(1);                         // only one period is examined
        remover.setTotalSizeCap(new FileSize(100L));       // 100 bytes cap

        // the remover will return the two files for the (only) period we examine
        remover.setFilesForPeriod(new File[]{fileSmall, fileLarge});

        // ----- invoke the method under test -----
        remover.capTotalSize(Instant.now());

        // ----- verify that only the second (larger) file was deleted -----
        List<File> deleted = remover.getDeletedFiles();
        assertEquals("Exactly one file should have been deleted", 1, deleted.size());
        assertTrue("The deleted file must be the large one", deleted.contains(fileLarge));
        assertTrue("The small file must still exist", fileSmall.exists());

        // clean up the remaining temporary file
        fileSmall.delete();
    }

    /** Utility: write {@code length} zero bytes to {@code file}. */
    private static void writeBytes(File file, int length) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[length];
            fos.write(buffer);
        }
    }

    /**
     * A concrete subclass of {@link TimeBasedArchiveRemover} that lets the test
     * inject the file list returned for a period and records which files are
     * asked to be deleted.
     */
    private static class TestableRemover extends TimeBasedArchiveRemover {
        private File[] filesForPeriod = new File[0];
        private final List<File> deletedFiles = new ArrayList<>();

        /** Constructor that forwards the required arguments to the super‑class. */
        TestableRemover(RollingCalendar rc) {
            // a dummy FileNamePattern – the pattern itself is irrelevant for this test
            super(new FileNamePattern("dummy", null), rc);
        }

        /** Set the files that {@link #getFilesInPeriod(java.time.Instant)} will return. */
        void setFilesForPeriod(File[] files) {
            this.filesForPeriod = files != null ? files.clone() : new File[0];
        }

        /** Retrieve the files that were passed to {@link #checkAndDeleteFile(File)}. */
        List<File> getDeletedFiles() {
            return new ArrayList<>(deletedFiles);
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            // ignore the instant – the test controls the returned array directly
            return filesForPeriod.clone();
        }

        @Override
        protected void descendingSort(File[] files, Instant instant) {
            // no sorting needed for the deterministic test scenario
        }

        @Override
        protected void checkAndDeleteFile(File file) {
            // record the deletion request and actually delete the file
            deletedFiles.add(file);
            file.delete();
        }
    }
}
