package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RenameUtilTest {

    private RenameUtil renameUtil;
    private File tempDir;

    /** Simple {@link StatusManager} implementation that just records the added {@link Status} objects. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods of the interface are not used by the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void addAll(List<Status> statusList) {}
    }

    /** Minimal {@link Context} implementation that only supplies a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return statusManager; }

        // The rest of the Context API is irrelevant for these tests.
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
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) {}
        @Override public int getMaxCallerDataDepth() { return 0; }
        @Override public void setContextName(String contextName) {}
        @Override public void register(Object o) {}
        @Override public void deregister(Object o) {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
    }

    @Before
    public void setUp() throws IOException {
        renameUtil = new RenameUtil();
        renameUtil.setContext(new SimpleContext());

        // Create a temporary directory that will be used for all file‑system tests.
        tempDir = Files.createTempDirectory("RenameUtilTest").toFile();
        tempDir.deleteOnExit();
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

    /**
     * Test the early‑exit path when source and target are identical.
     */
    @Test
    public void testRename_SameSourceAndTarget() throws Exception {
        String path = new File(tempDir, "same.txt").getAbsolutePath();
        renameUtil.rename(path, path); // should simply return without exception
        // No exception = pass
    }

    /**
     * Test that a missing source file causes a {@link RolloverFailure}.
     */
    @Test(expected = RolloverFailure.class)
    public void testRename_SourceDoesNotExist() throws Exception {
        String src = new File(tempDir, "doesNotExist.log").getAbsolutePath();
        String target = new File(tempDir, "target.log").getAbsolutePath();
        renameUtil.rename(src, target);
    }

    /**
     * Test a successful rename where the target directory already exists.
     */
    @Test
    public void testRename_Successful() throws Exception {
        File srcFile = new File(tempDir, "src.log");
        File targetFile = new File(tempDir, "subdir/target.log");

        // ensure parent of target exists
        assertTrue(targetFile.getParentFile().mkdirs());

        // create source file
        assertTrue(srcFile.createNewFile());

        renameUtil.rename(srcFile.getAbsolutePath(), targetFile.getAbsolutePath());

        assertFalse("source file must be gone after rename", srcFile.exists());
        assertTrue("target file must exist after rename", targetFile.isFile());
    }

    /**
     * Test {@link RenameUtil#renameByCopying(String, String)} – the file should be copied
     * and the original deleted.
     */
    @Test
    public void testRenameByCopying() throws Exception {
        File src = new File(tempDir, "copySrc.txt");
        File target = new File(tempDir, "nested/target.txt");

        // write some content to the source file
        String content = "Hello, Logback!";
        Files.write(src.toPath(), content.getBytes());

        // ensure target parent does not exist – renameByCopying must create it via FileUtil.copy
        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        assertFalse("source file must be deleted after copy", src.exists());
        assertTrue("target file must exist after copy", target.isFile());

        String copiedContent = new String(Files.readAllBytes(target.toPath()));
        assertEquals("content must be identical after copying", content, copiedContent);
    }

    /**
     * Test {@link RenameUtil#createMissingTargetDirsIfNecessary(File)} creates missing
     * parent directories and throws {@link RolloverFailure} when creation fails.
     */
    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        File target = new File(tempDir, "a/b/c/d/e.txt");
        // parent directories do not exist at this point
        renameUtil.createMissingTargetDirsIfNecessary(target);
        assertTrue("parent directories must have been created", target.getParentFile().exists());

        // Simulate failure by making the parent a file (cannot be a directory)
        File badParent = target.getParentFile();
        deleteRecursively(badParent);
        assertTrue(badParent.createNewFile()); // now a plain file

        try {
            renameUtil.createMissingTargetDirsIfNecessary(target);
            fail("Expected RolloverFailure because parent cannot be turned into a directory");
        } catch (RolloverFailure e) {
            // expected
        }
    }

    /**
     * Test {@link RenameUtil#areOnDifferentVolumes(File, File)} returns {@code null}
     * when the target parent does not exist.
     */
    @Test
    public void testAreOnDifferentVolumes_ParentDoesNotExist() throws Exception {
        // source file (doesn't need to exist for this branch)
        File src = new File(tempDir, "src.txt");

        // target whose parent directory is deliberately missing
        File target = new File(tempDir, "nonexistentParent/target.txt");
        // ensure the parent truly does not exist
        deleteRecursively(target.getParentFile());

        Boolean result = renameUtil.areOnDifferentVolumes(src, target);
        assertNull("Result should be null when target parent does not exist", result);
    }

    /**
     * Verify {@link RenameUtil#toString()} returns the expected constant string.
     */
    @Test
    public void testToString() {
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }
}
