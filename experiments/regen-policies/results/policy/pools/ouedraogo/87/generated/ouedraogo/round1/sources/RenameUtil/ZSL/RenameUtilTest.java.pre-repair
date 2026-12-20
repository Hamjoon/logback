package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RenameUtilTest {

    /**
     * Small concrete subclass that records the messages passed to the
     * {@code addWarn}/{@code addInfo} methods.  This allows us to assert that the
     * correct warnings / infos have been emitted without having to rely on the
     * internal Logback status infrastructure.
     */
    private static class TestableRenameUtil extends RenameUtil {
        final List<String> warnings = new ArrayList<>();
        final List<String> infos = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }
    }

    private final List<Path> tempPaths = new ArrayList<>();

    /** Helper that creates a temporary directory and registers it for clean‑up. */
    private Path newTempDir() throws IOException {
        Path dir = Files.createTempDirectory("renameUtilTest");
        tempPaths.add(dir);
        return dir;
    }

    /** Helper that creates a temporary file with some content and registers it for clean‑up. */
    private Path newTempFile(Path dir, String name, String content) throws IOException {
        Path file = dir.resolve(name);
        Files.write(file, content.getBytes());
        tempPaths.add(file);
        return file;
    }

    /** Delete everything that was created during the test run. */
    @After
    public void cleanup() {
        // Delete in reverse order to avoid trying to delete non‑empty directories.
        for (int i = tempPaths.size() - 1; i >= 0; i--) {
            try {
                Files.deleteIfExists(tempPaths.get(i));
            } catch (IOException ignored) {
                // best‑effort clean‑up
            }
        }
        tempPaths.clear();
    }

    @Test
    public void renameWhenSourceAndTargetAreIdentical_ShouldWarnAndReturn() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        String path = "someFile.log";
        util.rename(path, path);

        assertEquals(1, util.warnings.size());
        assertTrue(util.warnings.get(0).contains("Source and target files are the same"));
    }

    @Test(expected = RolloverFailure.class)
    public void renameWhenSourceDoesNotExist_ShouldThrowRolloverFailure() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        // Use a path that is guaranteed not to exist.
        util.rename("non‑existent‑src.log", "target.log");
    }

    @Test
    public void renameSuccessful_ShouldMoveFileAndEmitInfos() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        Path srcDir = newTempDir();
        Path srcFile = newTempFile(srcDir, "src.log", "hello world");

        Path targetDir = newTempDir();
        String targetPath = targetDir.resolve("renamed.log").toString();

        // Perform rename
        util.rename(srcFile.toString(), targetPath);

        // Source must be gone, target must exist with the same content.
        assertFalse("Source file should have been removed", Files.exists(srcFile));
        assertTrue("Target file should exist", Files.isRegularFile(Paths.get(targetPath)));
        assertEquals("hello world", new String(Files.readAllBytes(Paths.get(targetPath))));

        // Verify informational messages
        assertTrue(util.infos.stream().anyMatch(m -> m.contains("Renaming file")));
    }

    @Test
    public void areOnDifferentVolumes_ParentIsNull_ShouldReturnNullAndWarn() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        // On Unix the root ("/") has no parent – we use it as the target file.
        File target = new File("/");

        // The method is package‑private; we can invoke it directly because the test
        // class lives in the same package.
        Boolean result = util.areOnDifferentVolumes(new File("any"), target);

        assertNull("Result should be null when parent is null", result);
        assertTrue(util.warnings.stream().anyMatch(m -> m.contains("Parent of target file")));
    }

    @Test
    public void areOnDifferentVolumes_ParentDoesNotExist_ShouldReturnNullAndWarn() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        // Create a temporary directory and then a non‑existent sub‑directory as the parent.
        Path tempDir = newTempDir();
        File nonExistentParent = tempDir.resolve("nonexistentParent").toFile();
        File target = new File(nonExistentParent, "someFile.log");

        // Ensure the parent really does not exist.
        assertFalse(nonExistentParent.exists());

        Boolean result = util.areOnDifferentVolumes(new File("any"), target);

        assertNull("Result should be null when parent does not exist", result);
        assertTrue(util.warnings.stream().anyMatch(m -> m.contains("Parent of target file") && m.contains("does not exist")));
    }

    @Test
    public void renameByCopying_ShouldCopyAndDeleteSource() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        Path srcDir = newTempDir();
        Path srcFile = newTempFile(srcDir, "src.log", "copy me");

        Path targetDir = newTempDir();
        String targetPath = targetDir.resolve("dest.log").toString();

        // Perform copy‑and‑delete operation.
        util.renameByCopying(srcFile.toString(), targetPath);

        // Source file must be gone, target file must contain the same data.
        assertFalse("Source file should have been deleted", Files.exists(srcFile));
        assertTrue("Target file should exist", Files.isRegularFile(Paths.get(targetPath)));
        assertEquals("copy me", new String(Files.readAllBytes(Paths.get(targetPath))));
    }

    @Test
    public void renameByCopying_WhenDeleteFails_ShouldWarnButKeepSource() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        // Create a directory that we will make read‑only so that deletion of its content fails.
        Path unreadableDir = newTempDir();
        Path srcFile = newTempFile(unreadableDir, "src.log", "cannot delete");

        // Make the directory non‑writable.
        File dirFile = unreadableDir.toFile();
        assertTrue(dirFile.setWritable(false));

        Path targetDir = newTempDir();
        String targetPath = targetDir.resolve("dest.log").toString();

        // Invoke renameByCopying – the copy should succeed, the delete should fail.
        util.renameByCopying(srcFile.toString(), targetPath);

        // Source file must still exist because deletion failed.
        assertTrue("Source file should still exist because delete failed", Files.exists(srcFile));
        // Target must have been created.
        assertTrue("Target file should exist", Files.isRegularFile(Paths.get(targetPath)));

        // Verify that a warning about inability to delete was recorded.
        assertTrue(util.warnings.stream().anyMatch(m -> m.contains("Could not delete")));

        // Restore write permission for clean‑up.
        dirFile.setWritable(true);
    }

    @Test
    public void createMissingTargetDirsIfNecessary_ShouldCreateParentDirectories() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        Path baseDir = newTempDir();
        File targetFile = baseDir.resolve("a/b/c/target.log").toFile();

        // Ensure parent chain does not exist.
        assertFalse("Parent should not exist before call", targetFile.getParentFile().exists());

        // This should create the missing directories.
        util.createMissingTargetDirsIfNecessary(targetFile);

        assertTrue("Parent directories must have been created", targetFile.getParentFile().exists());
    }

    @Test
    public void toString_ShouldReturnClassIdentifier() {
        RenameUtil util = new RenameUtil();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", util.toString());
    }
}
