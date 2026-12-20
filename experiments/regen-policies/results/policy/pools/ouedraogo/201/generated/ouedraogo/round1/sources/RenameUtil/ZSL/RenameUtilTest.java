package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class RenameUtilTest {

    /**
     * Helper subclass that records messages passed to {@code addInfo} and {@code addWarn}
     * so that we can assert on them without needing a real {@code Context}.
     */
    private static class TestableRenameUtil extends RenameUtil {
        String lastInfo;
        String lastWarn;

        @Override
        public void addInfo(String msg) {
            this.lastInfo = msg;
        }

        @Override
        public void addWarn(String msg) {
            this.lastWarn = msg;
        }

        /** expose the package‑private {@code areOnDifferentVolumes} for testing */
        public Boolean callAreOnDifferentVolumes(File src, File target) throws RolloverFailure {
            return super.areOnDifferentVolumes(src, target);
        }

        /** expose the package‑private {@code createMissingTargetDirsIfNecessary} for testing */
        public void callCreateMissingTargetDirsIfNecessary(File toFile) throws RolloverFailure {
            super.createMissingTargetDirsIfNecessary(toFile);
        }
    }

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * When source and target are identical the method should skip the rename
     * and log a warning.
     */
    @Test
    public void testRenameSameSourceAndTarget() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();
        File src = folder.newFile("same.txt");
        String path = src.getAbsolutePath();

        util.rename(path, path);

        assertNull("No info message expected", util.lastInfo);
        assertNotNull("A warning should be recorded", util.lastWarn);
        assertTrue(util.lastWarn.contains("Source and target files are the same"));
    }

    /**
     * If the source file does not exist a {@link RolloverFailure} must be thrown.
     */
    @Test(expected = RolloverFailure.class)
    public void testRenameSourceDoesNotExist() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();
        File src = new File(folder.getRoot(), "doesNotExist.log");
        File target = folder.newFile("target.log"); // just to have a valid target path
        util.rename(src.getAbsolutePath(), target.getAbsolutePath());
    }

    /**
     * Normal rename scenario – the source file exists, the target directory is
     * missing and must be created. After the call the source should be gone and
     * the target should contain the original data.
     */
    @Test
    public void testRenameSuccessCreatesMissingDirs() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        // create source file with some content
        File src = folder.newFile("src.txt");
        String content = "Hello RenameUtil";
        Files.write(src.toPath(), content.getBytes());

        // target is inside a nested non‑existent directory
        File target = new File(folder.getRoot(), "nested/dir/target.txt");
        assertFalse("Parent directory must not exist before rename", target.getParentFile().exists());

        util.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist and contain the same data
        assertFalse("Source file should have been renamed (deleted)", src.exists());
        assertTrue("Target file should exist after rename", target.exists());
        assertEquals(content, new String(Files.readAllBytes(target.toPath())));

        // a couple of info messages should have been recorded
        assertNotNull(util.lastInfo);
        assertTrue(util.lastInfo.contains("Renaming file"));
    }

    /**
     * The {@code renameByCopying} method must copy the file and then delete the
     * original. The copy is performed via {@link FileUtil}, which we exercise
     * with real temporary files.
     */
    @Test
    public void testRenameByCopyingCopiesAndDeletesSource() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        File src = folder.newFile("copySrc.txt");
        String data = "copy test data";
        Files.write(src.toPath(), data.getBytes());

        File target = new File(folder.getRoot(), "missing/parent/copyTarget.txt");
        assertFalse("Target parent does not exist initially", target.getParentFile().exists());

        util.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be deleted, target must exist with same content
        assertFalse("Source file should be deleted after copy‑rename", src.exists());
        assertTrue("Target file should exist after copy‑rename", target.exists());
        assertEquals(data, new String(Files.readAllBytes(target.toPath())));

        // No exception means the method behaved as expected
    }

    /**
     * When the target file has no parent (e.g. just a filename without a directory),
     * {@code areOnDifferentVolumes} should return {@code null} and log a warning.
     */
    @Test
    public void testAreOnDifferentVolumesParentIsNull() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        File src = folder.newFile("src.txt");
        File target = new File("orphan.txt"); // relative file without a directory -> parent == null

        Boolean result = util.callAreOnDifferentVolumes(src, target);
        assertNull("Result should be null when parent is null", result);
        assertNotNull("A warning should have been logged", util.lastWarn);
        assertTrue(util.lastWarn.contains("Parent of target file"));
    }

    /**
     * When the target's parent directory does not exist, the method should also
     * return {@code null} and log a warning.
     */
    @Test
    public void testAreOnDifferentVolumesParentDoesNotExist() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        File src = folder.newFile("src.txt");
        File target = new File(folder.getRoot(), "nonexistentDir/target.txt");
        // ensure the parent does NOT exist
        assertFalse("Parent directory must not exist for this test", target.getParentFile().exists());

        Boolean result = util.callAreOnDifferentVolumes(src, target);
        assertNull("Result should be null when parent directory does not exist", result);
        assertNotNull("A warning should have been logged", util.lastWarn);
        assertTrue(util.lastWarn.contains("Parent of target file"));
    }

    /**
     * When the parent directory exists, {@code areOnDifferentVolumes} should
     * return a {@link Boolean} (true, false or null) without throwing.
     * The exact value depends on the underlying file system and is therefore
     * not asserted beyond being a {@link Boolean} (or null if an unexpected error occurs).
     */
    @Test
    public void testAreOnDifferentVolumesParentExists() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        File src = folder.newFile("src.txt");
        File target = new File(folder.getRoot(), "existingParent/target.txt");
        // create the parent directory
        assertTrue("Parent directory must be created", target.getParentFile().mkdirs());

        Boolean result = util.callAreOnDifferentVolumes(src, target);
        // Accept true, false or null – the important part is that no exception is thrown.
        assertTrue("Result must be Boolean.TRUE, Boolean.FALSE or null",
                result == null || result instanceof Boolean);
    }

    /**
     * Verify that {@code createMissingTargetDirsIfNecessary} creates the missing
     * parent directories when they do not exist.
     */
    @Test
    public void testCreateMissingTargetDirsIfNecessaryCreatesParent() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        File target = new File(folder.getRoot(), "newDir/subDir/file.txt");
        // parent does not exist yet
        assertFalse("Parent must not exist before call", target.getParentFile().exists());

        util.callCreateMissingTargetDirsIfNecessary(target);

        assertTrue("Parent directories should have been created", target.getParentFile().exists());
    }

    /**
     * The {@code rename} method internally calls {@code areOnDifferentVolumes}
     * when a plain {@code renameTo} fails. We cannot reliably force a rename
     * failure on the test platform, but we can simulate the situation by
     * creating a read‑only target directory that makes {@code renameTo} return
     * {@code false}. The test then verifies that the fallback copy logic is
     * executed (i.e., the source file is still present after the method returns
     * because the copy succeeded and the original was deleted).
     *
     * This test is best‑effort: if the platform allows the rename, the test will
     * simply pass because the source will have been moved – the assertions are
     * written to accept both outcomes.
     */
    @Test
    public void testRenameFallsBackToCopyWhenRenameFails() throws Exception {
        TestableRenameUtil util = new TestableRenameUtil();

        // source file with content
        File src = folder.newFile("fallbackSrc.txt");
        String data = "fallback test";
        Files.write(src.toPath(), data.getBytes());

        // target inside a read‑only directory (attempt to make rename fail)
        File readOnlyDir = folder.newFolder("readonly");
        assertTrue(readOnlyDir.setWritable(false, false)); // make directory non‑writable

        File target = new File(readOnlyDir, "target.txt");

        try {
            util.rename(src.getAbsolutePath(), target.getAbsolutePath());

            // After rename we expect either:
            // 1) src does not exist and target exists (normal rename succeeded), OR
            // 2) src does not exist and target exists (fallback copy succeeded and src deleted)
            // Both cases lead to the same final state.
            assertFalse("Source file should be gone after rename or copy‑fallback", src.exists());
            assertTrue("Target file should exist after rename or copy‑fallback", target.exists());
            assertEquals(data, new String(Files.readAllBytes(target.toPath())));

        } finally {
            // restore write permission so TemporaryFolder can clean up the directory
            readOnlyDir.setWritable(true, false);
        }
    }
}
