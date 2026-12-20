package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class FileUtilTest {

    /**
     * JUnit rule that creates a fresh temporary folder for every test method.
     */
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Helper method to create a {@link FileUtil} instance without a real {@link Context}.
     * The class under test never dereferences the context for the behaviours we verify,
     * so passing {@code null} is safe.
     */
    private FileUtil newFileUtil() {
        return new FileUtil(null);
    }

    // -------------------------------------------------------------------------
    // Tests for static method fileToURL(File)
    // -------------------------------------------------------------------------

    @Test
    public void fileToURL_convertsFileToUrl() throws Exception {
        File tempFile = temporaryFolder.newFile("sample.txt");
        URL url = FileUtil.fileToURL(tempFile);
        assertNotNull("URL must not be null", url);
        assertTrue("URL must point to a file", url.getProtocol().equals("file"));
        assertEquals("URL path must match file absolute path",
                tempFile.getAbsolutePath(), new File(url.toURI()).getAbsolutePath());
    }

    // -------------------------------------------------------------------------
    // Tests for static method createMissingParentDirectories(File)
    // -------------------------------------------------------------------------

    @Test
    public void createMissingParentDirectories_noParent_returnsTrue() {
        // A file created without any parent component (relative to the working dir)
        File file = new File("orphan.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file));
        // No side‑effects: the method must not create any directories.
        assertFalse(new File("orphan.txt").getParentFile() != null && new File("orphan.txt").getParentFile().exists());
    }

    @Test
    public void createMissingParentDirectories_missingParents_areCreated() throws IOException {
        File parent = temporaryFolder.newFolder("level1", "level2");
        // Delete the deepest folder to simulate missing parents
        File deep = new File(parent, "deep");
        assertTrue(deep.mkdirs());
        File fileInsideDeep = new File(deep, "file.txt");

        // Remove the whole hierarchy
        deleteRecursively(parent);
        assertFalse(parent.exists());

        // Method under test should recreate the whole hierarchy
        boolean result = FileUtil.createMissingParentDirectories(fileInsideDeep);
        assertTrue("Method should return true when it manages to create the hierarchy", result);
        assertTrue("Parent directory must now exist", parent.getParentFile().exists());
        assertTrue("All missing directories must have been created", deep.getParentFile().exists());
    }

    @Test
    public void createMissingParentDirectories_parentAlreadyExists_returnsTrue() throws IOException {
        File existingParent = temporaryFolder.newFolder("alreadyThere");
        File file = new File(existingParent, "child.txt");
        assertTrue(existingParent.exists());
        boolean result = FileUtil.createMissingParentDirectories(file);
        assertTrue("Should return true when parent already exists", result);
    }

    // -------------------------------------------------------------------------
    // Tests for resourceAsString(ClassLoader,String)
    // -------------------------------------------------------------------------

    @Test
    public void resourceAsString_existingResource_returnsContent() throws Exception {
        // Create a temporary directory that will act as a class‑path entry
        File classPathRoot = temporaryFolder.newFolder("classpathRoot");
        String resourceName = "testResource.txt";
        String expectedContent = "Hello, Logback!\nSecond line.";

        // Write the resource file
        File resourceFile = new File(classPathRoot, resourceName);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(resourceFile), StandardCharsets.UTF_8)) {
            w.write(expectedContent);
        }

        // Build a ClassLoader that loads from the temporary directory
        URL[] urls = new URL[]{classPathRoot.toURI().toURL()};
        try (URLClassLoader urlClassLoader = new URLClassLoader(urls, null)) {
            FileUtil util = newFileUtil();
            String actual = util.resourceAsString(urlClassLoader, resourceName);
            assertNotNull("Returned string must not be null for existing resource", actual);
            assertEquals("Content read from resource must match what was written", expectedContent, actual);
        }
    }

    @Test
    public void resourceAsString_missingResource_returnsNull() throws Exception {
        // Empty temporary class‑path
        File emptyRoot = temporaryFolder.newFolder("emptyRoot");
        URL[] urls = new URL[]{emptyRoot.toURI().toURL()};
        try (URLClassLoader urlClassLoader = new URLClassLoader(urls, null)) {
            FileUtil util = newFileUtil();
            String result = util.resourceAsString(urlClassLoader, "nonexistent.txt");
            assertNull("When resource cannot be found the method must return null", result);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for copy(String,String)
    // -------------------------------------------------------------------------

    @Test
    public void copy_validSourceAndDestination_copiesContent() throws Exception {
        // Prepare source file with known bytes
        File src = temporaryFolder.newFile("src.bin");
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }

        // Destination file (does not exist yet)
        File dest = new File(temporaryFolder.getRoot(), "dest.bin");
        assertFalse(dest.exists());

        // Perform copy
        FileUtil util = newFileUtil();
        util.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // Verify destination exists and content matches source
        assertTrue("Destination file must exist after successful copy", dest.exists());
        byte[] copied = new byte[data.length];
        try (FileInputStream fis = new FileInputStream(dest)) {
            int read = fis.read(copied);
            assertEquals("Number of bytes read must equal original length", data.length, read);
        }
        assertArrayEquals("Copied bytes must be identical to source bytes", data, copied);
    }

    @Test(expected = RolloverFailure.class)
    public void copy_missingSource_throwsRolloverFailure() throws Exception {
        File src = new File(temporaryFolder.getRoot(), "doesNotExist.txt");
        File dest = temporaryFolder.newFile("dest.txt");
        FileUtil util = newFileUtil();
        util.copy(src.getAbsolutePath(), dest.getAbsolutePath());
    }

    @Test(expected = RolloverFailure.class)
    public void copy_destinationParentMissing_throwsRolloverFailure() throws Exception {
        // Source file exists
        File src = temporaryFolder.newFile("src.txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(src), StandardCharsets.UTF_8)) {
            w.write("content");
        }

        // Destination path includes a non‑existent directory
        File nonExistingDir = new File(temporaryFolder.getRoot(), "noSuchDir");
        File dest = new File(nonExistingDir, "dest.txt");

        FileUtil util = newFileUtil();
        util.copy(src.getAbsolutePath(), dest.getAbsolutePath());
    }

    // -------------------------------------------------------------------------
    // Utility methods used by the tests
    // -------------------------------------------------------------------------

    /**
     * Recursively deletes a file/directory tree.
     */
    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
