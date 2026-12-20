package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.jupiter.api.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;

@ExtendWith(MockitoExtension.class)
class FileUtil_createMissingParentDirectories_Test {

    /**
     * Shared test fixtures
     */
    private static Context context;

    private static FileUtil fileUtil;

    private static List<File> cleanupList;

    // makes the output folder unique per test run
    private static int diff;

    /**
     * Simple {@link SecurityManager} implementation that throws a
     * {@link SecurityException} whenever a write operation targets a path that
     * starts with {@code deniedPath}.
     */
    private static class DenyingSecurityManager extends SecurityManager {

        private final String deniedPath;

        DenyingSecurityManager(String deniedPath) {
            this.deniedPath = deniedPath;
        }

        @Override
        public void checkWrite(String file) {
            if (file != null && file.startsWith(deniedPath)) {
                throw new SecurityException("Write access denied to " + file);
            }
            // otherwise allow
        }

        // The base SecurityManager implementation checks all permissions via this
        // method, so we must override it to avoid the default "throw if not allowed"
        // behaviour for unrelated permissions.
        @Override
        public void checkPermission(Permission perm) {
            // allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // allow everything else
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // initialise static fixtures once for the whole test class
        context = new ContextBase();
        fileUtil = new FileUtil(context);
        cleanupList = new ArrayList<>();
        diff = new Random().nextInt(10_000);
    }

    @AfterEach
    void teardownAfterEach() {
        // delete every file / directory that a test asked us to clean up.
        // Deleting a directory that still contains files fails on some platforms,
        // therefore we delete children first.
        for (File f : cleanupList) {
            deleteRecursively(f);
        }
        cleanupList.clear();
    }

    /**
     * Helper that removes a file or directory tree
     */
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        // ignore the boolean result – we only care that an attempt was made
        file.delete();
    }

    @Test
    void createsSingleMissingParentDirectory() {
        // a file whose parent does not exist yet
        File file = new File(CoreTestConstants.OUTPUT_DIR_PREFIX + "/fu" + diff + "/testing.txt");
        // remember what we have to delete later
        cleanupList.add(file);
        cleanupList.add(file.getParentFile());
        assertFalse(file.getParentFile().exists(), "pre‑condition: parent directory must not exist");
        assertTrue(FileUtil.createMissingParentDirectories(file), "method should report success");
        assertTrue(file.getParentFile().exists(), "parent directory should have been created");
    }

    @Test
    void createsNestedMissingParentDirectories() {
        // two levels of missing directories
        File file = new File(CoreTestConstants.OUTPUT_DIR_PREFIX + "/fu" + diff + "/bla/testing.txt");
        cleanupList.add(file);
        // bla
        cleanupList.add(file.getParentFile());
        // fu<diff>
        cleanupList.add(file.getParentFile().getParentFile());
        assertFalse(file.getParentFile().exists(), "pre‑condition: deepest parent must not exist");
        assertTrue(FileUtil.createMissingParentDirectories(file));
        assertTrue(file.getParentFile().exists(), "deepest parent should now exist");
        assertTrue(file.getParentFile().getParentFile().exists(), "intermediate parent should also exist");
    }

    @Test
    void doesNotFailWhenParentAlreadyExists() {
        // create the directory hierarchy beforehand
        File target = new File(CoreTestConstants.OUTPUT_DIR_PREFIX + "/fu" + diff + "/alreadyExists.txt");
        cleanupList.add(target);
        cleanupList.add(target.getParentFile());
        assertTrue(target.getParentFile().mkdirs(), "setup: parent directory must exist before invoking the method");
        // method should simply return true and leave the existing hierarchy untouched
        assertTrue(FileUtil.createMissingParentDirectories(target));
        assertTrue(target.getParentFile().exists(), "existing parent directory must still exist");
    }

    @Test
    void acceptsFileWithoutParentSpecification() {
        // a plain file name – no parent component at all
        File file = new File("testing.txt");
        // No cleanup required because the method should *not* create anything on disk
        assertTrue(FileUtil.createMissingParentDirectories(file), "method must return true when there is no parent to create");
    }

    @Test
    void integratesWithInstanceMethodCopy() throws Exception {
        // This test demonstrates that the static helper works together with the
        // instance method `copy` (which internally also calls the helper).
        // It mirrors the original test suite's behaviour but keeps the focus
        // on the static method.
        String dir = CoreTestConstants.OUTPUT_DIR_PREFIX + "/fu" + diff;
        File dirFile = new File(dir);
        cleanupList.add(dirFile);
        assertTrue(dirFile.mkdir(), "setup: output directory must be created");
        // source file shipped with Logback's test resources
        String src = CoreTestConstants.TEST_INPUT_PREFIX + "compress1.copy";
        String target = dir + "/copyingWorks.txt";
        // remember the target for later cleanup
        cleanupList.add(new File(target));
        // invoke the instance method – it will call the static helper internally
        fileUtil.copy(src, target);
        // a very light verification that the copy succeeded (size equality)
        File srcFile = new File(src);
        File tgtFile = new File(target);
        assertEquals(srcFile.length(), tgtFile.length(), "copied file should have the same size as the source");
    }

    /**
     * The JSON spec expects a {@link NullPointerException} when a {@code null}
     * {@link File} reference is supplied. The method dereferences the argument
     * immediately, so the exception should be thrown before any filesystem
     * interaction.
     */
    @Test
    void nullFileArgument_throwsNullPointerException() {
        File nullFile = null;
        Executable call = () -> FileUtil.createMissingParentDirectories(nullFile);
        assertThrows(NullPointerException.class, call, "Passing null should result in a NullPointerException");
    }

    /**
     * When a {@link SecurityManager} forbids write access to the directory that
     * would be created, {@code parent.mkdirs()} throws a {@link SecurityException}.
     * The method does not catch it, therefore the exception must propagate to
     * the caller.
     *
     * <p>This test installs a custom {@code SecurityManager} that throws a
     * {@code SecurityException} for a specific path, invokes the method and
     * finally restores the original manager.</p>
     */
    @Test
    void securityManagerDeniesDirectoryCreation_throwsSecurityException() {
        // Prepare a temporary directory that we will *not* create.
        // The parent path is the one the SecurityManager will block.
        String restrictedParentPath = CoreTestConstants.OUTPUT_DIR_PREFIX + "/restricted" + diff;
        File restrictedParent = new File(restrictedParentPath);
        File fileInsideRestricted = new File(restrictedParent, "file.log");
        // remember the file for possible cleanup (should remain non‑existent)
        cleanupList.add(fileInsideRestricted);
        cleanupList.add(restrictedParent);
        // Save the current manager so we can restore it later
        SecurityManager originalSM = System.getSecurityManager();
        // Try to install our denying security manager. If the VM does not support
        // the Security Manager API we catch the UnsupportedOperationException and
        // simply return – the test is not applicable on such runtimes.
        try {
            System.setSecurityManager(new DenyingSecurityManager(restrictedParent.getAbsolutePath()));
        } catch (UnsupportedOperationException e) {
            // SecurityManager not supported – skip the test.
            // just in case
            System.setSecurityManager(originalSM);
            return;
        }
        try {
            Executable call = () -> FileUtil.createMissingParentDirectories(fileInsideRestricted);
            assertThrows(SecurityException.class, call, "When the SecurityManager denies write access, the method must propagate SecurityException");
        } finally {
            // Always restore the original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(originalSM);
        }
    }
}
