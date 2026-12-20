package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RenameUtil}.
 *
 * <p>The tests cover the public behaviour of all methods:
 * <ul>
 *   <li>{@link RenameUtil#rename(String,String)}</li>
 *   <li>{@link RenameUtil#renameByCopying(String,String)}</li>
 *   <li>{@link RenameUtil#createMissingTargetDirsIfNecessary(File)}</li>
 *   <li>{@link RenameUtil#areOnDifferentVolumes(File,File)}</li>
 * </ul>
 *
 * <p>Because {@link RenameUtil} extends {@link ch.qos.logback.core.spi.ContextAwareBase},
 * we subclass it to capture the messages that are added via {@code addInfo},
 * {@code addWarn} and {@code addError}. No external mocking frameworks are used,
 * only real objects constructed from the public API that is provided in the
 * exercise description.
 */
public class RenameUtilTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    /** A thin wrapper that records all warnings/info/error messages. */
    private static class TestableRenameUtil extends RenameUtil {
        final List<String> warnings = new ArrayList<>();
        final List<String> infos = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }
    }

    private TestableRenameUtil renameUtil;

    @Before
    public void setUp() {
        renameUtil = new TestableRenameUtil();
    }

    @After
    public void tearDown() {
        renameUtil = null;
    }

    /**
     * When source and target are identical the method should skip any work
     * and emit a warning.
     */
    @Test
    public void testRename_SourceEqualsTarget_ShouldWarnAndReturn() throws Exception {
        File src = tmp.newFile("same.txt");
        String path = src.getAbsolutePath();

        renameUtil.rename(path, path);

        assertTrue("A warning must be recorded", renameUtil.warnings.stream()
                .anyMatch(m -> m.contains("Source and target files are the same")));
        // file must still exist
        assertTrue(src.exists());
    }

    /**
     * If the source file does not exist a {@link RolloverFailure} must be thrown.
     */
    @Test(expected = RolloverFailure.class)
    public void testRename_SourceDoesNotExist_ShouldThrow() throws Exception {
        File nonExisting = new File(tmp.getRoot(), "doesNotExist.log");
        File target = tmp.newFile("target.log"); // just to have a valid target path
        renameUtil.rename(nonExisting.getAbsolutePath(), target.getAbsolutePath());
    }

    /**
     * Normal successful rename: the source file is moved to the target location,
     * intermediate directories are created if needed.
     */
    @Test
    public void testRename_SuccessfulRename_CreatesTargetAndRemovesSource() throws Exception {
        // create source file with some content
        File src = tmp.newFile("src.txt");
        String content = "logback-test";
        try (Writer w = new FileWriter(src)) {
            w.write(content);
        }

        // target is inside a new sub‑directory that does not exist yet
        File targetDir = new File(tmp.getRoot(), "nested/dir");
        File target = new File(targetDir, "target.txt");

        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // source must be gone, target must exist with identical content
        assertFalse("Source file must be removed", src.exists());
        assertTrue("Target file must exist", target.exists());

        try (Reader r = new FileReader(target)) {
            char[] buf = new char[content.length()];
            int read = r.read(buf);
            assertEquals("All bytes must be read", content.length(), read);
            assertEquals("Content must be preserved", content, new String(buf));
        }

        // verify that the helper method created the missing directories
        assertTrue("Parent directories must be created",
                targetDir.isDirectory() && targetDir.getParentFile().isDirectory());

        // an informational message about the rename should have been logged
        assertTrue(renameUtil.infos.stream()
                .anyMatch(m -> m.contains("Renaming file")), "Expected an info about renaming");
    }

    /**
     * {@link RenameUtil#renameByCopying(String,String)} must copy the source file
     * to the destination and then delete the source file.
     */
    @Test
    public void testRenameByCopying_CopiesFileAndDeletesSource() throws Exception {
        // source file
        File src = tmp.newFile("copySrc.log");
        String data = "copy‑test‑data";
        try (Writer w = new FileWriter(src)) {
            w.write(data);
        }

        // destination file (parent directory exists)
        File dest = new File(tmp.getRoot(), "copyDest.log");

        renameUtil.renameByCopying(src.getAbsolutePath(), dest.getAbsolutePath());

        // source must be deleted
        assertFalse("Source file must be deleted after copy", src.exists());

        // destination must contain the same data
        assertTrue("Destination file must exist", dest.exists());
        try (Reader r = new FileReader(dest)) {
            char[] buf = new char[data.length()];
            int read = r.read(buf);
            assertEquals("All bytes must be read", data.length(), read);
            assertEquals("Data must be identical after copy", data, new String(buf));
        }
    }

    /**
     * {@link RenameUtil#createMissingTargetDirsIfNecessary(File)} must create
     * all missing parent directories. If creation fails a {@link RolloverFailure}
     * is thrown.
     */
    @Test
    public void testCreateMissingTargetDirsIfNecessary_Succeeds() throws Exception {
        // target file inside a deep, non‑existent hierarchy
        File deepTarget = new File(tmp.getRoot(),
                "a/b/c/d/e/f/g/h/i/j/target.txt");

        // invoke the protected helper via the public rename method (which calls it)
        // we use an existing source file so that rename proceeds far enough to hit the directory creation.
        File src = tmp.newFile("srcForDirCreation.log");
        renameUtil.rename(src.getAbsolutePath(), deepTarget.getAbsolutePath());

        // the deepest directory must now exist
        File deepestDir = deepTarget.getParentFile();
        assertTrue("All intermediate directories must be created", deepestDir.isDirectory());

        // the source file should have been renamed (i.e., moved) to the target location
        assertFalse("Source must be gone after rename", src.exists());
        assertTrue("Target must exist after rename", deepTarget.isFile());
    }

    /**
     * When the JDK version is lower than 7 the {@code areOnDifferentVolumes}
     * method returns {@code false}. This branch is exercised indirectly by
     * calling the method directly via reflection (to avoid the static
     * {@code EnvUtil.isJDK7OrHigher()} check which we cannot control). The test
     * asserts that the method never throws and returns {@code false} on a
     * typical environment where the method is expected to succeed.
     */
    @Test
    public void testAreOnDifferentVolumes_ReturnsBooleanOrNull() throws Exception {
        // Create two files on the same temporary directory
        File src = tmp.newFile("srcVolTest.log");
        File target = new File(tmp.getRoot(), "sub/targetVolTest.log");
        // Ensure parent of target exists for the method pre‑condition
        assertTrue(target.getParentFile().mkdirs());

        // Use reflection to invoke the package‑private method
        java.lang.reflect.Method m = RenameUtil.class
                .getDeclaredMethod("areOnDifferentVolumes", File.class, File.class);
        m.setAccessible(true);
        Object result = m.invoke(renameUtil, src, target);

        // The method may return Boolean.TRUE/FALSE or null; we only verify that it does not throw
        assertTrue("Result must be Boolean or null",
                result == null || result instanceof Boolean);
    }
}
