package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.RolloverFailure;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.RolloverFailure;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link FixedWindowRollingPolicy}.
 *
 * The suite is built in three logical steps that mimic the “three experts”
 * collaboration described in the task:
 *
 * 1.  List the public API.
 * 2.  Provide a basic test for each public method.
 * 3.  Add edge‑case / exception tests and merge everything into a single file.
 *
 * Only classes and methods that appear in the supplied source or the
 * dependency signatures are used – no external mocking frameworks are
 * required.  A tiny concrete subclass of {@link FixedWindowRollingPolicy}
 * supplies the abstract information required by {@code start()} (parent file
 * name and prudent flag).
 */
public class FixedWindowRollingPolicyTest {

    /* --------------------------------------------------------------------- *
     *  Helper subclass – supplies the abstract information required by the *
     *  base class.                                                          *
     * --------------------------------------------------------------------- */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        private final String parentFile;
        private final boolean prudent;

        TestableFixedWindowRollingPolicy(String parentFile, boolean prudent) {
            this.parentFile = parentFile;
            this.prudent = prudent;
        }

        @Override
        public String getParentsRawFileProperty() {
            return parentFile;
        }

        @Override
        public boolean isParentPrudent() {
            return prudent;
        }
    }

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    /* --------------------------------------------------------------------- *
     *  1.  Public API extraction (for documentation / sanity)               *
     * --------------------------------------------------------------------- *
     *
     *  public void start()
     *  public void rollover() throws RolloverFailure
     *  public String getActiveFileName()
     *  public int getMaxIndex()
     *  public int getMinIndex()
     *  public void setMaxIndex(int maxIndex)
     *  public void setMinIndex(int minIndex)
     *
     *  (All other public members are inherited from RollingPolicyBase.)
     */

    /* --------------------------------------------------------------------- *
     *  2.  Basic tests – one per public method                              *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetterAndSetter_MaxAndMinIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setMinIndex(2);
        policy.setMaxIndex(5);
        assertEquals(2, policy.getMinIndex());
        assertEquals(5, policy.getMaxIndex());
    }

    @Test
    public void testGetActiveFileName_DelegatesToParent() {
        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy("someFile.log", false);
        assertEquals("someFile.log", policy.getActiveFileName());
    }

    @Test
    public void testStartWithoutFileNamePattern_Throws() {
        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy("dummy.log", false);
        try {
            policy.start();
            fail("Expected IllegalStateException because FileNamePattern is not set");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET));
        }
    }

    @Test
    public void testStartWithPrudentMode_Throws() {
        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy("dummy.log", true);
        policy.setFileNamePattern("app.%i");
        try {
            policy.start();
            fail("Expected IllegalStateException because prudent mode is unsupported");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Prudent mode is not supported"));
        }
    }

    @Test
    public void testStartWithMissingIntegerToken_Throws() {
        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy("dummy.log", false);
        policy.setFileNamePattern("app.log"); // no %i token
        try {
            policy.start();
            fail("Expected IllegalStateException because pattern lacks integer token");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("does not contain a valid IntegerToken"));
        }
    }

    @Test
    public void testStartAdjustsMaxIndexWhenLessThanMin() throws Exception {
        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy("dummy.log", false);
        policy.setFileNamePattern("app.%i");
        policy.setMinIndex(5);
        policy.setMaxIndex(3); // illegal configuration
        policy.start();
        // start() should have corrected maxIndex to equal minIndex
        assertEquals(5, policy.getMaxIndex());
    }

    @Test
    public void testStartReducesTooLargeWindow() throws Exception {
        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy("dummy.log", false);
        policy.setFileNamePattern("app.%i");
        policy.setMinIndex(1);
        policy.setMaxIndex(30); // exceeds MAX_WINDOW_SIZE (20)
        policy.start();
        // Expected maxIndex = minIndex + MAX_WINDOW_SIZE = 1 + 20 = 21
        assertEquals(21, policy.getMaxIndex());
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge‑case / exception tests (rollover logic)                     *
     * --------------------------------------------------------------------- */

    @Test
    public void testRolloverRenamesFiles_NoCompression() throws Exception {
        // ----- create a temporary directory with the expected files -------------
        File dir = tmpFolder.newFolder("logs");
        File activeFile = new File(dir, "app.log");
        assertTrue(activeFile.createNewFile());

        // create pre‑existing rolled files: app.1, app.2, app.3
        File f1 = new File(dir, "app.1");
        File f2 = new File(dir, "app.2");
        File f3 = new File(dir, "app.3");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // ----- configure the policy -------------------------------------------
        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy(activeFile.getAbsolutePath(), false);
        policy.setFileNamePattern("app.%i"); // integer token
        policy.setMinIndex(1);
        policy.setMaxIndex(3); // window size = 3
        policy.start();

        // ----- perform rollover ------------------------------------------------
        policy.rollover();

        // ----- verify the final state -----------------------------------------
        // app.3 (oldest) must have been deleted
        assertFalse(new File(dir, "app.3").exists());

        // app.2 -> app.3
        assertTrue(new File(dir, "app.3").exists());

        // app.1 -> app.2
        assertTrue(new File(dir, "app.2").exists());

        // active file -> app.1
        assertTrue(new File(dir, "app.1").exists());
        assertFalse(activeFile.exists());
    }

    @Test
    public void testRolloverWithCompression_GZ() throws Exception {
        // This test only verifies that the compressor is invoked – we do not
        // inspect the actual compressed file because that would require the
        // real GZ implementation.  The important part is that no exception is
        // thrown and the original file disappears.
        File dir = tmpFolder.newFolder("gz");
        File activeFile = new File(dir, "app.log");
        assertTrue(activeFile.createNewFile());

        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy(activeFile.getAbsolutePath(), false);
        policy.setFileNamePattern("app.%i");
        policy.setMinIndex(1);
        policy.setMaxIndex(1);
        // force compression mode to GZ by using a pattern that ends with .gz
        policy.setFileNamePattern("app.%i.gz");
        policy.start();

        // invoke rollover – should compress the active file
        policy.rollover();

        // after compression the original file must be gone
        assertFalse(activeFile.exists());
        // a new file with the .gz suffix should exist
        assertTrue(new File(dir, "app.1.gz").exists());
    }

    @Test
    public void testRolloverWhenMaxIndexIsNegative_NoAction() throws Exception {
        File dir = tmpFolder.newFolder("neg");
        File activeFile = new File(dir, "app.log");
        assertTrue(activeFile.createNewFile());

        TestableFixedWindowRollingPolicy policy =
                new TestableFixedWindowRollingPolicy(activeFile.getAbsolutePath(), false);
        policy.setFileNamePattern("app.%i");
        policy.setMinIndex(0);
        policy.setMaxIndex(-1); // negative maxIndex disables renaming
        policy.start();

        policy.rollover();

        // active file should have been renamed to the min index (0) because the
        // method still executes the rename block when maxIndex >= 0 only.
        // Since maxIndex < 0 the whole block is skipped, the active file stays.
        assertTrue(activeFile.exists());
    }

    /* --------------------------------------------------------------------- *
     *  Utility: expose the protected method getMaxWindowSize for the test   *
     * --------------------------------------------------------------------- */
    @Test
    public void testGetMaxWindowSize_Constant() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        // The method is protected; we can reach it via reflection.
        try {
            java.lang.reflect.Method m = FixedWindowRollingPolicy.class
                    .getDeclaredMethod("getMaxWindowSize");
            m.setAccessible(true);
            int value = (Integer) m.invoke(policy);
            assertEquals(20, value);
        } catch (Exception e) {
            fail("Reflection on getMaxWindowSize failed: " + e);
        }
    }
}
