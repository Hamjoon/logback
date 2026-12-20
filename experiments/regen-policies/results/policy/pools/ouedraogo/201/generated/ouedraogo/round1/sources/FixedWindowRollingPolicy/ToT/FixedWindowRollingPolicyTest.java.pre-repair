package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicyTest {

    /** ------------------------------------------------------------
     *  Minimal implementations of library interfaces that are needed
     *  for the tests.  They deliberately do *nothing* except satisfy the
     *  compiler.
     *  ------------------------------------------------------------ */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public int getCount() { return 0; }
        @Override public void addInfo(String s) {}
        @Override public void addInfo(String s, Throwable t) {}
        @Override public void addWarn(String s) {}
        @Override public void addWarn(String s, Throwable t) {}
        @Override public void addError(String s) {}
        @Override public void addError(String s, Throwable t) {}
        @Override public void add(Status status, int i, boolean b) {}
    }

    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** ------------------------------------------------------------
     *  A very small concrete FileAppender that only supplies the
     *  file name and the prudent flag needed by FixedWindowRollingPolicy.
     *  ------------------------------------------------------------ */
    private static class DummyFileAppender extends FileAppender<Object> {
        private String file;
        private boolean prudent = false;

        public void setFile(String file) { this.file = file; }
        @Override public String getFile() { return file; }

        public void setPrudent(boolean prudent) { this.prudent = prudent; }
        @Override public boolean isPrudent() { return prudent; }

        @Override public void start() { /* no-op */ }
        @Override public void stop() { /* no-op */ }
        @Override public boolean isStarted() { return true; }
        @Override public void append(Object eventObject) { /* no-op */ }
    }

    private FixedWindowRollingPolicy policy;
    private SimpleContext context;
    private DummyFileAppender appender;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        policy = new FixedWindowRollingPolicy();
        context = new SimpleContext();
        appender = new DummyFileAppender();

        // create a temporary directory for file‑system based tests
        tempDir = File.createTempFile("fwrpTest", "dir");
        tempDir.delete();
        assertTrue(tempDir.mkdir());

        // configure the appender and policy
        appender.setContext(context);
        appender.setFile(new File(tempDir, "active.log").getAbsolutePath());
        appender.start();

        policy.setContext(context);
        policy.setParent(appender);
    }

    @After
    public void tearDown() {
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

    /** ------------------------------------------------------------
     *  Helper to set the file‑name‑pattern via the public API.
     *  ------------------------------------------------------------ */
    private void setPattern(String pattern) {
        policy.setFileNamePattern(pattern);
    }

    /** ------------------------------------------------------------
     *  Test that a normal start (no compression, sane indexes) works.
     *  ------------------------------------------------------------ */
    @Test
    public void testStartNormal() {
        setPattern("logs/app.%i.log");
        policy.start();

        assertTrue("policy should be started", policy.isStarted());
        assertEquals(7, policy.getMaxIndex());
        assertEquals(1, policy.getMinIndex());

        // compression mode should be NONE (default)
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    /** ------------------------------------------------------------
     *  Missing file‑name‑pattern must cause IllegalStateException.
     *  ------------------------------------------------------------ */
    @Test(expected = IllegalStateException.class)
    public void testStartMissingFileNamePattern() {
        // do NOT set a pattern
        policy.start(); // should throw
    }

    /** ------------------------------------------------------------
     *  Parent in prudent mode is not supported.
     *  ------------------------------------------------------------ */
    @Test(expected = IllegalStateException.class)
    public void testStartParentPrudentUnsupported() {
        appender.setPrudent(true);
        setPattern("logs/app.%i.log");
        policy.start(); // should throw because parent is prudent
    }

    /** ------------------------------------------------------------
     *  When maxIndex < minIndex the policy should correct maxIndex.
     *  ------------------------------------------------------------ */
    @Test
    public void testStartCorrectsInvertedIndexes() {
        policy.setMinIndex(5);
        policy.setMaxIndex(3);
        setPattern("logs/app.%i.log");
        policy.start();

        assertEquals("maxIndex should be corrected to minIndex", 5, policy.getMaxIndex());
    }

    /** ------------------------------------------------------------
     *  When the window size exceeds the allowed maximum it must be reduced.
     *  ------------------------------------------------------------ */
    @Test
    public void testStartReducesLargeWindow() {
        policy.setMinIndex(1);
        policy.setMaxIndex(30); // window size 29 > MAX_WINDOW_SIZE (20)
        setPattern("logs/app.%i.log");
        policy.start();

        int expectedMax = 1 + policy.getMaxWindowSize(); // 1 + 20 = 21
        assertEquals("maxIndex should be reduced to min+MAX_WINDOW_SIZE", expectedMax, policy.getMaxIndex());
    }

    /** ------------------------------------------------------------
     *  ZIP compression must create a zip‑entry‑file‑name‑pattern that uses
     *  the date token.
     *  ------------------------------------------------------------ */
    @Test
    public void testStartZipCompressionTransformsPattern() throws Exception {
        setPattern("logs/app.%i.zip");
        policy.start();

        assertEquals("compression mode should be ZIP", CompressionMode.ZIP, policy.getCompressionMode());

        // zipEntryFileNamePattern is private – access via reflection
        Field zipField = FixedWindowRollingPolicy.class.getDeclaredField("zipEntryFileNamePattern");
        zipField.setAccessible(true);
        FileNamePattern zipPattern = (FileNamePattern) zipField.get(policy);
        assertNotNull("zip entry file name pattern should be created", zipPattern);
        assertTrue("zip pattern must contain date token",
                zipPattern.getPattern().contains("%d{" + FixedWindowRollingPolicy.ZIP_ENTRY_DATE_PATTERN + "}"));
    }

    /** ------------------------------------------------------------
     *  Rollover must rename files according to the fixed‑window algorithm.
     *  ------------------------------------------------------------ */
    @Test
    public void testRolloverRenamesFiles() throws Exception {
        // configure a small window: min=1, max=3
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        setPattern(new File(tempDir, "log.%i.log").getAbsolutePath());

        // create dummy files: log.1.log, log.2.log, log.3.log (the oldest will be deleted)
        File f1 = new File(tempDir, "log.1.log");
        File f2 = new File(tempDir, "log.2.log");
        File f3 = new File(tempDir, "log.3.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // active file is the one configured in the dummy appender
        File active = new File(appender.getFile());
        assertTrue(active.createNewFile());

        policy.start(); // initialise internal helpers
        policy.rollover();

        // after rollover, the oldest (log.3.log) should be gone
        assertFalse("oldest file should be deleted", f3.exists());

        // log.2.log should be renamed to log.3.log
        File f3New = new File(tempDir, "log.3.log");
        assertTrue("log.2.log should have been renamed to log.3.log", f3New.exists());

        // log.1.log should be renamed to log.2.log
        File f2New = new File(tempDir, "log.2.log");
        assertTrue("log.1.log should have been renamed to log.2.log", f2New.exists());

        // active file should be renamed to log.1.log
        File f1New = new File(tempDir, "log.1.log");
        assertTrue("active file should have been renamed to log.1.log", f1New.exists());

        // original active file must no longer exist
        assertFalse("original active file should be gone", active.exists());
    }

    /** ------------------------------------------------------------
     *  getActiveFileName must return the parent's raw file property.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetActiveFileName() {
        setPattern("logs/app.%i.log");
        policy.start();
        assertEquals("active file name must match parent's file", appender.getFile(), policy.getActiveFileName());
    }

    /** ------------------------------------------------------------
     *  Simple getter / setter sanity checks.
     *  ------------------------------------------------------------ */
    @Test
    public void testGettersAndSetters() {
        policy.setMinIndex(2);
        policy.setMaxIndex(10);
        assertEquals(2, policy.getMinIndex());
        assertEquals(10, policy.getMaxIndex());
    }

    /** ------------------------------------------------------------
     *  Verify that getMaxWindowSize returns the default (20) and can be
     *  overridden by a subclass.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetMaxWindowSizeDefault() {
        assertEquals(20, policy.getMaxWindowSize());
    }

    /** ------------------------------------------------------------
     *  Subclass that overrides getMaxWindowSize – used to prove the hook.
     *  ------------------------------------------------------------ */
    private static class LargeWindowPolicy extends FixedWindowRollingPolicy {
        @Override protected int getMaxWindowSize() { return 50; }
    }

    @Test
    public void testSubclassOverridesMaxWindowSize() {
        LargeWindowPolicy lp = new LargeWindowPolicy();
        lp.setContext(new SimpleContext());
        lp.setParent(new DummyFileAppender());
        lp.setFileNamePattern("logs/app.%i.log");
        lp.setMinIndex(1);
        lp.setMaxIndex(100);
        lp.start();

        // because the overridden max window size is 50, the policy should trim to 51 (1 + 50)
        assertEquals(1 + 50, lp.getMaxIndex());
    }
}
