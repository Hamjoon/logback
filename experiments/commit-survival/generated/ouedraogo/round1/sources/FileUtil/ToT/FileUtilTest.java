package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class FileUtilTest {

    /** --------------------------------------------------------------------
     *  Helper class – a concrete subclass of {@link FileUtil} that captures
     *  error messages rather than delegating to a real {@link Context}.
     *  --------------------------------------------------------------------
     */
    private static class TestableFileUtil extends FileUtil {

        final List<String> errorMessages = new ArrayList<>();

        TestableFileUtil(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex.getClass().getSimpleName());
        }
    }

    /** --------------------------------------------------------------------
     *  Temporary files / directories used by the tests.
     *  --------------------------------------------------------------------
     */
    private File tempDir;
    private File srcFile;
    private File destFile;
    private FileUtil fileUtil;   // normal instance (no error‑capture needed)
    private TestableFileUtil testableFileUtil; // instance that records errors

    @Before
    public void setUp() throws IOException {
        // a clean temporary directory for everything
        tempDir = Files.createTempDirectory("fileutil-test-").toFile();
        tempDir.deleteOnExit();

        // source file for copy tests
        srcFile = File.createTempFile("src", ".txt", tempDir);
        srcFile.deleteOnExit();

        // destination file (does not exist yet)
        destFile = new File(tempDir, "dest.txt");
        destFile.deleteOnExit();

        // ordinary FileUtil – we can give it a null context because we never
        // invoke the logging methods in the happy‑path tests.
        fileUtil = new FileUtil(null);

        // TestableFileUtil – used for tests that need to inspect error handling.
        testableFileUtil = new TestableFileUtil(null);
    }

    @After
    public void tearDown() {
        // best‑effort cleanup – the OS will also delete the temp directory.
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

    /** --------------------------------------------------------------------
     *  fileToURL – happy path.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testFileToURL_success() {
        URL url = FileUtil.fileToURL(srcFile);
        assertNotNull(url);
        assertTrue(url.toString().endsWith(srcFile.getName()));
    }

    /** --------------------------------------------------------------------
     *  createMissingParentDirectories – no parent (relative name without '/')
     *  --------------------------------------------------------------------
     */
    @Test
    public void testCreateMissingParentDirectories_noParent() {
        File noParent = new File("orphan.txt"); // no directory component
        assertTrue(FileUtil.createMissingParentDirectories(noParent));
    }

    /** --------------------------------------------------------------------
     *  createMissingParentDirectories – parents do not exist and are created.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testCreateMissingParentDirectories_createsParents() throws IOException {
        File nested = new File(tempDir, "a/b/c/file.txt");
        // ensure the whole hierarchy is absent
        deleteRecursively(new File(tempDir, "a"));
        assertFalse(nested.getParentFile().exists());

        boolean result = FileUtil.createMissingParentDirectories(nested);
        assertTrue("Method should return true when directories are created", result);
        assertTrue("Parent directories must exist after the call", nested.getParentFile().exists());
    }

    /** --------------------------------------------------------------------
     *  createMissingParentDirectories – cannot create parent (a file blocks it).
     *  --------------------------------------------------------------------
     */
    @Test
    public void testCreateMissingParentDirectories_cannotCreateParents() throws IOException {
        // create a file that will block the creation of a directory with the same name
        File blockingFile = new File(tempDir, "block");
        assertTrue(blockingFile.createNewFile());
        blockingFile.deleteOnExit();

        File target = new File(blockingFile, "sub/file.txt"); // parent is a regular file
        boolean result = FileUtil.createMissingParentDirectories(target);
        assertFalse("Method should return false when parent cannot be created", result);
    }

    /** --------------------------------------------------------------------
     *  resourceAsString – successful read.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testResourceAsString_success() throws IOException {
        // create a temporary directory that will act as a class‑path root
        File resourcesRoot = new File(tempDir, "resources");
        assertTrue(resourcesRoot.mkdir());

        // write a resource file
        File resourceFile = new File(resourcesRoot, "test.txt");
        String content = "Hello, Logback!";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(resourceFile), "UTF-8")) {
            w.write(content);
        }

        // URLClassLoader that points to the resources root
        URLClassLoader loader = new URLClassLoader(new URL[]{resourcesRoot.toURI().toURL()});

        String result = testableFileUtil.resourceAsString(loader, "test.txt");
        assertEquals(content, result);
        assertTrue("No error should be logged for a successful load", testableFileUtil.errorMessages.isEmpty());
    }

    /** --------------------------------------------------------------------
     *  resourceAsString – resource not found.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testResourceAsString_notFound() {
        // an empty class‑loader (no resources)
        ClassLoader emptyLoader = new URLClassLoader(new URL[0]);

        String result = testableFileUtil.resourceAsString(emptyLoader, "nonexistent.txt");
        assertNull("Should return null when resource cannot be located", result);
        assertEquals(1, testableFileUtil.errorMessages.size());
        assertTrue(testableFileUtil.errorMessages.get(0).contains("Failed to find resource"));
    }

    /** --------------------------------------------------------------------
     *  copy – successful copy of a non‑empty file.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testCopy_success() throws Exception {
        // write known content to source file
        String data = "The quick brown fox jumps over the lazy dog.";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(srcFile), "UTF-8")) {
            w.write(data);
        }

        // perform the copy
        fileUtil.copy(srcFile.getAbsolutePath(), destFile.getAbsolutePath());

        // verify destination exists and content matches
        assertTrue(destFile.exists());
        String copied = new String(Files.readAllBytes(destFile.toPath()), "UTF-8");
        assertEquals(data, copied);
    }

    /** --------------------------------------------------------------------
     *  copy – source file does not exist → RolloverFailure.
     *  --------------------------------------------------------------------
     */
    @Test(expected = RolloverFailure.class)
    public void testCopy_sourceMissing_throwsRolloverFailure() throws Exception {
        File missing = new File(tempDir, "does-not-exist.txt");
        // ensure the file really does not exist
        assertFalse(missing.exists());

        fileUtil.copy(missing.getAbsolutePath(), destFile.getAbsolutePath());
    }

    /** --------------------------------------------------------------------
     *  copy – destination parent cannot be created (a file blocks the path).
     *  --------------------------------------------------------------------
     */
    @Test
    public void testCopy_destinationUnwritable_errorIsPropagated() throws Exception {
        // create a file that will block creation of the destination directory
        File blockingFile = new File(tempDir, "blocker");
        assertTrue(blockingFile.createNewFile());

        // destination path tries to use the blocking file as a directory
        File badDest = new File(blockingFile, "sub/target.txt");

        try {
            fileUtil.copy(srcFile.getAbsolutePath(), badDest.getAbsolutePath());
            fail("Expected RolloverFailure because the destination path cannot be created");
        } catch (RolloverFailure e) {
            // expected – also verify that the message contains both paths
            assertTrue(e.getMessage().contains(srcFile.getName()));
            assertTrue(e.getMessage().contains(badDest.getName()));
        }
    }
}
