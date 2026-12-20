package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.ListStatusManager;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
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
 * The tests cover:
 * <ul>
 *   <li>Normal start‑up with a valid file name pattern.</li>
 *   <li>Failure cases when mandatory configuration is missing.</li>
 *   <li>Automatic correction of {@code maxIndex}/{@code minIndex} values.</li>
 *   <li>Rollover behaviour in the default (no‑compression) mode.</li>
 *   <li>Accessor methods.</li>
 * </ul>
 *
 * Real objects are used – no Mockito stubs are created for Logback classes.
 */
public class FixedWindowRollingPolicyTest {

    private FixedWindowRollingPolicy policy;
    private ContextBase context;
    private ListStatusManager statusManager;
    private File tempDir;
    private FileAppender<Object> parentAppender;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will hold all test files.
        tempDir = File.createTempFile("fwrp-test-", "");
        assertTrue(tempDir.delete());
        assertTrue(tempDir.mkdir());

        // Initialise Logback context and status manager.
        context = new ContextBase();
        statusManager = new ListStatusManager();
        context.setStatusManager(statusManager);

        // Prepare a simple FileAppender that will act as the parent of the policy.
        parentAppender = new FileAppender<>();
        parentAppender.setContext(context);
        // The active file will be created inside the temp directory.
        parentAppender.setFile(new File(tempDir, "active.log").getAbsolutePath());
        parentAppender.start();

        // Instantiate the policy and wire it with the context and parent.
        policy = new FixedWindowRollingPolicy();
        policy.setContext(context);
        policy.setParent(parentAppender);
    }

    @After
    public void tearDown() {
        // Clean up all files created during the test run.
        deleteRecursively(tempDir);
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
     * Helper that configures the policy with a simple integer‑token pattern
     * and starts it. The pattern does not request compression.
     */
    private void startPolicyWithPattern(String pattern) {
        policy.setFileNamePattern(pattern);
        policy.start();
        assertTrue("Policy should be started", policy.isStarted());
    }

    @Test
    public void testStartWithValidPatternAndParentFile() {
        // pattern contains an integer token (%i) – required for FixedWindowRollingPolicy
        startPolicyWithPattern(new File(tempDir, "log.%i").getAbsolutePath());

        // Verify that the internal FileNamePattern was created correctly.
        FileNamePattern fnp = policy.fileNamePattern; // package‑private for test visibility
        assertNotNull(fnp);
        assertNotNull(fnp.getIntegerTokenConverter());

        // Verify default index values.
        assertEquals(1, policy.getMinIndex());
        assertEquals(7, policy.getMaxIndex());

        // Active file name must be the parent's raw file property.
        assertEquals(parentAppender.getFile(), policy.getActiveFileName());
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenFileNamePatternNotSet() {
        // Do NOT set a file name pattern – start() must throw.
        policy.start();
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenParentFileNotSet() {
        // Remove the parent file property (simulating a mis‑configured appender).
        parentAppender.stop(); // clears the file property
        policy.setFileNamePattern(new File(tempDir, "log.%i").getAbsolutePath());
        policy.start();
    }

    @Test
    public void testMaxIndexSmallerThanMinIndexIsAdjusted() {
        policy.setMinIndex(5);
        policy.setMaxIndex(3);
        startPolicyWithPattern(new File(tempDir, "log.%i").getAbsolutePath());

        // After start the policy should have corrected maxIndex to be equal to minIndex.
        assertEquals(5, policy.getMaxIndex());
        assertEquals(5, policy.getMinIndex());

        // The correction should have produced a WARN status entry.
        boolean warnFound = statusManager.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.WARN);
        assertTrue("A WARN status should be recorded for maxIndex correction", warnFound);
    }

    @Test
    public void testLargeWindowSizeIsReducedAccordingToMaxWindowSize() {
        // Set a window that exceeds the default MAX_WINDOW_SIZE (20).
        policy.setMinIndex(1);
        policy.setMaxIndex(30); // 30 - 1 = 29 > 20
        startPolicyWithPattern(new File(tempDir, "log.%i").getAbsolutePath());

        // Expected maxIndex = minIndex + MAX_WINDOW_SIZE = 1 + 20 = 21
        assertEquals(21, policy.getMaxIndex());
        assertEquals(1, policy.getMinIndex());

        // Verify a WARN status was emitted about the large window.
        boolean warnFound = statusManager.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.WARN);
        assertTrue("A WARN status should be recorded for large window size", warnFound);
    }

    @Test
    public void testRolloverRenamesFilesInNoCompressionMode() throws Exception {
        // Configure a small window (min=1, max=3) and a simple pattern.
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        String pattern = new File(tempDir, "app.log.%i").getAbsolutePath();
        startPolicyWithPattern(pattern);

        // Create the active file and two rolled files (1 and 2).
        File active = new File(parentAppender.getFile());
        assertTrue(active.createNewFile());

        File rolled1 = new File(tempDir, "app.log.1");
        File rolled2 = new File(tempDir, "app.log.2");
        assertTrue(rolled1.createNewFile());
        assertTrue(rolled2.createNewFile());

        // Simulate a previous roll that already produced a file at maxIndex (3).
        File rolled3 = new File(tempDir, "app.log.3");
        assertTrue(rolled3.createNewFile());

        // Ensure files exist before rollover.
        assertTrue(active.exists());
        assertTrue(rolled1.exists());
        assertTrue(rolled2.exists());
        assertTrue(rolled3.exists());

        // Perform rollover.
        policy.rollover();

        // After rollover:
        // - app.log.3 (old max) should have been deleted and then replaced by former app.log.2
        // - app.log.2 should contain former app.log.1
        // - app.log.1 should contain the former active file
        File expected1 = new File(tempDir, "app.log.1");
        File expected2 = new File(tempDir, "app.log.2");
        File expected3 = new File(tempDir, "app.log.3");

        assertTrue("app.log.1 should exist after rollover", expected1.exists());
        assertTrue("app.log.2 should exist after rollover", expected2.exists());
        assertTrue("app.log.3 should exist after rollover", expected3.exists());

        // The original active file should no longer exist.
        assertFalse("Active file should be renamed", active.exists());

        // Verify that the content (if any) was moved – we only check file names here.
        // The key point is that rename operations were invoked without throwing.
    }

    @Test
    public void testGetActiveFileNameReturnsParentRawFileProperty() {
        startPolicyWithPattern(new File(tempDir, "log.%i").getAbsolutePath());
        assertEquals(parentAppender.getFile(), policy.getActiveFileName());
    }

    @Test
    public void testSettersAndGetters() {
        policy.setMinIndex(2);
        policy.setMaxIndex(9);
        assertEquals(2, policy.getMinIndex());
        assertEquals(9, policy.getMaxIndex());
    }
}
