package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.Assert.*;

public class FileUtilTest {

    // -------------------------------------------------------------------------
    // fileToURL
    // -------------------------------------------------------------------------
    @Test
    public void fileToURL_convertsFileToCorrectURL() throws Exception {
        // create a temporary file
        Path tempFile = Files.createTempFile("fileutil-test", ".txt");
        File file = tempFile.toFile();

        URL url = FileUtil.fileToURL(file);

        assertNotNull(url);
        assertEquals("file", url.getProtocol());
        // URL may contain encoded characters, compare the decoded path
        assertEquals(file.getAbsolutePath(), new File(url.toURI()).getAbsolutePath());

        // clean up
        Files.deleteIfExists(tempFile);
    }

    // -------------------------------------------------------------------------
    // createMissingParentDirectories
    // -------------------------------------------------------------------------
    @Test
    public void createMissingParentDirectories_noParent_returnsTrue() {
        // a file name without any path component has no parent
        File file = new File("orphan.txt");
        boolean result = FileUtil.createMissingParentDirectories(file);
        assertTrue(result);
    }

    @Test
    public void createMissingParentDirectories_parentAlreadyExists_returnsTrue() throws IOException {
        Path parentDir = Files.createTempDirectory("parentExists");
        File file = new File(parentDir.toFile(), "child.txt");

        // parent already exists
        boolean result = FileUtil.createMissingParentDirectories(file);
        assertTrue(result);
        assertTrue(parentDir.toFile().exists());

        // clean up
        Files.deleteIfExists(file.toPath());
        Files.deleteIfExists(parentDir);
    }

    @Test
    public void createMissingParentDirectories_missingParent_isCreated() throws IOException {
        Path tempDir = Files.createTempDirectory("missingParentRoot");
        File deepFile = new File(tempDir.toFile(),
                "a/b/c/d/e/f/g.txt"); // many non‑existent levels

        // ensure the deepest parent does not exist
        File deepestParent = deepFile.getParentFile();
        assertFalse(deepestParent.exists());

        boolean result = FileUtil.createMissingParentDirectories(deepFile);
        assertTrue(result);
        assertTrue(deepestParent.exists());

        // clean up
        deleteRecursively(tempDir.toFile());
    }

    // -------------------------------------------------------------------------
    // resourceAsString
    // -------------------------------------------------------------------------
    @Test
    public void resourceAsString_existingResource_returnsContent() throws Exception {
        // create a temporary file that will act as the "resource"
        Path tempFile = Files.createTempFile("resource", ".txt");
        String expected = "Hello World!\nSecond line.";
        Files.write(tempFile, expected.getBytes("UTF-8"));

        // custom ClassLoader that returns the URL of the temporary file
        ClassLoader cl = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                if ("myResource".equals(name)) {
                    try {
                        return tempFile.toUri().toURL();
                    } catch (Exception e) {
                        return null;
                    }
                }
                return null;
            }
        };

        FileUtil fu = new FileUtil(null);
        String actual = fu.resourceAsString(cl, "myResource");

        assertEquals(expected, actual);

        // clean up
        Files.deleteIfExists(tempFile);
    }

    @Test
    public void resourceAsString_missingResource_returnsNull() {
        ClassLoader cl = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                return null; // always missing
            }
        };
        FileUtil fu = new FileUtil(null);
        String actual = fu.resourceAsString(cl, "doesNotExist");
        assertNull(actual);
    }

    // -------------------------------------------------------------------------
    // copy
    // -------------------------------------------------------------------------
    @Test
    public void copy_successfulCopiesFileContent() throws Exception {
        // source file with known content
        Path srcPath = Files.createTempFile("src", ".txt");
        byte[] data = "Copy this content".getBytes("UTF-8");
        Files.write(srcPath, data);

        // destination file (does not exist yet)
        Path destPath = Files.createTempFile("dest", ".txt");
        Files.deleteIfExists(destPath); // ensure it will be created by copy

        FileUtil fu = new FileUtil(null);
        fu.copy(srcPath.toString(), destPath.toString());

        // verify content equality
        byte[] copied = Files.readAllBytes(destPath);
        assertArrayEquals(data, copied);

        // clean up
        Files.deleteIfExists(srcPath);
        Files.deleteIfExists(destPath);
    }

    @Test(expected = RolloverFailure.class)
    public void copy_sourceDoesNotExist_throwsRolloverFailure() throws Exception {
        // source does not exist
        Path srcPath = new File("nonexistent-file-" + System.nanoTime()).toPath();
        Path destPath = Files.createTempFile("dest", ".txt");
        Files.deleteIfExists(destPath); // we want copy to attempt creation

        FileUtil fu = new FileUtil(null);
        try {
            fu.copy(srcPath.toString(), destPath.toString());
        } finally {
            // clean up any file that might have been created before the exception
            Files.deleteIfExists(destPath);
        }
    }

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------
    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }
}
