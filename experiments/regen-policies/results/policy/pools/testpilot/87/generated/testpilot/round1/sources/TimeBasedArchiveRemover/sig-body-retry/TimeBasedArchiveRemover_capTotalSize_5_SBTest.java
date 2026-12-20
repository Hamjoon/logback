package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.RollingCalendar;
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
     * A concrete {@link TimeBasedArchiveRemover} that lets the test control all
     * external interactions (file discovery, sorting and deletion) and records
     * the messages that would be sent to the {@code ContextAwareBase}.
     */
    private static class TestableRemover extends TimeBasedArchiveRemover {

        private final List<String> infoMessages = new ArrayList<>();
        private final List<File> deletedFiles = new ArrayList<>();
        private final File[] filesToReturn;

        TestableRemover(FileNamePattern fnp, RollingCalendar rc, File[] filesToReturn) {
            super(fnp, rc);                     // invoke the required constructor
            // configure the remover for the test scenario
            setMaxHistory(1);                  // we only need a single period
            setTotalSizeCap(new FileSize(100L)); // 100 bytes cap for the test
            this.filesToReturn = filesToReturn;
        }

        /** Capture the info messages instead of sending them to the real context. */
        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        /** Return the same file array for every period (the test only uses one period). */
        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return filesToReturn.clone(); // defensive copy
        }

        /** No sorting – keep the order supplied by the test. */
        @Override
        protected void descendingSort(File[] files, Instant instant) {
            // intentionally left blank
        }

        /** Record the file that the remover tried to delete and pretend the deletion succeeded. */
        @Override
        protected boolean checkAndDeleteFile(File f) throws IOException {
            deletedFiles.add(f);
            return true; // simulate successful deletion
        }

        /** Helpers for the assertions. */
        List<String> getInfoMessages() {
            return infoMessages;
        }

        List<File> getDeletedFiles() {
            return deletedFiles;
        }
    }

    @Test
    public void testCapTotalSize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create two temporary files with known sizes (60 bytes and 50 bytes)
        // -----------------------------------------------------------------
        File fileSmall = File.createTempFile("small", ".log");
        File fileLarge = File.createTempFile("large", ".log");
        try (FileOutputStream out = new FileOutputStream(fileSmall)) {
            out.write(new byte[60]); // 60 bytes
        }
        try (FileOutputStream out = new FileOutputStream(fileLarge)) {
            out.write(new byte[50]); // 50 bytes
        }

        // -----------------------------------------------------------------
        // 2. Mock the RollingCalendar – its value is irrelevant for this test
        // -----------------------------------------------------------------
        RollingCalendar rcMock = Mockito.mock(RollingCalendar.class);
        Mockito.when(rcMock.getEndOfNextNthPeriod(Mockito.any(Instant.class), Mockito.anyInt()))
                .thenReturn(Instant.now());

        // -----------------------------------------------------------------
        // 3. Mock the FileNamePattern – we never let the superclass use it
        // -----------------------------------------------------------------
        FileNamePattern fnpMock = Mockito.mock(FileNamePattern.class);

        // -----------------------------------------------------------------
        // 4. Build the remover. The order of files matters: the first file
        //    (60 bytes) does NOT exceed the cap, the second (50 bytes) does.
        // -----------------------------------------------------------------
        File[] filesInPeriod = new File[]{fileSmall, fileLarge};
        TestableRemover remover = new TestableRemover(fnpMock, rcMock, filesInPeriod);

        // -----------------------------------------------------------------
        // 5. Invoke the method under test
        // -----------------------------------------------------------------
        remover.capTotalSize(Instant.now());

        // -----------------------------------------------------------------
        // 6. Verify that only the second (large) file was attempted for deletion
        // -----------------------------------------------------------------
        List<File> deleted = remover.getDeletedFiles();
        assertEquals("Exactly one file should have been deleted", 1, deleted.size());
        assertEquals("The deleted file must be the large one", fileLarge, deleted.get(0));

        // -----------------------------------------------------------------
        // 7. Verify the logged messages
        // -----------------------------------------------------------------
        List<String> infos = remover.getInfoMessages();

        // a) there must be a message that announces the deletion
        boolean deletionMsgFound = infos.stream()
                .anyMatch(m -> m.contains("Deleting [") && m.contains(fileLarge.getPath()));
        assertTrue("Deletion info message should be present", deletionMsgFound);

        // b) the final summary must report one successful deletion and the correct size
        String expectedSize = new FileSize(fileLarge.length()).toString();
        boolean summaryFound = infos.stream()
                .anyMatch(m -> m.contains("Removed") && m.contains(expectedSize) && m.contains("1 files"));
        assertTrue("Summary info message should report one successful deletion", summaryFound);
    }
}
