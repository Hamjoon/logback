package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAwareBase;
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
import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicyTest {

    private File tempDir;
    private FixedWindowRollingPolicy policy;
    private FileAppender<Object> appender; // raw type is sufficient for the test

    @Before
    public void setUp() throws IOException {
        // create a temporary directory for file operations
        tempDir = File.createTempFile("fwrp-test", "");
        assertTrue(tempDir.delete());
        assertTrue(tempDir.mkdir());

        // instantiate the policy
        policy = new FixedWindowRollingPolicy();

        // create a simple FileAppender and point it to an active log file inside the temp directory
        appender = new FileAppender<>();
        // we do not need a real Context for the appender in these tests
        // the parent raw file property is read directly from the appender's "file" field
        // which we set via reflection (FileAppender has a protected "file" field)
        setAppenderFile(appender, new File(tempDir, "active.log").getAbsolutePath());

        // attach the parent to the policy
        policy.setParent(appender);
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    private void setAppenderFile(FileAppender<?> app, String filePath) {
        try {
            Field fileField = FileAppender.class.getDeclaredField("file");
            fileField.setAccessible(true);
            fileField.set(app, filePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void setPolicyField(String name, Object value) {
        try {
            Field f = FixedWindowRollingPolicy.class.getDeclaredField(name);
            f.setAccessible(true);
            f.set(policy, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    // -------------------------------------------------------------------------
    // Tests for start()
    // -------------------------------------------------------------------------

    @Test
    public void testStartWithValidPatternAndNoCompression() throws Exception {
        // pattern contains integer token and no compression suffix
        policy.setFileNamePattern(tempDir.getAbsolutePath() + "/log.%i.txt");
        policy.start();

        assertTrue(policy.isStarted());
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());

        // internal compressor should be non‑null
        Field compField = FixedWindowRollingPolicy.class.getDeclaredField("compressor");
        compField.setAccessible(true);
        Compressor compressor = (Compressor) compField.get(policy);
        assertNotNull(compressor);
    }

    @Test(expected = IllegalStateException.class)
    public void testStartFailsWhenPatternMissingIntegerToken() throws Exception {
        policy.setFileNamePattern(tempDir.getAbsolutePath() + "/log.txt"); // no %i
        policy.start(); // should throw IllegalStateException
    }

    @Test
    public void testStartAdjustsLargeWindowSize() throws Exception {
        // set a very large window (maxIndex - minIndex = 30)
        policy.setFileNamePattern(tempDir.getAbsolutePath() + "/log.%i.txt");
        policy.setMinIndex(1);
        policy.setMaxIndex(31); // 30 > MAX_WINDOW_SIZE (20)
        policy.start();

        // after start, maxIndex should be reduced to minIndex + MAX_WINDOW_SIZE (1+20 = 21)
        assertEquals(21, policy.getMaxIndex());
    }

    // -------------------------------------------------------------------------
    // Tests for getters / setters
    // -------------------------------------------------------------------------

    @Test
    public void testGetSetMinMaxIndex() {
        policy.setMinIndex(3);
        policy.setMaxIndex(8);
        assertEquals(3, policy.getMinIndex());
        assertEquals(8, policy.getMaxIndex());
    }

    // -------------------------------------------------------------------------
    // Tests for rollover() in NONE compression mode
    // -------------------------------------------------------------------------

    @Test
    public void testRolloverRenamesFilesWithoutCompression() throws Exception {
        // configure policy
        policy.setMinIndex(1);
        policy.setMaxIndex(3);
        policy.setFileNamePattern(tempDir.getAbsolutePath() + "/archived.%i.log");
        policy.start();

        // create dummy files: active.log, archived.1.log, archived.2.log, archived.3.log
        File active = new File(tempDir, "active.log");
        assertTrue(active.createNewFile());

        File f1 = new File(tempDir, "archived.1.log");
        File f2 = new File(tempDir, "archived.2.log");
        File f3 = new File(tempDir, "archived.3.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // invoke rollover
        policy.rollover();

        // after rollover:
        // - archived.3.log (oldest) should be deleted
        // - archived.2.log should be renamed to archived.3.log
        // - archived.1.log should be renamed to archived.2.log
        // - active.log should be renamed to archived.1.log
        assertFalse(new File(tempDir, "archived.3.log").exists()); // original 3 removed
        assertTrue(new File(tempDir, "archived.3.log").exists()); // new 3 (was 2)
        assertTrue(new File(tempDir, "archived.2.log").exists()); // new 2 (was 1)
        assertTrue(new File(tempDir, "archived.1.log").exists()); // new 1 (active)
        assertFalse(active.exists()); // active should be gone
    }

    // -------------------------------------------------------------------------
    // Tests for rollover() with GZ compression mode
    // -------------------------------------------------------------------------

    @Test
    public void testRolloverWithGzCompression() throws Exception {
        // pattern ending with .gz triggers GZ compression
        policy.setMinIndex(1);
        policy.setMaxIndex(2);
        policy.setFileNamePattern(tempDir.getAbsolutePath() + "/archived.%i.log.gz");
        policy.start();

        // create active file
        File active = new File(tempDir, "active.log");
        assertTrue(active.createNewFile());

        // create an existing archived.1.log.gz file to see it being shifted
        File existing = new File(tempDir, "archived.1.log.gz");
        assertTrue(existing.createNewFile());

        // invoke rollover
        policy.rollover();

        // After rollover:
        // - active.log should be compressed to archived.1.log.gz (overwrites previous)
        // - existing archived.1.log.gz should have been renamed to archived.2.log.gz
        assertTrue(new File(tempDir, "archived.2.log.gz").exists());
        assertTrue(new File(tempDir, "archived.1.log.gz").exists());
        assertFalse(active.exists());
    }

    // -------------------------------------------------------------------------
    // Tests for private helper transformFileNamePatternFromInt2Date()
    // (accessed via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void testTransformFileNamePatternFromInt2Date() throws Exception {
        // pattern with integer token
        String pattern = "logs/app-%i.log";
        setPolicyField("fileNamePatternStr", pattern);
        // make the private method accessible
        java.lang.reflect.Method m = FixedWindowRollingPolicy.class
                .getDeclaredMethod("transformFileNamePatternFromInt2Date", String.class);
        m.setAccessible(true);
        String transformed = (String) m.invoke(policy, pattern);
        // expected: replace %i with date token using ZIP_ENTRY_DATE_PATTERN
        String expected = "app-%d{yyyy-MM-dd_HHmm}.log";
        assertEquals(expected, transformed);
    }

    // -------------------------------------------------------------------------
    // Tests for getActiveFileName()
    // -------------------------------------------------------------------------

    @Test
    public void testGetActiveFileNameReturnsParentFileProperty() {
        // parent file property was set in setUp()
        String active = policy.getActiveFileName();
        assertNotNull(active);
        assertTrue(active.endsWith("active.log"));
    }
}
