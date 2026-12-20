package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_capTotalSize_5_SBTest {

    /**
     * A thin test‑double of {@link TimeBasedArchiveRemover} that lets us inject
     * the file set, capture the log messages and record deletions.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        private File[] filesToReturn;
        private final List<String> infoMessages = new ArrayList<>();
        private final List<File> deletedFiles = new ArrayList<>();

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern,
                                       RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        void setFilesToReturn(File[] files) {
            this.filesToReturn = files;
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        List<File> getDeletedFiles() {
            return deletedFiles;
        }

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            // ignore the instant – we always return the same array
            return filesToReturn != null ? filesToReturn.clone() : new File[0];
        }

        // we do not override descendingSort – we rely on the real implementation
        // and control the file timestamps in the test so that the order is as we need.

        @Override
        protected void checkAndDeleteFile(File f) {
            // let the real implementation try to delete the file
            super.checkAndDeleteFile(f);
            // record the file if it no longer exists (i.e. deletion succeeded)
            if (!f.exists()) {
                deletedFiles.add(f);
            }
        }

        @Override
        public void addInfo(String msg) {
            // capture the info messages for later verification
            infoMessages.add(msg);
        }

        // expose the public setters of the super‑class so the test can configure them
        @Override
        public void setMaxHistory(int maxHistory) {
            super.setMaxHistory(maxHistory);
        }

        @Override
        public void setTotalSizeCap(FileSize cap) {
            super.setTotalSizeCap(cap);
        }
    }

    @Test
    public void testCapTotalSize() throws IOException {
        // -----------------------------------------------------------------
        // 1. Create three temporary files with known sizes
        // -----------------------------------------------------------------
        File dir = new File(System.getProperty("java.io.tmpdir"), "tbar_test");
        assertTrue(dir.mkdirs() || dir.isDirectory());

        File f1 = new File(dir, "file1.log");
        File f2 = new File(dir, "file2.log");
        File f3 = new File(dir, "file3.log");

        writeBytes(f1, 400); // 400 bytes
        writeBytes(f2, 300); // 300 bytes
        writeBytes(f3, 200); // 200 bytes

        // set timestamps so that f1 is newest, then f2, then f3
        Instant now = Instant.now();
        f1.setLastModified(now.toEpochMilli());
        f2.setLastModified(now.minusSeconds(10).toEpochMilli());
        f3.setLastModified(now.minusSeconds(20).toEpochMilli());

        // -----------------------------------------------------------------
        // 2. Prepare the remover test double
        // -----------------------------------------------------------------
        FileNamePattern mockFnp = Mockito.mock(FileNamePattern.class);
        RollingCalendar mockRc = Mockito.mock(RollingCalendar.class);
        // make getEndOfNextNthPeriod return the supplied instant unchanged
        Mockito.when(mockRc.getEndOfNextNthPeriod(Mockito.any(Instant.class), Mockito.anyInt()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TestableTimeBasedArchiveRemover remover =
                new TestableTimeBasedArchiveRemover(mockFnp, mockRc);
        remover.setMaxHistory(1);                     // only one period is examined
        remover.setTotalSizeCap(new FileSize(500));   // cap = 500 bytes
        remover.setFilesToReturn(new File[]{f1, f2, f3});

        // -----------------------------------------------------------------
        // 3. Execute the method under test
        // -----------------------------------------------------------------
        remover.capTotalSize(now);

        // -----------------------------------------------------------------
        // 4. Verify the expected deletions and log output
        // -----------------------------------------------------------------
        // f1 should remain, f2 and f3 should be gone
        assertTrue("file1 must exist", f1.exists());
        assertFalse("file2 must have been deleted", f2.exists());
        assertFalse("file3 must have been deleted", f3.exists());

        // The remover should have recorded exactly the two deletions
        List<File> deleted = remover.getDeletedFiles();
        assertEquals("Two files should have been deleted", 2, deleted.size());
        assertTrue(deleted.contains(f2));
        assertTrue(deleted.contains(f3));

        // The final info message must contain the total removed size (300+200 = 500)
        List<String> infos = remover.getInfoMessages();
        assertFalse("Info messages should have been recorded", infos.isEmpty());
        String lastInfo = infos.get(infos.size() - 1);
        assertTrue("Final info must mention removed size 500",
                lastInfo.contains(new FileSize(500).toString()));
    }

    /** Utility that writes exactly {@code length} zero bytes to {@code file}. */
    private static void writeBytes(File file, int length) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[1024];
            int remaining = length;
            while (remaining > 0) {
                int toWrite = Math.min(remaining, buffer.length);
                fos.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
    }
}
