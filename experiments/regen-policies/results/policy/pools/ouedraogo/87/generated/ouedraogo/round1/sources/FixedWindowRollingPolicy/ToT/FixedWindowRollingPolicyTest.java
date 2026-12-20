package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FixedWindowRollingPolicy}.
 *
 * The tests are written by three “experts” – each contributes one test per
 * public method, then the suite is assembled.  The implementation avoids any
 * mocking of Logback library types (as required) and uses only the public
 * API that appears in the supplied source code.
 */
public class FixedWindowRollingPolicyTest {

    private File tmpDir;

    /**
     * Helper subclass that bypasses the parent‑appender plumbing.
     * It supplies a deterministic active file name and a non‑prudent mode.
     */
    private static class TestPolicy extends FixedWindowRollingPolicy {
        private final String activeFileName;
        private final boolean prudent;

        TestPolicy(String activeFileName, boolean prudent) {
            this.activeFileName = activeFileName;
            this.prudent = prudent;
        }

        @Override
        public String getParentsRawFileProperty() {
            return activeFileName;
        }

        @Override
        public boolean isParentPrudent() {
            return prudent;
        }
    }

    @Before
    public void setUp() throws IOException {
        tmpDir = new File(System.getProperty("java.io.tmpdir"),
                "fwrp-test-" + System.nanoTime());
        assertTrue("Unable to create temp directory", tmpDir.mkdirs());
    }

    @After
    public void tearDown() {
        deleteRecursively(tmpDir);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Expert 1 – basic successful start with the default (no compression) mode.
     */
    @Test
    public void testStartSuccessDefaultMode() {
        String activeFile = new File(tmpDir, "active.log").getAbsolutePath();
        TestPolicy policy = new TestPolicy(activeFile, false);
        policy.setFileNamePattern("test-%i.log"); // triggers determineCompressionMode()
        policy.start();

        assertTrue("Policy should be marked as started", policy.isStarted());

        // default compression mode is NONE
        assertEquals("Compression mode should be NONE",
                CompressionMode.NONE, policy.getCompressionMode());

        // maxIndex should stay at the default (7) because we did not change it
        assertEquals(7, policy.getMaxIndex());
        assertEquals(1, policy.getMinIndex());

        // compressor must be instantiated even for NONE mode
        assertNotNull("Compressor must be non‑null after start()", getCompressor(policy));
    }

    /**
     * Expert 2 – start with a ZIP pattern; verifies that the ZIP‑specific
     * {@code zipEntryFileNamePattern} is created.
     */
    @Test
    public void testStartWithZipPatternCreatesZipEntryPattern() {
        String activeFile = new File(tmpDir, "active.log").getAbsolutePath();
        TestPolicy policy = new TestPolicy(activeFile, false);
        policy.setFileNamePattern("archive-%i.zip");
        policy.start();

        assertTrue(policy.isStarted());
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());

        // zipEntryFileNamePattern is a protected field, accessible because
        // the test lives in the same package.
        FileNamePattern zipPattern = policy.zipEntryFileNamePattern;
        assertNotNull("zipEntryFileNamePattern must be set for ZIP mode", zipPattern);
        assertTrue("ZIP pattern must contain a date token",
                zipPattern.getPattern().contains("%d{"+FixedWindowRollingPolicy.ZIP_ENTRY_DATE_PATTERN+"}"));
    }

    /**
     * Expert 3 – start fails when the {@code FileNamePattern} property is missing.
     */
    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenFileNamePatternNotSet() {
        String activeFile = new File(tmpDir, "active.log").getAbsolutePath();
        TestPolicy policy = new TestPolicy(activeFile, false);
        // deliberately NOT calling setFileNamePattern
        policy.start(); // should throw IllegalStateException with FNP_NOT_SET message
    }

    /**
     * Expert 1 – start fails when the parent file property is not set.
     */
    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenParentFileNotSet() {
        TestPolicy policy = new TestPolicy(null, false);
        policy.setFileNamePattern("test-%i.log");
        policy.start(); // should throw because getParentsRawFileProperty() returns null
    }

    /**
     * Expert 2 – start corrects a maxIndex that is smaller than minIndex.
     */
    @Test
    public void testStartAdjustsMaxIndexWhenSmallerThanMinIndex() {
        String activeFile = new File(tmpDir, "active.log").getAbsolutePath();
        TestPolicy policy = new TestPolicy(activeFile, false);
        policy.setFileNamePattern("test-%i.log");
        policy.setMinIndex(5);
        policy.setMaxIndex(3); // intentionally wrong
        policy.start();

        assertEquals("maxIndex should be adjusted to equal minIndex",
                policy.getMinIndex(), policy.getMaxIndex());
    }

