package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class RenameUtilTest {

    private RenameUtil renameUtil;
    private Context context; // dummy context – not used by the logic we test

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    @Before
    public void setUp() {
        renameUtil = new RenameUtil();
        // ContextAwareBase requires a context for status handling; we can set a simple stub
        context = new Context() {
            @Override public String getName() { return "test"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
        };
        renameUtil.setContext(context);
    }

    @After
    public void tearDown() {
        renameUtil = null;
    }

    // -------------------------------------------------------------------------
    // Public method signatures extracted from RenameUtil
    // -------------------------------------------------------------------------
    // public void rename(String src, String target) throws RolloverFailure
    // public void renameByCopying(String src, String target) throws RolloverFailure
    // public String toString()
    // -------------------------------------------------------------------------

    /**
     * Basic successful rename: source file exists and renameTo succeeds.
     */
    @Test
    public void testRename_Successful() throws Exception {
        File src = tmpFolder.newFile("src.txt");
        File target = new File(tmpFolder.getRoot(), "subdir/target.txt");

        // write something to src so we can later verify it moved
        try (FileWriter fw = new FileWriter(src)) {
            fw.write("hello");
        }

        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        assertFalse("Source file should no longer exist after rename", src.exists());
        assertTrue("Target file should exist after rename", target.exists());

        // verify content moved
        byte[] content = java.nio.file.Files.readAllBytes(target.toPath());
        assertEquals("hello", new String(content));
    }

    /**
     * Edge case: src and target are the same path – method should return silently.
     */
    @Test
    public void testRename_SameSourceAndTarget() throws Exception {
        File src = tmpFolder.newFile("same.txt");
        renameUtil.rename(src.getAbsolutePath(), src.getAbsolutePath());
        // No exception, and file still exists
        assertTrue(src.exists());
    }

    /**
     * Edge case: source file does not exist – expect RolloverFailure.
     */
    @Test(expected = RolloverFailure.class)
    public void testRename_SourceDoesNotExist() throws Exception {
        File src = new File(tmpFolder.getRoot(), "nonexistent.txt");
        File target = new File(tmpFolder.getRoot(), "target.txt");
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());
    }

    /**
     * Test renameByCopying: file should be copied and source deleted.
     */
    @Test
    public void testRenameByCopying() throws Exception {
        File src = tmpFolder.newFile("copySrc.txt");
        File target = new File(tmpFolder.getRoot(), "copyTarget.txt");

        try (FileWriter fw = new FileWriter(src)) {
            fw.write("copy‑content");
        }

        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        assertFalse("Source file should be deleted after copy‑rename", src.exists());
        assertTrue("Target file should exist after copy‑rename", target.exists());

        String copied = new String(java.nio.file.Files.readAllBytes(target.toPath()));
        assertEquals("copy‑content", copied);
    }

    /**
     * Test createMissingTargetDirsIfNecessary creates missing parent directories.
     */
    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        File target = new File(tmpFolder.getRoot(), "a/b/c/d.txt");
        // ensure parent directories do not exist
        assertFalse("Parent directories should not exist before test", target.getParentFile().exists());

        // invoke the protected method via reflection
        Method m = RenameUtil.class.getDeclaredMethod("createMissingTargetDirsIfNecessary", File.class);
        m.setAccessible(true);
        m.invoke(renameUtil, target);

        assertTrue("Parent directories should have been created", target.getParentFile().exists());
        assertTrue("Parent directories should be directories", target.getParentFile().isDirectory());
    }

    /**
     * Test areOnDifferentVolumes when target's parent does not exist – should return null.
     */
    @Test
    public void testAreOnDifferentVolumes_ParentMissing() throws Exception {
        File src = tmpFolder.newFile("srcVol.txt");
        File target = new File(tmpFolder.getRoot(), "nonexistentParent/target.txt");
        // ensure parent does not exist
        assertFalse("Parent of target must be missing for this test", target.getParentFile().exists());

        Method m = RenameUtil.class.getDeclaredMethod("areOnDifferentVolumes", File.class, File.class);
        m.setAccessible(true);
        Object result = m.invoke(renameUtil, src, target);
        assertNull("Result should be null when parent of target is missing", result);
    }

    /**
     * Test toString returns the expected constant string.
     */
    @Test
    public void testToString() {
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }

    // -------------------------------------------------------------------------
    // Additional edge‑case tests for rename when rename fails and fallback is NOT taken
    // (i.e., areOnDifferentVolumes returns false). We simulate a rename failure
    // by attempting to rename a directory onto an existing file.
    // -------------------------------------------------------------------------
    @Test
    public void testRename_FailureWithoutDifferentVolumes() throws Exception {
        // src is a directory; target is a regular file that already exists
        File srcDir = tmpFolder.newFolder("srcDir");
        File targetFile = tmpFolder.newFile("target.txt");

        // Attempt rename – on most platforms renameTo will fail because a directory
        // cannot be renamed onto an existing file.
        renameUtil.rename(srcDir.getAbsolutePath(), targetFile.getAbsolutePath());

        // Since rename failed and we cannot guarantee a different‑volume detection,
        // the source directory should still exist and the target file should be untouched.
        assertTrue("Source directory should still exist after failed rename", srcDir.exists());
        assertTrue("Target file should still exist after failed rename", targetFile.exists());
    }
}
