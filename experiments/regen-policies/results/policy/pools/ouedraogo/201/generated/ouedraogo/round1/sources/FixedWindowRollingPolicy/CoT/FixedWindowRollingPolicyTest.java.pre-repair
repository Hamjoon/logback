package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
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
 * JUnit‑4 test suite for {@link FixedWindowRollingPolicy}.
 *
 * <p>The test cases cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal start‑up and rollover behaviour</li>
 *   <li>Edge‑cases and exceptional conditions (missing configuration,
 *       illegal index values, etc.)</li>
 * </ul>
 * </p>
 */
public class FixedWindowRollingPolicyTest {

    private FixedWindowRollingPolicy policy;
    private ContextBase context;
    private FileAppender<Object> appender;
    private File tempDir;

    /**
     * Helper to create a temporary directory that is deleted after each test.
     */
    private File createTempDirectory() throws IOException {
        File dir = File.createTempFile("fwrpTest", "dir");
        if (!dir.delete()) {
            throw new IOException("Could not delete temp file: " + dir.getAbsolutePath());
        }
        if (!dir.mkdir()) {
            throw new IOException("Could not create temp directory: " + dir.getAbsolutePath());
        }
        return dir;
    }

    @Before
    public void setUp() throws IOException {
        // common test fixtures
        context = new ContextBase();
        policy = new FixedWindowRollingPolicy();
        policy.setContext(context);

        appender = new FileAppender<>();
        appender.setContext(context);
        // the active file will be created inside each test that needs it
        tempDir = createTempDirectory();
    }