    /**
     * Expert 3 – start reduces an excessively large window.
     */
    @Test
    public void testStartReducesLargeWindow() {
        String activeFile = new File(tmpDir, "active.log").getAbsolutePath();
        TestPolicy policy = new TestPolicy(activeFile, false);
        policy.setFileNamePattern("test-%i.log");
        policy.setMinIndex(1);
        policy.setMaxIndex(50); // far larger than MAX_WINDOW_SIZE (20)
        policy.start();

        int expectedMax = policy.getMinIndex() + FixedWindowRollingPolicy.MAX_WINDOW_SIZE;
        assertEquals("maxIndex should be reduced to minIndex + MAX_WINDOW_SIZE",
                expectedMax, policy.getMaxIndex());
    }

    /**
     * Expert 1 – rollover with NONE compression; checks proper renaming and deletion.
     */
    @Test
    public void testRolloverRenamesFilesNoCompression() throws Exception {
        // Prepare active file and two older files (index 1 and 2)
        String activePath = new File(tmpDir, "current.log").getAbsolutePath();
        createEmptyFile(activePath);
        String pattern = new File(tmpDir, "log-%i.txt").getAbsolutePath();
        // Files that will be renamed
        createEmptyFile(replaceIndex(pattern, 1));
        createEmptyFile(replaceIndex(pattern, 2));

        TestPolicy policy = new TestPolicy(activePath, false);
        policy.setFileNamePattern(pattern);
        policy.setMinIndex(1);
        policy.setMaxIndex(3); // window size = 3
        policy.start();

        policy.rollover();

        // After rollover:
        // - log-3.txt should be the former log-2.txt
        // - log-2.txt should be the former log-1.txt
        // - log-1.txt should be the former active file (renamed)
        assertTrue("log-3.txt must exist", new File(replaceIndex(pattern, 3)).exists());
        assertTrue("log-2.txt must exist", new File(replaceIndex(pattern, 2)).exists());
        assertTrue("log-1.txt must exist", new File(replaceIndex(pattern, 1)).exists());

        // The original file that held the highest index (log-3.txt) must have been deleted before renaming.
        // Since we never created it, we just verify that no extra file remains.
        File[] files = tmpDir.listFiles();
        assertEquals("Exactly three rolled files should exist", 3, files.length);
    }

    /**
     * Expert 2 – rollover with GZ compression; verifies that the compressed file appears.
     */
    @Test
    public void testRolloverWithGzCompression() throws Exception {
        String activePath = new File(tmpDir, "active.log").getAbsolutePath();
        createEmptyFile(activePath);

        String pattern = new File(tmpDir, "log-%i.gz").getAbsolutePath();

        TestPolicy policy = new TestPolicy(activePath, false);
        policy.setFileNamePattern(pattern);
        policy.setMinIndex(1);
        policy.setMaxIndex(2);
        policy.start();

        // The compression mode should be GZ
        assertEquals(CompressionMode.GZ, policy.getCompressionMode());

        policy.rollover();

        // After rollover we expect a compressed file named log-1.gz
        File compressed = new File(replaceIndex(pattern, 1));
        assertTrue("Compressed file log-1.gz must exist after rollover", compressed.exists());

        // The original active file should have been removed (compressed)
        assertFalse("Active file should be gone after compression", new File(activePath).exists());
    }

    /**
     * Expert 3 – rollover does nothing when maxIndex < 0 (edge case).
     */
    @Test
    public void testRolloverWithNegativeMaxIndexDoesNothing() throws Exception {
        String activePath = new File(tmpDir, "active.log").getAbsolutePath();
        createEmptyFile(activePath);

        String pattern = new File(tmpDir, "log-%i.log").getAbsolutePath();

        TestPolicy policy = new TestPolicy(activePath, false);
        policy.setFileNamePattern(pattern);
        policy.setMinIndex(1);
        policy.setMaxIndex(-1); // negative maxIndex
        policy.start();

        policy.rollover();

        // No renaming should have happened; only the active file remains.
        assertTrue("Active file must still exist", new File(activePath).exists());
        assertEquals("No rolled files should be created", 0,
                tmpDir.listFiles((dir, name) -> name.matches("log-\\d+\\.log")).length);
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                      */
    /* --------------------------------------------------------------------- */

    private void createEmptyFile(String path) throws IOException {
        File f = new File(path);
        assertTrue("Failed to create file: " + path, f.createNewFile());
    }

    /**
     * Replaces the %i token in a pattern with the supplied integer.
     * The pattern used in the tests already contains the token as a literal
     * “%i”.
     */
    private String replaceIndex(String pattern, int index) {
        return pattern.replace("%i", Integer.toString(index));
    }

    /**
     * Retrieves the {@link Compressor} field from the policy via reflection.
     */
    private Compressor getCompressor(FixedWindowRollingPolicy policy) {
        try {
            java.lang.reflect.Field f = FixedWindowRollingPolicy.class.getDeclaredField("compressor");
            f.setAccessible(true);
            return (Compressor) f.get(policy);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
