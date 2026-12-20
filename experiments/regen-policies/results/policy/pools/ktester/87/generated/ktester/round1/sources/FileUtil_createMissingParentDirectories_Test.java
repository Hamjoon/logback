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
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ExtendWith(MockitoExtension.class)
class FileUtil_createMissingParentDirectories_Test {

    /**
     * Shared random suffix to avoid clashes with other tests / runs
     */
    private static int diff;

    /**
     * Instance fields that are re‑initialised before each test
     */
    private Context context;

    private FileUtil fileUtil;

    private List<File> cleanupList;

    /**
     * Custom {@link File} subclass that throws {@link SecurityException}
     * from {@code getParentFile()} to simulate a security manager that denies
     * access to the parent path.
     */
    private static final class SecureFile extends File {

        SecureFile(String pathname) {
            super(pathname);
        }

        @Override
        public File getParentFile() {
            throw new SecurityException("Access to parent denied");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // generate a pseudo‑random suffix once for the whole test class
        diff = new Random().nextInt(10_000);
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh context and util for every test – no state is kept between tests
        context = new ContextBase();
        fileUtil = new FileUtil(context);
        cleanupList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // delete everything we asked the test to create (files and directories)
        for (File f : cleanupList) {
            // delete may fail on Windows if the file is still open; ignore the result
            f.delete();
        }
    }

    @Test
    void checkParentCreationInquiryAndSubsequentCreation() {
        // a file whose parent directory does not exist yet
        File file = new File(CoreTestConstants.OUTPUT_DIR_PREFIX + "/fu" + diff + "/testing.txt");
        // schedule clean‑up of both the file (if it gets created) and its parent directory
        cleanupList.add(file);
        cleanupList.add(file.getParentFile());
        assertFalse(file.getParentFile().exists(), "Parent directory should not exist before the call");
        assertTrue(FileUtil.createMissingParentDirectories(file), "Method should return true when it creates the missing parent");
        assertTrue(file.getParentFile().exists(), "Parent directory must exist after the call");
    }

    @Test
    void checkDeeperParentCreationInquiryAndSubsequentCreation() {
        // a file two levels deep under a non‑existent hierarchy
        File file = new File(CoreTestConstants.OUTPUT_DIR_PREFIX + "/fu" + diff + "/bla/testing.txt");
        cleanupList.add(file);
        // .../bla
        cleanupList.add(file.getParentFile());
        // .../fu<diff>
        cleanupList.add(file.getParentFile().getParentFile());
        assertFalse(file.getParentFile().exists(), "Deep parent directory should not exist before the call");
        assertTrue(FileUtil.createMissingParentDirectories(file), "Method should succeed even for deep missing hierarchies");
        assertTrue(file.getParentFile().exists(), "Deep parent directory must exist after the call");
    }

    @Test
    void createParentDirIgnoresExistingDir() {
        // create the directory hierarchy beforehand
        String target = CoreTestConstants.OUTPUT_DIR_PREFIX + "/fu" + diff + "/testing.txt";
        File file = new File(target);
        cleanupList.add(file);
        cleanupList.add(file.getParentFile());
        assertTrue(file.getParentFile().mkdirs(), "Setup: parent directory should be created successfully");
        assertTrue(file.getParentFile().exists(), "Setup: parent directory must exist before invoking the method");
        // method should simply return true and do nothing harmful
        assertTrue(FileUtil.createMissingParentDirectories(file), "Method should return true when parent already exists");
    }

    @Test
    void createParentDirAcceptsNoParentSpecified() {
        // a file in the current working directory – no parent component
        File file = new File("testing.txt");
        // no cleanup required because we never create the file
        assertTrue(FileUtil.createMissingParentDirectories(file), "Method must return true when the file has no parent directory");
    }