    @After
    public void tearDown() {
        // clean up temporary files / directories
        if (tempDir != null && tempDir.exists()) {
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1.  PUBLIC METHOD LIST (extracted from the source)                   */
    /* --------------------------------------------------------------------- */
    // public FixedWindowRollingPolicy()
    // public void start()
    // public void rollover() throws RolloverFailure
    // public String getActiveFileName()
    // public int getMaxIndex()
    // public int getMinIndex()
    // public void setMaxIndex(int maxIndex)
    // public void setMinIndex(int minIndex)

    /* --------------------------------------------------------------------- */
    /*  2.  BASIC FUNCTIONALITY TESTS                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStart_WithValidConfiguration_ShouldStartPolicy() throws Exception {
        // arrange
        String activeFilePath = new File(tempDir, "active.log").getAbsolutePath();
        appender.setFile(activeFilePath);
        appender.start();                     // makes getParentsRawFileProperty() non‑null
        policy.setParent(appender);
        policy.setFileNamePattern(activeFilePath + ".%i"); // pattern contains integer token

        // act
        policy.start();

        // assert
        assertTrue("Policy should be started", policy.isStarted());
        assertEquals("Default compression mode must be NONE",
                CompressionMode.NONE, policy.getCompressionMode());
        // default indices are 1..7 – we did not change them
        assertEquals(7, policy.getMaxIndex());
        assertEquals(1, policy.getMinIndex());
    }

    @Test(expected = IllegalStateException.class)
    public void testStart_WithoutFileNamePattern_ShouldThrow() throws Exception {
        // arrange: parent is set, but no fileNamePattern is supplied
        String activeFilePath = new File(tempDir, "active.log").getAbsolutePath();
        appender.setFile(activeFilePath);
        appender.start();
        policy.setParent(appender);

        // act
        policy.start(); // should throw IllegalStateException because fileNamePatternStr == null
    }

    @Test(expected = IllegalStateException.class)
    public void testStart_WithoutParentFileProperty_ShouldThrow() throws Exception {
        // arrange: we set a fileNamePattern but never associate a parent appender
        String dummyPattern = new File(tempDir, "dummy.%i.log").getAbsolutePath();
        policy.setFileNamePattern(dummyPattern);

        // act
        policy.start(); // should throw because getParentsRawFileProperty() is null
    }

    @Test
    public void testGetterSetter_MaxAndMinIndex() {
        policy.setMinIndex(3);
        policy.setMaxIndex(10);
        assertEquals(3, policy.getMinIndex());
        assertEquals(10, policy.getMaxIndex());
    }

    @Test
    public void testGetActiveFileName_ReturnsParentRawFileProperty() throws Exception {
        String activeFilePath = new File(tempDir, "active.log").getAbsolutePath();
        appender.setFile(activeFilePath);
        appender.start();
        policy.setParent(appender);
        policy.setFileNamePattern(activeFilePath + ".%i");

        policy.start();

        assertEquals(activeFilePath, policy.getActiveFileName());
    }

    @Test
    public void testRollover_WithNegativeMaxIndex_ShouldDoNothing() throws Exception {
        // arrange: set maxIndex to a negative value, start the policy correctly
        String activeFilePath = new File(tempDir, "active.log").getAbsolutePath();
        appender.setFile(activeFilePath);
        appender.start();
        policy.setParent(appender);
        policy.setFileNamePattern(activeFilePath + ".%i");
        policy.setMaxIndex(-5);
        policy.start();

        // act & assert: no exception must be thrown
        policy.rollover(); // should simply return without touching the file system
    }

    /* --------------------------------------------------------------------- */
    /*  3.  EDGE‑CASE AND EXCEPTION TESTS                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStart_MaxIndexSmallerThanMinIndex_ShouldAdjust() throws Exception {
        // arrange
        String activeFilePath = new File(tempDir, "active.log").getAbsolutePath();
        appender.setFile(activeFilePath);
        appender.start();
        policy.setParent(appender);
        policy.setFileNamePattern(activeFilePath + ".%i");
        policy.setMinIndex(5);
        policy.setMaxIndex(2); // illegal: max < min

        // act
        policy.start();

        // assert: maxIndex should be coerced to be equal to minIndex
        assertEquals("maxIndex should be adjusted to minIndex when max < min",
                policy.getMinIndex(), policy.getMaxIndex());
    }

    @Test
    public void testStart_WindowSizeExceedsMaximum_ShouldTrim() throws Exception {
        // arrange
        String activeFilePath = new File(tempDir, "active.log").getAbsolutePath();
        appender.setFile(activeFilePath);
        appender.start();
        policy.setParent(appender);
        policy.setFileNamePattern(activeFilePath + ".%i");
        policy.setMinIndex(1);
        policy.setMaxIndex(50); // far larger than the default MAX_WINDOW_SIZE (20)

        // act
        policy.start();

        // assert: maxIndex must be reduced to minIndex + MAX_WINDOW_SIZE (20)
        int expectedMax = policy.getMinIndex() + 20; // MAX_WINDOW_SIZE = 20
        assertEquals("maxIndex should be trimmed to respect MAX_WINDOW_SIZE",
                expectedMax, policy.getMaxIndex());
    }

    @Test
    public void testRollover_WithExistingFiles_ShouldRenameAccordingToWindow() throws Exception {
        // arrange: create a realistic small window (min=1, max=2)
        policy.setMinIndex(1);
        policy.setMaxIndex(2);
        String basePattern = new File(tempDir, "log.%i.txt").getAbsolutePath();
        appender.setFile(basePattern.replace("%i", "active")); // active file name (won’t be created)
        appender.start();
        policy.setParent(appender);
        policy.setFileNamePattern(basePattern);
        policy.start();

        // create files that will be part of the rollover
        File file1 = new File(tempDir, "log.1.txt");
        File file2 = new File(tempDir, "log.2.txt");
        assertTrue("Create file1", file1.createNewFile());
        assertTrue("Create file2 (oldest, should be deleted)", file2.createNewFile());

        // act
        policy.rollover();

        // assert:
        // - file2 (oldest) must be deleted
        assertFalse("Oldest file should be deleted", file2.exists());

        // - file1 must have been renamed to file2
        assertFalse("Original file1 should no longer exist", file1.exists());
        assertTrue("Renamed file (log.2.txt) must exist", file2.exists());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  FULL TEST CLASS (already assembled)                               */
    /* --------------------------------------------------------------------- */
}
