package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RenameUtil}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal rename (success)</li>
 *   <li>rename where source and target are identical</li>
 *   <li>rename when source does not exist</li>
 *   <li>rename failure that triggers a copy‑by‑rename (different volumes)</li>
 *   <li>the {@code renameByCopying} utility method</li>
 *   <li>creation of missing target directories</li>
 *   <li>behaviour of {@code areOnDifferentVolumes} for edge cases</li>
 *   <li>the {@code toString} implementation</li>
 * </ul>
 *
 * <p>No mocking of Logback classes is performed – real temporary files and
 * directories are used.  A small concrete subclass of {@link RenameUtil}
 * captures the messages that the base class writes via {@code addInfo},
 * {@code addWarn} and {@code addError}.
 */
public class RenameUtilTest {

    /** Helper subclass that records messages emitted by ContextAwareBase. */
    private static class TestableRenameUtil extends RenameUtil {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warns.add(msg + " : " + ex);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex);
        }

        /** Expose the protected method for tests. */
        Boolean callAreOnDifferentVolumes(File src, File tgt) throws RolloverFailure {
            return super.areOnDifferentVolumes(src, tgt);
        }
    }

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("renameUtilTest").toFile();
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

    /** -----------------------------------------------------------------------
     *  1. rename – normal successful case
     * ----------------------------------------------------------------------- */
    @Test
    public void testRenameSuccess() throws Exception {
        // create source file
        File src = new File(tempDir, "src.txt");
        Files.write(src.toPath(), "hello".getBytes());

        // target in a different sub‑directory (parent does not yet exist)
        File target = new File(tempDir, "sub/target.txt");

        TestableRenameUtil util = new TestableRenameUtil();
        util.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist with same content
        assertFalse("source file should be deleted", src.exists());
        assertTrue("target file should exist", target.exists());
        assertArrayEquals(Files.readAllBytes(src.toPath()), new byte[0]); // src is gone
        assertEquals("hello", new String(Files.readAllBytes(target.toPath())));

        // no warnings should have been emitted
        assertTrue(util.warns.isEmpty());
        // an informational message about renaming must be present
        assertTrue(util.infos.stream().anyMatch(s -> s.contains("Renaming file")));
    }

    /** -----------------------------------------------------------------------
     *  2. rename – source and target are the same path
     * ----------------------------------------------------------------------- */
    @Test
    public void testRenameSameSourceAndTarget() throws Exception {
        File src = new File(tempDir, "same.txt");
        Files.write(src.toPath(), "data".getBytes());

        TestableRenameUtil util = new TestableRenameUtil();
        util.rename(src.getAbsolutePath(), src.getAbsolutePath());

        // file must remain untouched
        assertTrue(src.exists());
        assertEquals("data", new String(Files.readAllBytes(src.toPath())));

        // a warning about skipping must be recorded
        assertTrue(util.warns.stream()
                .anyMatch(m -> m.contains("Source and target files are the same")));
    }

    /** -----------------------------------------------------------------------
     *  3. rename – source does not exist → RolloverFailure
     * ----------------------------------------------------------------------- */
    @Test(expected = RolloverFailure.class)
    public void testRenameSourceDoesNotExist() throws Exception {
        File src = new File(tempDir, "doesNotExist.txt");
        File target = new File(tempDir, "target.txt");

        TestableRenameUtil util = new TestableRenameUtil();
        util.rename(src.getAbsolutePath(), target.getAbsolutePath());
    }

    /** -----------------------------------------------------------------------
     *  4. rename – rename fails and different‑volume detection forces copy‑by‑rename
     * ----------------------------------------------------------------------- */
    @Test
    public void testRenameFailureFallsBackToCopyWhenDifferentVolumes() throws Exception {
        // source file
        File src = new File(tempDir, "srcFail.txt");
        Files.write(src.toPath(), "payload".getBytes());

        // target file that already exists – most platforms will cause renameTo to fail
        File target = new File(tempDir, "targetFail.txt");
        Files.write(target.toPath(), "existing".getBytes());

        // Subclass that forces areOnDifferentVolumes to return true
        TestableRenameUtil util = new TestableRenameUtil() {
            @Override
            Boolean areOnDifferentVolumes(File srcFile, File targetFile) {
                return Boolean.TRUE; // simulate different volumes
            }
        };

        util.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // After the fallback the source must be gone and the target must contain the copied data
        assertFalse(src.exists());
        assertTrue(target.exists());
        assertEquals("payload", new String(Files.readAllBytes(target.toPath())));

        // Verify that the appropriate warnings were emitted
        assertTrue(util.warns.stream()
                .anyMatch(m -> m.contains("Failed to rename file")));
        assertTrue(util.warns.stream()
                .anyMatch(m -> m.contains("different file systems")));
    }

    /** -----------------------------------------------------------------------
     *  5. rename – rename fails and different‑volume detection reports false
     * ----------------------------------------------------------------------- */
    @Test
    public void testRenameFailureWithoutDifferentVolumes() throws Exception {
        File src = new File(tempDir, "srcNoCopy.txt");
        Files.write(src.toPath(), "xyz".getBytes());

        File target = new File(tempDir, "targetNoCopy.txt");
        Files.write(target.toPath(), "already".getBytes());

        // Subclass that forces areOnDifferentVolumes to return FALSE
        TestableRenameUtil util = new TestableRenameUtil() {
            @Override
            Boolean areOnDifferentVolumes(File srcFile, File targetFile) {
                return Boolean.FALSE; // same volume
            }
        };

        util.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // rename should have failed, source must still exist, target unchanged
        assertTrue(src.exists());
        assertTrue(target.exists());
        assertEquals("already", new String(Files.readAllBytes(target.toPath())));

        // warnings about leaving the file option must be present
        assertTrue(util.warns.stream()
                .anyMatch(m -> m.contains("Please consider leaving the [file] option")));
        assertTrue(util.warns.stream()
                .anyMatch(m -> m.contains(RenameUtil.RENAMING_ERROR_URL)));
    }

    /** -----------------------------------------------------------------------
     *  6. renameByCopying – copies file and deletes source
     * ----------------------------------------------------------------------- */
    @Test
    public void testRenameByCopying() throws Exception {
        File src = new File(tempDir, "copySrc.txt");
        Files.write(src.toPath(), "copy‑content".getBytes());

        File target = new File(tempDir, "copyTarget.txt");

        TestableRenameUtil util = new TestableRenameUtil();
        util.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be removed, target must contain identical content
        assertFalse(src.exists());
        assertTrue(target.exists());
        assertEquals("copy‑content", new String(Files.readAllBytes(target.toPath())));

        // no error should have been logged
        assertTrue(util.errors.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  7. createMissingTargetDirsIfNecessary – creates parent directories
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateMissingTargetDirsIfNecessary() throws Exception {
        File target = new File(tempDir, "deep/dir/structure/file.txt");
        // parent directories do not exist yet
        assertFalse(target.getParentFile().exists());

        TestableRenameUtil util = new TestableRenameUtil();
        util.createMissingTargetDirsIfNecessary(target);

        // parent directories must now exist
        assertTrue(target.getParentFile().exists());
        assertTrue(target.getParentFile().isDirectory());

        // no exception and no error messages
        assertTrue(util.errors.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  8. areOnDifferentVolumes – parent of target is null (root path)
     * ----------------------------------------------------------------------- */
    @Test
    public void testAreOnDifferentVolumesParentNull() throws Exception {
        // On Unix the root "/" has no parent; on Windows we use a drive root like "C:\"
        File root = new File(File.listRoots()[0].getAbsolutePath());
        File target = new File(root, "someFile.txt"); // parent of target is root, not null
        // To get a null parent we need to pass a File that represents the root itself:
        File targetWithNullParent = root; // getParentFile() == null

        TestableRenameUtil util = new TestableRenameUtil();

        Boolean result = util.callAreOnDifferentVolumes(new File("dummy"), targetWithNullParent);
        assertNull("Result should be null when parent of target is null", result);
    }

    /** -----------------------------------------------------------------------
     *  9. areOnDifferentVolumes – parent does not exist
     * ----------------------------------------------------------------------- */
    @Test
    public void testAreOnDifferentVolumesParentDoesNotExist() throws Exception {
        File nonExistingParent = new File(tempDir, "nonExistingParent");
        File target = new File(nonExistingParent, "file.txt");

        TestableRenameUtil util = new TestableRenameUtil();

        Boolean result = util.callAreOnDifferentVolumes(new File("dummy"), target);
        assertNull("Result should be null when parent of target does not exist", result);
    }

    /** -----------------------------------------------------------------------
     * 10. toString – returns the fully‑qualified class name
     * ----------------------------------------------------------------------- */
    @Test
    public void testToString() {
        RenameUtil util = new RenameUtil();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", util.toString());
    }
}
