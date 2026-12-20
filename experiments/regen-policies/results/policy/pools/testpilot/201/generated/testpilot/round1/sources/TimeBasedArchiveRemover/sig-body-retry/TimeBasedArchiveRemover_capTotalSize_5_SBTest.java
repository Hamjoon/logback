package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.*;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_capTotalSize_5_SBTest {

    /**
     * Test that {@code capTotalSize} deletes the correct files when the accumulated size
     * exceeds {@code totalSizeCap}. The test creates three temporary files with known sizes
     * and arranges the remover to see them in two periods. The expected behaviour is that
     * the second and third files are deleted because the total size (100+80+30 = 210)
     * exceeds the cap of 150 bytes.
     */
    @Test
    public void testCapTotalSize() throws IOException {
        // ----- set up temporary files -------------------------------------------------
        File tempDir = java.nio.file.Files.createTempDirectory("tbar_test").toFile();
        tempDir.deleteOnExit();

        File file1 = new File(tempDir, "file1.log"); // 100 bytes
        File file2 = new File(tempDir, "file2.log"); // 80 bytes
        File file3 = new File(tempDir, "file3.log"); // 30 bytes

        writeBytes(file1, 100);
        writeBytes(file2, 80);
        writeBytes(file3, 30);

        // ----- mock RollingCalendar ---------------------------------------------------
        RollingCalendar rcMock = Mockito.mock(RollingCalendar.class);
        // offset 0 -> instant 0, offset -1 -> instant 1 (newer period)
        Mockito.when(rcMock.getEndOfNextNthPeriod(Mockito.any(Instant.class), Mockito.eq(0)))
                .thenReturn(Instant.ofEpochSecond(0));
        Mockito.when(rcMock.getEndOfNextNthPeriod(Mockito.any(Instant.class), Mockito.eq(-1)))
                .thenReturn(Instant.ofEpochSecond(1));

        // ----- create a concrete remover that overrides the needed hooks -------------
        TestRemover remover = new TestRemover();
        remover.setRc(rcMock);                 // inject mocked calendar
        remover.setMaxHistory(2);               // public setter from ArchiveRemover
        remover.setTotalSizeCap(150L);           // public setter from ArchiveRemover

        // map instants to the files we want to return (already ordered newest‑first)
        remover.mapInstantToFiles(Instant.ofEpochSecond(0), new File[]{file2, file1}); // period 0
        remover.mapInstantToFiles(Instant.ofEpochSecond(1), new File[]{file3});      // period 1

        // ----- invoke the method under test -------------------------------------------
        remover.capTotalSize(Instant.now());

        // ----- verify deletions --------------------------------------------------------
        assertTrue("file1 should remain", file1.exists());
        assertFalse("file2 should have been deleted", file2.exists());
        assertFalse("file3 should have been deleted", file3.exists());

        // ----- verify logged information ------------------------------------------------
        List<String> infos = remover.getInfoMessages();

        // there must be a message that mentions the total removed size (80+30 = 110)
        boolean foundRemovedMsg = infos.stream()
                .anyMatch(msg -> msg.contains("Removed") && msg.contains(new FileSize(110).toString()));
        assertTrue("Info messages should contain total removed size", foundRemovedMsg);

        // there must be a message that mentions successful deletions = 2
        boolean foundSuccessMsg = infos.stream()
                .anyMatch(msg -> msg.matches(".*\\b2\\b.*files on account of totalSizeCap.*"));
        assertTrue("Info messages should mention 2 successful deletions", foundSuccessMsg);
    }

    /** Helper to write a file of exactly {@code size} bytes. */
    private static void writeBytes(File file, int size) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buf = new byte[size];
            fos.write(buf);
        }
        file.deleteOnExit();
    }

    /**
     * Concrete subclass of {@link TimeBasedArchiveRemover} that overrides
     * filesystem‑related methods so the test can control their behaviour.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {

        private final Map<Instant, File[]> instantToFiles = new HashMap<>();
        private final List<String> infoMessages = new ArrayList<>();

        /** Constructor required by {@link TimeBasedArchiveRemover}. */
        TestRemover() {
            // a dummy FileNamePattern is sufficient because we never use it
            super(new FileNamePattern("dummy", null), null);
        }

        /** Allows the test to inject a mocked {@link RollingCalendar}. */
        void setRc(RollingCalendar rc) {
            try {
                java.lang.reflect.Field rcField = TimeBasedArchiveRemover.class.getDeclaredField("rc");
                rcField.setAccessible(true);
                rcField.set(this, rc);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        void mapInstantToFiles(Instant instant, File[] files) {
            instantToFiles.put(instant, files);
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        // -------------------------------------------------------------------------
        // Overridden hooks
        // -------------------------------------------------------------------------

        @Override
        protected File[] getFilesInPeriod(Instant instant) {
            return instantToFiles.getOrDefault(instant, new File[0]);
        }

        @Override
        protected boolean checkAndDeleteFile(File file) {
            // Simulate successful deletion
            return file.delete();
        }

        @Override
        public void addInfo(String msg) {
            // Capture messages for later assertions
            infoMessages.add(msg);
        }
    }
}
