package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.*;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FixedWindowRollingPolicy}.
 *
 * The test class is written without external mocking frameworks for the
 * Logback classes – real objects are instantiated wherever possible.
 * A minimal {@link DummyFileAppender} is provided to satisfy the
 * {@code RollingPolicyBase} contract.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures (documented in comments).</li>
 *   <li>Normal start‑up behaviour.</li>
 *   <li>Edge‑case and error handling in {@code start()}.</li>
 *   <li>Rollover logic for the {@code NONE} compression mode.</li>
 *   <li>Window‑size adjustments (maxIndex < minIndex, overly large windows).</li>
 * </ul>
 */
public class FixedWindowRollingPolicyTest {

    /** Temporary folder used for creating dummy log files. */
    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    private FixedWindowRollingPolicy policy;
    private Context context;
    private DummyFileAppender dummyAppender;

    /**
     * Minimal {@link FileAppender} implementation that returns a fixed
     * {@code file} name via {@code getFile()} – this is what
     * {@link RollingPolicyBase#getParentsRawFileProperty()} uses internally.
     */
    private static class DummyFileAppender extends FileAppender<Object> {
        private final String fileName;

        DummyFileAppender(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public String getFile() {
            return fileName;
        }

        // The parent class expects a {@code Context}; we simply delegate.
        @Override
        public void setContext(Context context) {
            super.setContext(context);
        }
    }

    /** Helper to create a dummy active log file for the rollover tests. */
    private File createActiveLogFile() throws IOException {
        File active = tmpFolder.newFile("app.log");
        // write something so the file really exists
        assertTrue(active.exists());
        return active;
    }

    /** Helper to create a set of numbered backup files (log.1, log.2, …). */
    private void createBackupFiles(int min, int max) throws IOException {
        for (int i = min; i <= max; i++) {
            File f = new File(tmpFolder.getRoot(), "app.log." + i);
            assertTrue("could not create " + f.getAbsolutePath(), f.createNewFile());
        }
    }

    @Before
    public void setUp() throws Exception {
        // a real Context implementation from Logback core (available on the classpath)
        context = new ContextBase();

        policy = new FixedWindowRollingPolicy();
        policy.setContext(context);

        // create a dummy active file and point the appender to it
        File active = createActiveLogFile();
        dummyAppender = new DummyFileAppender(active.getAbsolutePath());
        dummyAppender.setContext(context);
        policy.setParent(dummyAppender);
    }

    /* --------------------------------------------------------------------- */
    /*  1.  PUBLIC METHOD LIST (documented for reference)                    */
    /* --------------------------------------------------------------------- */
    // public void start()
    // protected int getMaxWindowSize()
    // private String transformFileNamePatternFromInt2Date(String)
    // public void rollover() throws RolloverFailure
    // public String getActiveFileName()
    // public int getMaxIndex()
    // public int getMinIndex()
    // public void setMaxIndex(int)
    // public void setMinIndex(int)

