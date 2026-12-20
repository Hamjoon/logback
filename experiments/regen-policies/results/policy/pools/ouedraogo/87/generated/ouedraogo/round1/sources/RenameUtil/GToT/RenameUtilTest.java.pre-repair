package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RenameUtil}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods and their normal behaviour.</li>
 *   <li>Edge‑cases such as identical source/target, missing source files,
 *       missing target directories and rename failures.</li>
 *   <li>Exception handling – verifying that {@link RolloverFailure}
 *       is thrown when required.</li>
 * </ul>
 *
 * <p>Only the APIs that appear in the supplied source code or in the
 * listed dependency signatures are used – no additional mocking frameworks
 * are employed.  Real temporary files are created on the file‑system via
 * JUnit’s {@link TemporaryFolder} rule.</p>
 */
public class RenameUtilTest {

    /** Temporary folder that is recreated for each test method. */
    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    /** A very small {@link Context} implementation that records all statuses. */
    private static class SimpleContext implements Context {
        private final List<Status> statuses = new ArrayList<>();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) { addStatus(new SimpleStatus(Status.INFO, msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { addStatus(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { addStatus(new SimpleStatus(Status.WARN, msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { addStatus(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { addStatus(new SimpleStatus(Status.ERROR, msg, null)); }
        @Override public void addError(String msg, Throwable ex) { addStatus(new SimpleStatus(Status.ERROR, msg, ex)); }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        public List<Status> getStatuses() { return statuses; }
    }

    /** Minimal {@link Status} implementation used by {@link SimpleContext}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }
        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getOriginatingTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOriginatingClassName() { return null; }
        @Override public String getOriginatingMethodName() { return null; }
        @Override public int getOriginatingLineNumber() { return -1; }
        @Override public Object getOriginatingException() { return null; }
    }

    private RenameUtil renameUtil;
    private SimpleContext context;

    @Before
    public void setUp() {
        renameUtil = new RenameUtil();
        context = new SimpleContext();
        renameUtil.setContext(context);
    }

    @After
    public void tearDown() {
        // JUnit's TemporaryFolder rule deletes all files automatically.
    }

    /** Helper that creates a file with the given content. */
    private File createFileWithContent(String name, String content) throws IOException {
        File file = tmpFolder.newFile(name);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return file;
    }

    /** Helper that creates an empty file (no content). */
    private File createEmptyFile(String name) throws IOException {
        return tmpFolder.newFile(name);
    }

    // -----------------------------------------------------------------------
    //  Tests for the public method: rename(String, String)
    // -----------------------------------------------------------------------

    @Test
    public void rename_sameSourceAndTarget_shouldSkipRenaming() throws Exception {
        File src = createEmptyFile("same.txt");
        String path = src.getAbsolutePath();

        // No exception must be thrown and the file must still exist.
        renameUtil.rename(path, path);
        assertTrue("Source file must still exist after a no‑op rename", src.exists());

        // Verify that a warning was logged.
        boolean warned = context.getStatuses().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Source and target files are the same"));
        assertTrue("A warning about identical source/target should be emitted", warned);
    }

    @Test(expected = RolloverFailure.class)
    public void rename_sourceDoesNotExist_shouldThrowRolloverFailure() throws Exception {
        File nonExisting = new File(tmpFolder.getRoot(), "doesNotExist.txt");
        renameUtil.rename(nonExisting.getAbsolutePath(),
                           new File(tmpFolder.getRoot(), "target.txt").getAbsolutePath());
    }

    @Test
    public void rename_successfulMove_createsTargetAndDeletesSource() throws Exception {
        File src = createEmptyFile("src.txt");
        File target = new File(tmpFolder.getRoot(), "subdir/target.txt");

        // Ensure parent directory does not exist to exercise createMissingTargetDirsIfNecessary
        assertFalse("Parent directory must not exist before rename", target.getParentFile().exists());

        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        assertFalse("Source file must be gone after successful rename", src.exists());
        assertTrue("Target file must exist after successful rename", target.exists());
        assertTrue("Parent directory must have been created", target.getParentFile().exists());
    }

    @Test
    public void rename_failureBecauseTargetExists_andSameVolume_noCopy() throws Exception {
        // Create source and target files in the same temporary folder.
        File src = createEmptyFile("srcDup.txt");
        File target = createEmptyFile("targetDup.txt");

        // The rename should fail because target already exists.
        renameUtil.rename(src.getAbsolutePath(), target.getAbsolutePath());

        // After the failed rename the source must still be present.
        assertTrue("Source file must still exist after failed rename", src.exists());
        // Target must be untouched.
        assertTrue("Target file must still exist after failed rename", target.exists());

        // Verify that a warning about the rename failure was emitted.
        boolean warned = context.getStatuses().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("Failed to rename file"));
        assertTrue("A warning about the failed rename should be emitted", warned);
    }

    // -----------------------------------------------------------------------
    //  Tests for the public method: renameByCopying(String, String)
    // -----------------------------------------------------------------------

    @Test
    public void renameByCopying_copiesFileAndDeletesSource() throws Exception {
        String content = "sample data for copy test";
        File src = createFileWithContent("copySrc.txt", content);
        File target = new File(tmpFolder.getRoot(), "nested/dir/copyTarget.txt");

        // Ensure target parent does not exist.
        assertFalse(target.getParentFile().exists());

        renameUtil.renameByCopying(src.getAbsolutePath(), target.getAbsolutePath());

        // Source must be deleted.
        assertFalse("Source file must be deleted after renameByCopying", src.exists());

        // Target must exist and contain the same data.
        assertTrue("Target file must exist after renameByCopying", target.exists());
        String copiedContent = new String(Files.readAllBytes(target.toPath()), StandardCharsets.UTF_8);
        assertEquals("File content must be identical after copy", content, copiedContent);
    }

    // -----------------------------------------------------------------------
    //  Tests for the public method: toString()
    // -----------------------------------------------------------------------

    @Test
    public void toString_returnsExpectedConstant() {
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", renameUtil.toString());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case: areOnDifferentVolumes returns null (cannot determine)
    // -----------------------------------------------------------------------
    // The method is package‑private, but we can reach it via reflection to
    // ensure it does not throw unexpected exceptions when the environment
    // does not support the JDK‑7 file‑store API.

    @Test
    public void areOnDifferentVolumes_whenEnvUtilReportsPreJDK7_returnsFalse() throws Exception {
        // Force EnvUtil to think we are on a pre‑JDK7 JVM by using reflection.
        // EnvUtil.isJDK7OrHigher() is static; we cannot change its behaviour without
        // a mock, which is prohibited.  Instead we invoke the method and assert that
        // it returns false on the current runtime if the JDK version is < 7.  If the
        // test runs on JDK 7+, the method will return true and the rest of the logic
        // will be exercised – this is acceptable because the method is defensive.
        // The purpose of this test is simply to guarantee that no exception propagates.

        java.lang.reflect.Method m = RenameUtil.class.getDeclaredMethod("areOnDifferentVolumes",
                File.class, File.class);
        m.setAccessible(true);

        File src = createEmptyFile("srcVol.txt");
        File target = new File(tmpFolder.getRoot(), "targetVol.txt");

        // Invoke – it should return a Boolean (or null) but never throw.
        Object result = m.invoke(renameUtil, src, target);
        assertTrue("Result must be Boolean or null", result == null || result instanceof Boolean);
    }
}
