package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileUtilTest {

    // JUnit rule to create and clean temporary files/folders
    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    /* -------------------------------------------------------------
     *  1. Constructor
     * ------------------------------------------------------------- */
    @Test
    public void testConstructorDoesNotThrow() {
        // Passing a null Context is allowed – the base class simply stores it.
        new FileUtil(null);
    }

    /* -------------------------------------------------------------
     *  2. fileToURL
     * ------------------------------------------------------------- */
    @Test
    public void testFileToURL() throws Exception {
        File tmp = tmpFolder.newFile("sample.txt");
        URL url = FileUtil.fileToURL(tmp);
        assertNotNull(url);
        assertEquals(tmp.getAbsoluteFile().toURI().toURL(), url);
    }

    @Test(expected = NullPointerException.class)
    public void testFileToURL_NullFile() {
        FileUtil.fileToURL(null);
    }

    /* -------------------------------------------------------------
     *  3. createMissingParentDirectories
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectoriesCreatesParents() throws Exception {
        File parent = new File(tmpFolder.getRoot(), "a/b/c");
        File child  = new File(parent, "file.txt");

        // parent does not exist yet
        assertFalse(parent.exists());

        boolean result = FileUtil.createMissingParentDirectories(child);
        assertTrue(result);
        assertTrue(parent.exists());
        assertTrue(parent.isDirectory());
    }

    @Test
    public void testCreateMissingParentDirectories_NoParent() {
        File f = new File("orphan.txt"); // no path component
        assertTrue(FileUtil.createMissingParentDirectories(f));
    }

    @Test
    public void testCreateMissingParentDirectories_ParentIsFile() throws Exception {
        // create a temporary file that will act as the “parent”
        File parentFile = tmpFolder.newFile("parentIsFile.tmp");
        File child = new File(parentFile, "child.txt");

        // because parentFile is a regular file, mkdirs() will fail
        boolean result = FileUtil.createMissingParentDirectories(child);
        assertFalse(result);
    }

    /* -------------------------------------------------------------
     *  4. resourceAsString
     * ------------------------------------------------------------- */
    @Test
    public void testResourceAsStringHappyPath() throws Exception {
        // create a temporary directory that will act as a class‑path location
        Path tempDir = Files.createTempDirectory("resDir");
        Path file = tempDir.resolve("hello.txt");
        Files.write(file, "Hello world".getBytes(StandardCharsets.UTF_8));

        URLClassLoader cl = new URLClassLoader(new URL[]{tempDir.toUri().toURL()});
        FileUtil fu = new FileUtil(null);

        String content = fu.resourceAsString(cl, "hello.txt");
        assertEquals("Hello world", content);

        cl.close();
        // clean up
        Files.deleteIfExists(file);
        Files.deleteIfExists(tempDir);
    }

    @Test
    public void testResourceAsString_NotFound() {
        FileUtil fu = new FileUtil(null);
        String result = fu.resourceAsString(Thread.currentThread().getContextClassLoader(),
                                            "non-existent-resource.txt");
        assertNull(result);
    }

    /* -------------------------------------------------------------
     *  5. copy
     * ------------------------------------------------------------- */
    @Test
    public void testCopyCopiesFileCorrectly() throws Exception {
        // source file
        File src = tmpFolder.newFile("src.txt");
        byte[] data = "copy‑test".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }

        // destination file (will be created by copy)
        File dst = tmpFolder.newFile("dst.txt");
        // delete it so that copy creates a fresh file
        assertTrue(dst.delete());

        FileUtil fu = new FileUtil(null);
        fu.copy(src.getAbsolutePath(), dst.getAbsolutePath());

        assertArrayEquals(data, Files.readAllBytes(dst.toPath()));
    }

    @Test
    public void testCopy_SourceDoesNotExist() throws Exception {
        FileUtil fu = new FileUtil(null);
        String missing = new File(tmpFolder.getRoot(), "doesNotExist.tmp").getAbsolutePath();
        String dest   = tmpFolder.newFile("dest.tmp").getAbsolutePath();

        try {
            fu.copy(missing, dest);
            fail("Expected RolloverFailure");
        } catch (RolloverFailure e) {
            assertThat(e.getMessage(), containsString("Failed to copy"));
        }
    }

    @Test
    public void testCopy_DestinationIsExistingDirectory() throws Exception {
        // create a valid source file
        File src = tmpFolder.newFile("src.txt");
        try (FileWriter w = new FileWriter(src)) {
            w.write("data");
        }

        // destination is an existing directory
        File destDir = tmpFolder.newFolder("destDir");

        FileUtil fu = new FileUtil(null);
        try {
            fu.copy(src.getAbsolutePath(), destDir.getAbsolutePath());
            fail("Expected RolloverFailure because destination is a directory");
        } catch (RolloverFailure e) {
            assertThat(e.getMessage(), containsString("Failed to copy"));
        }
    }
}
