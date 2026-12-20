package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedArchiveRemover_capTotalSize_5_STest {

    /**
     * Verify that {@code TimeBasedArchiveRemover#capTotalSize(Instant)} deletes the
     * oldest files until the total size of the remaining files does not exceed the
     * configured {@code maxTotalSize}.
     */
    @Test
    public void testCapTotalSize() {
        // --- arrange ---------------------------------------------------------
        // Create three mock files with known sizes and timestamps.
        File fileOldest = Mockito.mock(File.class);
        File fileMiddle = Mockito.mock(File.class);
        File fileNewest = Mockito.mock(File.class);

        // sizes (bytes)
        Mockito.when(fileOldest.length()).thenReturn(20L);
        Mockito.when(fileMiddle.length()).thenReturn(30L);
        Mockito.when(fileNewest.length()).thenReturn(50L);

        // timestamps – older files have smaller epoch milli values
        long now = Instant.now().toEpochMilli();
        Mockito.when(fileOldest.lastModified()).thenReturn(now - 3000);
        Mockito.when(fileMiddle.lastModified()).thenReturn(now - 2000);
        Mockito.when(fileNewest.lastModified()).thenReturn(now - 1000);

        // Mock collaborators required by the real TimeBasedArchiveRemover constructor.
        FileNamePattern fileNamePattern = Mockito.mock(FileNamePattern.class);
        RollingCalendar rollingCalendar = Mockito.mock(RollingCalendar.class);

        // Helper subclass that lets us inject the mock file list and capture deletions.
        class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
            private final List<File> filesToReturn;
            final List<File> deleted = new ArrayList<>();

            TestableTimeBasedArchiveRemover(FileNamePattern fnp,
                                            RollingCalendar rc,
                                            List<File> files) {
                super(fnp, rc);
                this.filesToReturn = files;
            }

            @Override
            protected List<File> getFiles(Instant now) {
                // Return the pre‑constructed list; the real implementation would scan a directory.
                return new ArrayList<>(filesToReturn);
            }

            @Override
            protected boolean deleteFile(File file) {
                // Record the deletion instead of touching the real file system.
                deleted.add(file);
                return true;
            }
        }

        List<File> mockFiles = java.util.Arrays.asList(fileOldest, fileMiddle, fileNewest);
        TestableTimeBasedArchiveRemover remover =
                new TestableTimeBasedArchiveRemover(fileNamePattern, rollingCalendar, mockFiles);

        // Set the total‑size cap to 70 bytes (20+30+50 = 100 > 70, so two oldest files must be removed).
        remover.setMaxTotalSize(FileSize.valueOf("70B"));

        // --- act -------------------------------------------------------------
        remover.capTotalSize(Instant.now());

        // --- assert ----------------------------------------------------------
        // The remover should have deleted the two oldest files (20 B and 30 B).
        assertThat("Exactly two files should have been deleted", remover.deleted, hasSize(2));
        assertThat("Oldest file should be deleted", remover.deleted, hasItem(fileOldest));
        assertThat("Middle file should be deleted", remover.deleted, hasItem(fileMiddle));
        // The newest file must remain untouched.
        assertThat("Newest file must not be deleted", remover.deleted, not(hasItem(fileNewest)));
    }
}