    /* --------------------------------------------------------------------- */
    /*  2.  BASIC TESTS FOR EACH PUBLIC METHOD                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGettersAndSetters() {
        policy.setMinIndex(2);
        policy.setMaxIndex(5);
        assertEquals(2, policy.getMinIndex());
        assertEquals(5, policy.getMaxIndex());
    }

    @Test
    public void testGetActiveFileNameReturnsParentFile() {
        assertEquals(dummyAppender.getFile(), policy.getActiveFileName());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  EDGE CASES & EXCEPTION HANDLING IN start()                       */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenFileNamePatternNotSet() {
        // No call to setFileNamePattern – start() must throw
        policy.start();
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenParentIsPrudent() {
        // Simulate prudent mode via a subclass that overrides isParentPrudent()
        FixedWindowRollingPolicy prudentPolicy = new FixedWindowRollingPolicy() {
            @Override
            public boolean isParentPrudent() {
                return true;
            }
        };
        prudentPolicy.setContext(context);
        prudentPolicy.setFileNamePattern("app.log.%i");
        prudentPolicy.setParent(dummyAppender);
        prudentPolicy.start();
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenParentFileNameNotSet() {
        // Create a policy with a parent that returns null for getFile()
        FixedWindowRollingPolicy noFilePolicy = new FixedWindowRollingPolicy();
        noFilePolicy.setContext(context);
        noFilePolicy.setFileNamePattern("app.log.%i");
        FileAppender<Object> nullAppender = new FileAppender<Object>() {
            @Override
            public String getFile() {
                return null;
            }
        };
        nullAppender.setContext(context);
        noFilePolicy.setParent(nullAppender);
        noFilePolicy.start();
    }

    @Test
    public void testStartAdjustsMaxIndexWhenLessThanMinIndex() {
        policy.setFileNamePattern("app.log.%i");
        policy.setMinIndex(5);
        policy.setMaxIndex(3); // illegal, max < min
        policy.start();
        assertEquals(5, policy.getMaxIndex()); // should be corrected to minIndex
    }

    @Test
    public void testStartReducesOverlyLargeWindowSize() {
        // MAX_WINDOW_SIZE is 20; we request a window of 30
        policy.setFileNamePattern("app.log.%i");
        policy.setMinIndex(1);
        policy.setMaxIndex(30);
        policy.start();
        int expectedMax = policy.getMinIndex() + policy.getMaxWindowSize();
        assertEquals(expectedMax, policy.getMaxIndex());
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenPatternLacksIntegerToken() {
        // Pattern without %i should cause IllegalStateException
        policy.setFileNamePattern("app.log.txt"); // no %i
        policy.start();
    }

    /* --------------------------------------------------------------------- */
    /*  4.  ROLLOVER LOGIC TESTS (compression mode NONE)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRolloverRenamesFilesCorrectly() throws Exception {
        // Configure a simple pattern "app.log.%i" (no compression)
        policy.setFileNamePattern("app.log.%i");
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        policy.start();

        // Create existing backup files: app.log.1 and app.log.2
        createBackupFiles(1, 2);
        // Ensure the active file exists (created in setUp)
        File active = new File(dummyAppender.getFile());
        assertTrue(active.exists());

        // Perform rollover
        policy.rollover();

        // Expected state after rollover:
        //  - app.log.3 should contain former app.log.2
        //  - app.log.2 should contain former app.log.1
        //  - app.log.1 should contain the former active file
        File f1 = new File(tmpFolder.getRoot(), "app.log.1");
        File f2 = new File(tmpFolder.getRoot(), "app.log.2");
        File f3 = new File(tmpFolder.getRoot(), "app.log.3");

        assertTrue("app.log.1 should exist after rollover", f1.exists());
        assertTrue("app.log.2 should exist after rollover", f2.exists());
        assertTrue("app.log.3 should exist after rollover", f3.exists());

        // The original active file should have been renamed to .1,
        // therefore the original active file path must no longer exist.
        assertFalse("original active file must be renamed", active.exists());
    }

    @Test
    public void testRolloverWithMaxIndexZeroDoesNothing() throws Exception {
        policy.setFileNamePattern("app.log.%i");
        policy.setMinIndex(1);
        policy.setMaxIndex(0); // zero means no renaming should be attempted
        policy.start();

        // create an active file only
        File active = new File(dummyAppender.getFile());
        assertTrue(active.exists());

        policy.rollover();

        // Active file should remain unchanged because maxIndex < 0 logic skips renaming
        assertTrue("Active file must still exist", active.exists());
    }

    /* --------------------------------------------------------------------- */
    /*  5.  PRIVATE HELPER METHOD TEST (transformFileNamePatternFromInt2Date) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTransformFileNamePatternFromInt2Date() throws Exception {
        // Use reflection to invoke the private method
        java.lang.reflect.Method m = FixedWindowRollingPolicy.class
                .getDeclaredMethod("transformFileNamePatternFromInt2Date", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(policy, "logs/app-%i.log.gz");
        // Expected: replace %i with %d{yyyy-MM-dd_HHmm}
        String expected = "app-%d{yyyy-MM-dd_HHmm}.log.gz";
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    /*  6.  CLEANUP                                                          */
    /* --------------------------------------------------------------------- */

    @After
    public void tearDown() {
        if (policy != null && policy.isStarted()) {
            policy.stop();
        }
    }
}
