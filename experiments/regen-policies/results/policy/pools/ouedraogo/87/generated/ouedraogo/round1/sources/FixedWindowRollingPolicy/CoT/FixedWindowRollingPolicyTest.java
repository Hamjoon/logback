package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.rolling.RolloverFailure;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Date;

/**
 * Unit tests for {@link FixedWindowRollingPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functionality of getters/setters</li>
 *   <li>Behaviour of {@code start()} under normal and error conditions</li>
 *   <li>Edge‑case handling for index limits and window size</li>
 *   <li>Rollover logic for the {@code NONE} compression mode</li>
 * </ul>
 *
 * The test class deliberately avoids any external mocking frameworks and
 * constructs real objects from the Logback API that are required for the
 * policy to operate.
 */
public class FixedWindowRollingPolicyTest {

    // -----------------------------------------------------------------------
    // Helper classes
    // -----------------------------------------------------------------------

    /**
     * Minimal {@link FileAppender} implementation that supplies a fixed file
     * name and reports {@code false} for prudent mode.  All other methods are
     * no‑ops because they are not exercised by the policy.
     */
    private static class SimpleFileAppender extends FileAppender<Object> {
        private final String fileName;

        SimpleFileAppender(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public String getFile() {
            return this.fileName;
        }

        @Override
        public boolean isParentPrudent() {
            return false;
        }

        // The following methods are required by the abstract superclass but are
        // irrelevant for the tests – they are implemented as harmless stubs.
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        protected void append(Object eventObject) { /* no‑op */ }
    }

    // -----------------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------------

    private FixedWindowRollingPolicy policy;
    private Context context;
    private File tempDir;
    private File activeLogFile;

    @Before
    public void setUp() throws IOException {
        // a fresh context – ContextBase is the concrete implementation used by
        // Logback; it implements the Context interface required by the base
        // class.
        context = new ContextBase();

        // temporary directory to hold log files created during the tests
        tempDir = new File(System.getProperty("java.io.tmpdir"),
                "fwrp-test-" + System.nanoTime());
        assertTrue("Unable to create temp directory", tempDir.mkdirs());

        // the “active” log file that the rolling policy will rename
        activeLogFile = new File(tempDir, "app.log");
        assertTrue("Unable to create active log file", activeLogFile.createNewFile());

        // fresh policy instance for each test
        policy = new FixedWindowRollingPolicy();
        policy.setContext(context);
    }

