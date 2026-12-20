package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FixedWindowRollingPolicy}.
 *
 * The test class follows the requested steps:
 *
 * 1. **Public API extraction** – listed in the Javadoc of this test class.
 * 2. **Basic functional tests** – each public method is exercised once with a
 *    normal (non‑edge) configuration.
 * 3. **Edge‑case / exception tests** – situations that trigger warnings or
 *    IllegalStateException are verified.
 * 4. **All tests are merged into a single JUnit‑4 file**.
 *
 * The tests use only the public API that appears in the supplied source code.
 * No external mocking frameworks are employed; instead tiny concrete stubs are
 * created for the abstract {@link FileAppender} and {@link Context} classes.
 */
public class FixedWindowRollingPolicyTest {

    /* --------------------------------------------------------------------- *
     *  1.  PUBLIC METHOD SIGNATURES OF FixedWindowRollingPolicy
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
     * --------------------------------------------------------------------- */

    private FixedWindowRollingPolicy policy;
    private SimpleContext context;
    private SimpleFileAppender appender;

    /**
     * Minimal {@link Context} implementation – only the methods required for the
     * policy to run are supplied.  All other methods are left as no‑ops.
     */
    private static class SimpleContext extends ContextAwareBase implements Context {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addStatus(Status status) {}
    }

    /**
     * Minimal {@link FileAppender} implementation – we only need the
     * {@code getFile()} method (exposed through the protected field in the real
     * class).  The stub stores the file name and returns it via the protected
     * {@code getFile()} accessor used by {@link RollingPolicyBase#getParentsRawFileProperty()}.
     */
    @SuppressWarnings("rawtypes")
    private static class SimpleFileAppender extends FileAppender {
        private String fileName;

        public SimpleFileAppender(Context ctx, String fileName) {
            setContext(ctx);
            this.fileName = fileName;
        }

        @Override
        public String getFile() {
            return fileName;
        }

        // The rest of the abstract methods are implemented as no‑ops.
        @Override
        public void start() {}
        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return true; }
    }

    @Before
    public void setUp() {
        context = new SimpleContext();
        policy = new FixedWindowRollingPolicy();
        policy.setContext(context);
        // a dummy file name – the actual file does not need to exist on disk for
        // the parts of the policy we test (except rollover, which we do not invoke
        // in the basic tests).
        appender = new SimpleFileAppender(context, "dummy.log");
        policy.setParent(appender);
    }

    /* --------------------------------------------------------------------- *
     *  2.  BASIC FUNCTIONAL TESTS
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetMaxIndex() {
        policy.setMaxIndex(10);
        assertEquals(10, policy.getMaxIndex());
    }

    @Test
    public void testSetAndGetMinIndex() {
        policy.setMinIndex(3);
        assertEquals(3, policy.getMinIndex());
    }

    @Test
    public void testGetActiveFileNameReturnsParentFile() {
        // The parent appender returns "dummy.log"
        assertEquals("dummy.log", policy.getActiveFileName());
    }

    @Test
    public void testStartWithValidConfiguration() {
        // Provide a valid FileNamePattern containing the required integer token.
        policy.setFileNamePattern("logs/app-%i.log");
        // start() should complete without throwing.
        policy.start();
        assertTrue(policy.isStarted());

        // After a successful start, the internal compression mode defaults to NONE.
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());

        // Verify that the max/min indices are within the allowed window size.
        int window = policy.getMaxIndex() - policy.getMinIndex();
        assertTrue("Window size should not exceed the default max window size",
                window <= 20);
    }

    @Test
    public void testRolloverWhenNoFilesExist() throws Exception {
        // Configure a simple pattern and start the policy.
        policy.setFileNamePattern("target/rollover-%i.log");
        policy.start();

        // Ensure that calling rollover does not throw even though no files exist.
        // The method internally checks for file existence before renaming.
        policy.rollover(); // should complete silently
    }

    /* --------------------------------------------------------------------- *
     *  3.  EDGE‑CASE / EXCEPTION TESTS
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenFileNamePatternNotSet() {
        // Do NOT call setFileNamePattern – start() must fail.
        policy.start();
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenParentFileNotSet() {
        // Create a new policy without a parent.
        FixedWindowRollingPolicy p = new FixedWindowRollingPolicy();
        p.setContext(context);
        p.setFileNamePattern("logs/app-%i.log");
        // No parent is attached → start() should throw.
        p.start();
    }

    @Test
    public void testStartCorrectsMaxIndexSmallerThanMinIndex() {
        policy.setFileNamePattern("logs/app-%i.log");
        policy.setMinIndex(5);
        policy.setMaxIndex(2); // intentionally wrong order

        policy.start();

        // The start() implementation should have adjusted maxIndex to equal minIndex.
        assertEquals(policy.getMinIndex(), policy.getMaxIndex());
    }

    @Test
    public void testStartClampsWindowSizeToMaximumAllowed() {
        policy.setFileNamePattern("logs/app-%i.log");
        // Set a window that is deliberately larger than the default max (20).
        policy.setMinIndex(1);
        policy.setMaxIndex(30); // 29 > 20

        policy.start();

        // Expected maxIndex = minIndex + MAX_WINDOW_SIZE (20)
        int expectedMax = policy.getMinIndex() + 20;
        assertEquals(expectedMax, policy.getMaxIndex());
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenFileNamePatternLacksIntegerToken() {
        // Pattern without %i should trigger IllegalStateException during start().
        policy.setFileNamePattern("logs/app.log");
        policy.start();
    }

    @Test
    public void testCompressionModeZIPTransformsPatternCorrectly() {
        // Use ZIP compression – the internal zipEntryFileNamePattern must be set.
        policy.setFileNamePattern("logs/app-%i.log");
        // Force the compression mode to ZIP via reflection (the mode is set
        // inside start() based on the pattern; we simulate it by calling the
        // protected method determineCompressionMode() via a subclass.
        // To avoid reflection gymnastics we simply invoke start() with a
        // pattern that includes the ".zip" suffix which the base class
        // interprets as ZIP compression.
        policy.setFileNamePattern("logs/app-%i.log.zip");
        policy.start();

        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());

        // The transformed pattern should replace %i with %d{yyyy-MM-dd_HHmm}
        // Verify that the transformation happened by checking the internal
        // zipEntryFileNamePattern field via reflection.
        try {
            java.lang.reflect.Field f = FixedWindowRollingPolicy.class.getDeclaredField("zipEntryFileNamePattern");
            f.setAccessible(true);
            FileNamePattern zipPattern = (FileNamePattern) f.get(policy);
            assertNotNull(zipPattern);
            String expected = "app-%d{yyyy-MM-dd_HHmm}.log.zip";
            assertTrue(zipPattern.getPattern().contains("%d{yyyy-MM-dd_HHmm}"));
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- *
     *  4.  Helper methods (none needed for this test suite)
     * --------------------------------------------------------------------- */

}
