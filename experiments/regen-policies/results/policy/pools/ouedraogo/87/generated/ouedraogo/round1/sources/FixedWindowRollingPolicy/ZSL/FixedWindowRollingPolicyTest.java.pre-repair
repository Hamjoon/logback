package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicyTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * Helper to create a simple FileAppender that points to a given file.
     */
    private FileAppender<Object> createFileAppender(File file, Context context) {
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(file.getAbsolutePath());
        // FileAppender does not need to be started for the purpose of the test
        return appender;
    }

    /**
     * Helper to write simple text into a file.
     */
    private void writeFile(File file, String content) throws IOException {
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(content);
        }
    }

    /**
     * Verify that start() succeeds with a valid integer token pattern and that
     * default indexes are honoured.
     */
    @Test
    public void testStartWithValidPattern_NoCompression() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);

        // parent appender (active file)
        File active = folder.newFile("active.log");
        writeFile(active, "active content");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);

        // pattern containing integer token only
        policy.setFileNamePattern("logs/app.%i.log");
        policy.start();

        assertTrue(policy.isStarted());
        assertEquals(7, policy.getMaxIndex()); // default
        assertEquals(1, policy.getMinIndex());
        // compression mode should be NONE
        assertEquals(CompressionMode.NONE, policy.getCompressionMode());
    }

    /**
     * Verify that start() correctly adjusts maxIndex when it is smaller than
     * minIndex.
     */
    @Test
    public void testStart_MaxIndexSmallerThanMinIndex_Adjusted() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);
        policy.setMaxIndex(2);
        policy.setMinIndex(5);

        File active = folder.newFile("active.log");
        writeFile(active, "x");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);
        policy.setFileNamePattern("logs/app.%i.log");
        policy.start();

        // after start, maxIndex should have been set to minIndex (5)
        assertEquals(5, policy.getMaxIndex());
        assertEquals(5, policy.getMinIndex());
    }

    /**
     * Verify that start() caps the window size to MAX_WINDOW_SIZE (20).
     */
    @Test
    public void testStart_WindowSizeCapped() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);
        policy.setMinIndex(1);
        // set a huge max index to exceed the limit
        policy.setMaxIndex(50);

        File active = folder.newFile("active.log");
        writeFile(active, "x");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);
        policy.setFileNamePattern("logs/app.%i.log");
        policy.start();

        // Expected maxIndex = minIndex + MAX_WINDOW_SIZE (20)
        assertEquals(1 + 20, policy.getMaxIndex());
    }

    /**
     * Verify that ZIP compression mode creates a zipEntryFileNamePattern
     * internally and that rollover creates a .zip file.
     */
    @Test
    public void testStartAndRollover_ZipCompression() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);
        policy.setMinIndex(1);
        policy.setMaxIndex(3);

        File active = folder.newFile("active.log");
        writeFile(active, "active zip content");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);
        // pattern with .zip suffix triggers ZIP compression mode
        policy.setFileNamePattern("logs/app.%i.zip");
        policy.start();

        assertEquals(CompressionMode.ZIP, policy.getCompressionMode());

        // create dummy existing rolled files 2 and 3
        File f2 = new File(folder.getRoot(), "logs/app.2.zip");
        f2.getParentFile().mkdirs();
        writeFile(f2, "old2");
        File f3 = new File(folder.getRoot(), "logs/app.3.zip");
        writeFile(f3, "old3");

        // Perform rollover
        policy.rollover();

        // After rollover, file app.3.zip should contain the previous app.2.zip content
        File expected3 = new File(folder.getRoot(), "logs/app.3.zip");
        assertTrue("app.3.zip must exist after rollover", expected3.exists());

        // app.2.zip should now be the compressed version of the active file
        File expected2 = new File(folder.getRoot(), "logs/app.2.zip");
        assertTrue("app.2.zip must exist after rollover", expected2.exists());

        // active file should be gone (renamed/compressed)
        assertFalse("Active file should be removed after compression", active.exists());
    }

    /**
     * Verify rollover with no compression (plain rename) works as expected.
     */
    @Test
    public void testRollover_NoCompression() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);
        policy.setMinIndex(1);
        policy.setMaxIndex(3);

        // Active file
        File active = folder.newFile("active.log");
        writeFile(active, "active content");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);
        policy.setFileNamePattern(folder.getRoot().getAbsolutePath() + "/logs/app.%i.log");
        policy.start();

        // Create rolled files 2 and 3
        File rolled2 = new File(folder.getRoot(), "logs/app.2.log");
        rolled2.getParentFile().mkdirs();
        writeFile(rolled2, "old2");
        File rolled3 = new File(folder.getRoot(), "logs/app.3.log");
        writeFile(rolled3, "old3");

        // Perform rollover
        policy.rollover();

        // app.3.log should be the former app.2.log
        File expected3 = new File(folder.getRoot(), "logs/app.3.log");
        assertTrue(expected3.exists());
        // app.2.log should now be the former active.log content
        File expected2 = new File(folder.getRoot(), "logs/app.2.log");
        assertTrue(expected2.exists());

        // Verify content of app.2.log matches original active content
        assertEquals("active content", org.apache.commons.io.FileUtils.readFileToString(expected2, "UTF-8"));

        // active file should have been renamed to app.1.log
        File expected1 = new File(folder.getRoot(), "logs/app.1.log");
        assertTrue(expected1.exists());
        // original active file should no longer exist
        assertFalse(active.exists());
    }

    /**
     * Verify rollover with GZ compression creates a .gz file.
     */
    @Test
    public void testRollover_GzCompression() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);
        policy.setMinIndex(1);
        policy.setMaxIndex(2);

        // Active file
        File active = folder.newFile("active.log");
        writeFile(active, "gzip content");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);
        // pattern ending with .gz triggers GZ compression
        policy.setFileNamePattern(folder.getRoot().getAbsolutePath() + "/logs/app.%i.gz");
        policy.start();

        // No prior rolled files
        // Perform rollover
        policy.rollover();

        // Expect app.1.gz to exist
        File gzFile = new File(folder.getRoot(), "logs/app.1.gz");
        assertTrue(gzFile.exists());

        // Active file should be removed after compression
        assertFalse(active.exists());
    }

    /**
     * Verify that start() throws IllegalStateException when fileNamePattern is not set.
     */
    @Test(expected = IllegalStateException.class)
    public void testStart_NoFileNamePattern_Throws() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);

        File active = folder.newFile("active.log");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);
        // Do NOT set fileNamePattern
        policy.start(); // should throw
    }

    /**
     * Verify that start() throws IllegalStateException when parent file property is missing.
     */
    @Test(expected = IllegalStateException.class)
    public void testStart_NoParentFile_Throws() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);

        // parent with no file set
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(ctx);
        policy.setParent(appender);
        policy.setFileNamePattern("logs/app.%i.log");
        policy.start(); // should throw because getParentsRawFileProperty() is null
    }

    /**
     * Helper to access the private zipEntryFileNamePattern via reflection for
     * verification of the transformation logic.
     */
    private FileNamePattern getZipEntryFileNamePattern(FixedWindowRollingPolicy policy) throws Exception {
        java.lang.reflect.Field f = FixedWindowRollingPolicy.class.getDeclaredField("zipEntryFileNamePattern");
        f.setAccessible(true);
        return (FileNamePattern) f.get(policy);
    }

    /**
     * Verify that the internal zip entry pattern is correctly transformed from %i to %d.
     */
    @Test
    public void testTransformFileNamePatternFromInt2Date() throws Exception {
        Context ctx = new ContextBase();
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setContext(ctx);
        File active = folder.newFile("active.log");
        writeFile(active, "x");
        FileAppender<Object> appender = createFileAppender(active, ctx);
        policy.setParent(appender);
        policy.setFileNamePattern("logs/app.%i.zip");
        policy.start();

        FileNamePattern zipPattern = getZipEntryFileNamePattern(policy);
        assertNotNull(zipPattern);
        String pattern = zipPattern.getPattern();
        assertTrue("Pattern should contain date token", pattern.contains("%d{" + FixedWindowRollingPolicy.ZIP_ENTRY_DATE_PATTERN + "}"));
        assertFalse("Pattern should not contain integer token", pattern.contains("%i"));
    }
}