    @After
    public void tearDown() {
        // recursively delete the temporary directory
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

    // -----------------------------------------------------------------------
    // 1. Public methods extraction (for documentation purposes)
    // -----------------------------------------------------------------------
    //
    // The class declares the following public members (including inherited
    // signatures):
    //
    //   - void start()
    //   - void rollover() throws RolloverFailure
    //   - String getActiveFileName()
    //   - int getMaxIndex()
    //   - int getMinIndex()
    //   - void setMaxIndex(int maxIndex)
    //   - void setMinIndex(int minIndex)
    //
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    // 2. Basic tests for getters / setters
    // -----------------------------------------------------------------------

    @Test
    public void testDefaultIndices() {
        assertEquals(7, policy.getMaxIndex());
        assertEquals(1, policy.getMinIndex());
    }

    @Test
    public void testSetAndGetIndices() {
        policy.setMaxIndex(5);
        policy.setMinIndex(2);
        assertEquals(5, policy.getMaxIndex());
        assertEquals(2, policy.getMinIndex());
    }

    // -----------------------------------------------------------------------
    // 3. start() – normal initialisation
    // -----------------------------------------------------------------------

    @Test
    public void testStartSucceedsWithProperConfiguration() throws Exception {
        // configure file name pattern (must contain %i)
        policy.setFileNamePattern("app.%i.log");

        // attach a simple parent appender that supplies the active file name
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        policy.setParent(appender);

        // the call should complete without throwing
        policy.start();

        // after start the policy must be marked as started (inherited from
        // RollingPolicyBase)
        assertTrue(policy.isStarted());

        // verify that the internal FileNamePattern was created
        Field fnpField = FixedWindowRollingPolicy.class.getDeclaredField("fileNamePattern");
        fnpField.setAccessible(true);
        FileNamePattern fnp = (FileNamePattern) fnpField.get(policy);
        assertNotNull(fnp);
        assertThat(fnp.getPattern(), containsString("%i"));
    }

    // -----------------------------------------------------------------------
    // 4. start() – error handling / edge cases
    // -----------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenFileNamePatternNotSet() {
        // No file name pattern – start must abort
        policy.start();
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenParentNotSet() {
        policy.setFileNamePattern("app.%i.log");
        // parent not supplied – should raise IllegalStateException
        policy.start();
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenParentIsPrudent() {
        // Subclass the policy to force isParentPrudent() == true
        FixedWindowRollingPolicy prudentPolicy = new FixedWindowRollingPolicy() {
            @Override
            public boolean isParentPrudent() {
                return true;
            }
        };
        prudentPolicy.setContext(context);
        prudentPolicy.setFileNamePattern("app.%i.log");
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        prudentPolicy.setParent(appender);
        prudentPolicy.start();
    }

    @Test
    public void testStartAdjustsMaxIndexWhenSmallerThanMinIndex() throws Exception {
        policy.setFileNamePattern("app.%i.log");
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        policy.setParent(appender);

        // set inconsistent indices
        policy.setMinIndex(5);
        policy.setMaxIndex(2); // smaller than min

        policy.start();

        // After start, maxIndex should have been set to minIndex (5)
        assertEquals(5, policy.getMaxIndex());
    }

    @Test
    public void testStartTruncatesWindowWhenTooLarge() throws Exception {
        policy.setFileNamePattern("app.%i.log");
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        policy.setParent(appender);

        // artificially create a huge window
        policy.setMinIndex(1);
        policy.setMaxIndex(100); // far larger than MAX_WINDOW_SIZE (20)

        policy.start();

        // Expected maxIndex = minIndex + MAX_WINDOW_SIZE (20)
        assertEquals(1 + 20, policy.getMaxIndex());
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenPatternLacksIntegerToken() throws Exception {
        policy.setFileNamePattern("app.log"); // no %i token
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        policy.setParent(appender);
        policy.start(); // should throw IllegalStateException
    }

    // -----------------------------------------------------------------------
    // 5. rollover() – basic rename behaviour (compression mode NONE)
    // -----------------------------------------------------------------------

    @Test
    public void testRolloverRenamesActiveFileToMinIndex() throws Exception {
        // Prepare a pattern with a window of size 2 (min=1, max=2)
        policy.setFileNamePattern("app.%i.log");
        policy.setMinIndex(1);
        policy.setMaxIndex(2);
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        policy.setParent(appender);
        policy.start();

        // create a file that already occupies the max index (app.2.log)
        File maxFile = new File(tempDir, "app.2.log");
        assertTrue(maxFile.createNewFile());

        // create a file at min index (app.1.log) to be shifted
        File minFile = new File(tempDir, "app.1.log");
        assertTrue(minFile.createNewFile());

        // invoke rollover – expect:
        //   app.2.log (old max) to be deleted,
        //   app.1.log to be renamed to app.2.log,
        //   app.log (active) to be renamed to app.1.log
        policy.rollover();

        // Verify old max file no longer exists
        assertFalse("Old max file should have been deleted", maxFile.exists());

        // Verify min file has been promoted to max index
        File promoted = new File(tempDir, "app.2.log");
        assertTrue("File should have been promoted to max index", promoted.exists());

        // Verify active file has become the new min index file
        File newMin = new File(tempDir, "app.1.log");
        assertTrue("Active file should have been renamed to min index", newMin.exists());

        // The original active file should be gone
        assertFalse("Original active file should have been renamed away", activeLogFile.exists());
    }

    @Test
    public void testRolloverDoesNothingWhenMaxIndexNegative() throws Exception {
        policy.setFileNamePattern("app.%i.log");
        policy.setMinIndex(0);
        policy.setMaxIndex(-1); // negative maxIndex disables renaming
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        policy.setParent(appender);
        policy.start();

        // Ensure the active file exists before rollover
        assertTrue(activeLogFile.exists());

        // Rollover should complete without touching the file system
        policy.rollover();

        // The active file must still be present with the same name
        assertTrue(activeLogFile.exists());
        assertEquals("app.log", activeLogFile.getName());
    }

    // -----------------------------------------------------------------------
    // 6. Private helper transformFileNamePatternFromInt2Date (via reflection)
    // -----------------------------------------------------------------------

    @Test
    public void testTransformFileNamePatternFromInt2Date() throws Exception {
        // Access the private method using reflection
        java.lang.reflect.Method method = FixedWindowRollingPolicy.class
                .getDeclaredMethod("transformFileNamePatternFromInt2Date", String.class);
        method.setAccessible(true);

        String input = "logs/app-%i.log";
        String result = (String) method.invoke(policy, input);

        // Expected replacement of %i with the date token
        String expected = "app-%d{yyyy-MM-dd_HHmm}.log";
        assertThat(result, endsWith(".log"));
        assertTrue("Result must contain date token", result.contains("%d{"));
        assertTrue("Result must retain the stem before the token", result.startsWith("app-"));
    }

    // -----------------------------------------------------------------------
    // 7. Compression mode ZIP – ensure zipEntryFileNamePattern is built
    // -----------------------------------------------------------------------

    @Test
    public void testStartCreatesZipEntryFileNamePatternWhenCompressionIsZip() throws Exception {
        // Force compression mode to ZIP via reflection (the field is
        // protected in RollingPolicyBase)
        Field cmField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        cmField.setAccessible(true);
        cmField.set(policy, CompressionMode.ZIP);

        policy.setFileNamePattern("app-%i.log");
        SimpleFileAppender appender = new SimpleFileAppender(activeLogFile.getAbsolutePath());
        policy.setParent(appender);
        policy.start();

        // Verify that the zipEntryFileNamePattern field has been created
        Field zipPatternField = FixedWindowRollingPolicy.class
                .getDeclaredField("zipEntryFileNamePattern");
        zipPatternField.setAccessible(true);
        FileNamePattern zipPattern = (FileNamePattern) zipPatternField.get(policy);
        assertNotNull(zipPattern);
        // The pattern should contain the date token defined by ZIP_ENTRY_DATE_PATTERN
        assertThat(zipPattern.getPattern(), containsString(FixedWindowRollingPolicy.ZIP_ENTRY_DATE_PATTERN));
    }

}