    @Test
    void parentDirectoryNotSpecified_nullParent() {
        // "new File(\"test.txt\")" – no parent component
        File file = new File("test.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file), "A file without a parent should be treated as a no‑op and return true");
    }

    @Test
    void parentDirectoryAlreadyExists(@TempDir Path tempDir) throws IOException {
        // create a nested directory structure beforehand
        File existingParent = new File(tempDir.toFile(), "existing/sub");
        assertTrue(existingParent.mkdirs(), "Setup: create existing parent hierarchy");
        File file = new File(existingParent, "file.txt");
        cleanupList.add(file);
        cleanupList.add(existingParent);
        assertTrue(FileUtil.createMissingParentDirectories(file), "When the parent already exists the method should simply return true");
    }

    @Test
    void parentDirectoryDoesNotExistButCanBeCreated(@TempDir Path tempDir) {
        // target path where none of the parent directories exist yet
        File file = new File(tempDir.toFile(), "newDir1/newDir2/file.txt");
        cleanupList.add(file);
        // newDir2
        cleanupList.add(file.getParentFile());
        // newDir1
        cleanupList.add(file.getParentFile().getParentFile());
        assertFalse(file.getParentFile().exists(), "Pre‑condition: parent directories must not exist");
        assertTrue(FileUtil.createMissingParentDirectories(file), "Method should create missing parents and return true");
        assertTrue(file.getParentFile().exists(), "Parent directories must exist after the call");
    }

    @Test
    void parentDirectoryCannotBeCreated_mkdirsFails(@TempDir Path tempDir) throws IOException {
        // create a base directory and make it read‑only so that mkdirs() fails
        File readOnlyBase = new File(tempDir.toFile(), "readonlyBase");
        assertTrue(readOnlyBase.mkdirs(), "Setup: create base directory");
        // make the directory non‑writable for the current user
        assertTrue(readOnlyBase.setWritable(false, false), "Setup: remove write permission from base directory");
        File file = new File(readOnlyBase, "cannotCreate/sub/file.txt");
        cleanupList.add(file);
        // "cannotCreate/sub"
        cleanupList.add(file.getParentFile());
        // On many platforms mkdirs() will return false because the parent is not writable
        boolean result = FileUtil.createMissingParentDirectories(file);
        assertFalse(result, "When parent.mkdirs() fails and the directory does not exist, the method must return false");
        // restore write permission so that @TempDir can clean up the directory
        readOnlyBase.setWritable(true, false);
    }

    @Test
    void parentPathExistsAsRegularFile(@TempDir Path tempDir) throws IOException {
        // create a regular file that will be used as a "parent"
        File fileAsParent = new File(tempDir.toFile(), "fileAsParent");
        assertTrue(fileAsParent.createNewFile(), "Setup: create regular file to act as parent");
        // parent is a regular file
        File child = new File(fileAsParent, "file.txt");
        cleanupList.add(child);
        cleanupList.add(fileAsParent);
        // According to the implementation, only exists() is checked, not isDirectory()
        assertTrue(FileUtil.createMissingParentDirectories(child), "Method should return true even if the parent is a regular file");
    }

    @Test
    void nullFileArgument() {
        assertThrows(NullPointerException.class, () -> FileUtil.createMissingParentDirectories(null), "Passing null should result in a NullPointerException");
    }

    @Test
    void rootPathFile_parentIsNull() {
        // On Unix this is "/", on Windows "C:\\"
        File root = new File(File.separator);
        assertTrue(FileUtil.createMissingParentDirectories(root), "Root path has no parent and should be treated as a no‑op returning true");
    }

    @Test
    void parentDirectoryExistsButIsNotWritable(@TempDir Path tempDir) {
        // create a parent directory and make it read‑only
        File readonlyParent = new File(tempDir.toFile(), "readonlyParent");
        assertTrue(readonlyParent.mkdirs(), "Setup: create parent directory");
        assertTrue(readonlyParent.setWritable(false, false), "Setup: make parent directory read‑only");
        File file = new File(readonlyParent, "sub/file.txt");
        cleanupList.add(file);
        cleanupList.add(file.getParentFile());
        // mkdirs() will return false because the parent is not writable,
        // but parent.exists() is true, so the method must return true.
        assertTrue(FileUtil.createMissingParentDirectories(file), "Method should return true when parent exists even if it is not writable");
        // restore write permission for clean‑up
        readonlyParent.setWritable(true, false);
    }

    @Test
    void fileArgumentIsExistingDirectory(@TempDir Path tempDir) {
        // create an existing directory hierarchy
        File existingDir = new File(tempDir.toFile(), "existingDir");
        assertTrue(existingDir.mkdirs(), "Setup: create existing directory");
        File subDir = new File(existingDir, "subDir");
        // subDir does not exist yet – we will pass it as the file argument
        cleanupList.add(subDir);
        cleanupList.add(existingDir);
        // The method should simply call mkdirs() on the parent (which exists) and return true
        assertTrue(FileUtil.createMissingParentDirectories(subDir), "When the supplied File points to a directory whose parent exists, method should return true");
    }

    @Test
    void fileArgumentIsDirectoryWithMissingParent(@TempDir Path tempDir) {
        // target directory does not exist, its parent also does not exist
        File targetDir = new File(tempDir.toFile(), "newParentDir/subDir");
        cleanupList.add(targetDir);
        cleanupList.add(targetDir.getParentFile());
        assertFalse(targetDir.getParentFile().exists(), "Pre‑condition: parent of the target directory must not exist");
        assertTrue(FileUtil.createMissingParentDirectories(targetDir), "Method should create missing parent directories and return true");
        assertTrue(targetDir.getParentFile().exists(), "Parent directory must exist after the call");
    }

    @Test
    void securityExceptionWhenGettingParent() {
        File secureFile = new SecureFile("/restricted/file.txt");
        assertThrows(SecurityException.class, () -> FileUtil.createMissingParentDirectories(secureFile), "A SecurityException thrown by getParentFile() must propagate");
    }
}