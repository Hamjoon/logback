package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;

public class FileUtilTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    /* --------------------------------------------------------------------- */
    /*  Helper class – a very small ClassLoader that returns a URL for a     */
    /*  single, pre‑chosen file.                                            */
    /* --------------------------------------------------------------------- */
    private static class SingleFileClassLoader extends ClassLoader {
        private final File file;
        private final String resourceName;

        SingleFileClassLoader(File file, String resourceName) {
            this.file = file;
            this.resourceName = resourceName;
        }

        @Override
        public URL getResource(String name) {
            if (resourceName.equals(name)) {
                try {
                    return file.toURI().toURL();
                } catch (MalformedURLException e) {
                    return null;
                }
            }
            return super.getResource(name);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  fileToURL                                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFileToURL_ValidFile() throws IOException {
        File temp = tmp.newFile("fileToURL.txt");
        // Write something – not required but ensures the file really exists
        try (Writer w = new FileWriter(temp)) {
            w.write("hello");
        }

        URL url = FileUtil.fileToURL(temp);
        assertNotNull("URL should not be null", url);
        assertEquals("URL should point to the same file", temp.getAbsolutePath(), new File(url.getPath()).getAbsolutePath());
    }

    /* --------------------------------------------------------------------- */
    /*  createMissingParentDirectories                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateMissingParentDirectories_NoParent() {
        // A file name without any path separator has no parent
        File file = new File("orphan.txt");
        boolean result = FileUtil.createMissingParentDirectories(file);
        assertTrue("Method should return true when no parent is defined", result);
    }

    @Test
    public void testCreateMissingParentDirectories_CreatesParents() throws IOException {
        File base = tmp.newFolder("baseDir");
        File nested = new File(base, "a/b/c/d.txt"); // a/b/c directories do not exist yet

        // Ensure the directories are really missing
        assertFalse("Parent directories should not exist before call", nested.getParentFile().exists());

        boolean result = FileUtil.createMissingParentDirectories(nested);
        assertTrue("Method should report success when directories are created", result);
        assertTrue("Parent directories must exist after call", nested.getParentFile().exists());
        // Also verify that the method returns true when called again (idempotent)
        assertTrue("Calling again must still return true", FileUtil.createMissingParentDirectories(nested));
    }

    /* --------------------------------------------------------------------- */
    /*  resourceAsString                                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testResourceAsString_Found() throws IOException {
        // Create a temporary file that will act as a “resource”
        File resourceFile = tmp.newFile("myResource.txt");
        String content = "The quick brown fox jumps over the lazy dog.";
        try (Writer w = new FileWriter(resourceFile)) {
            w.write(content);
        }

        // Custom class loader that knows about this file
        ClassLoader cl = new SingleFileClassLoader(resourceFile, "myResource.txt");

        // FileUtil needs a Context – we pass null (the implementation tolerates it for the exercised code path)
        FileUtil fu = new FileUtil(null);
        String result = fu.resourceAsString(cl, "myResource.txt");
        assertNotNull("Result must not be null when resource exists", result);
        assertEquals("Content read from resource must match original", content, result);
    }

    @Test
    public void testResourceAsString_NotFound() {
        // Use the system class loader – it will not find the bogus name
        ClassLoader cl = ClassLoader.getSystemClassLoader();
        FileUtil fu = new FileUtil(null);
        String result = fu.resourceAsString(cl, "does.not.exist.resource");
        assertNull("Result must be null when resource cannot be located", result);
    }

    /* --------------------------------------------------------------------- */
    /*  copy                                                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCopy_Successful() throws Exception {
        // Source file with known content
        File src = tmp.newFile("source.txt");
        String payload = "Payload for copy test.";
        try (Writer w = new FileWriter(src)) {
            w.write(payload);
        }

        // Destination file (does not exist yet)
        File dest = new File(tmp.getRoot(), "dest.txt");

        FileUtil fu = new FileUtil(null);
        fu.copy(src.getAbsolutePath(), dest.getAbsolutePath());

        // Verify content
        assertTrue("Destination file must exist after copy", dest.exists());
        String copiedContent;
        try (Reader r = new FileReader(dest)) {
            char[] buf = new char[1024];
            int len = r.read(buf);
            copiedContent = new String(buf, 0, len);
        }
        assertEquals("Copied content must be identical to source", payload, copiedContent);
    }

    @Test(expected = RolloverFailure.class)
    public void testCopy_SourceDoesNotExist_ShouldThrowRolloverFailure() throws Exception {
        // Non‑existent source
        File src = new File(tmp.getRoot(), "nonexistent.txt");
        // Destination (any writable location)
        File dest = tmp.newFile("dest.txt");

        FileUtil fu = new FileUtil(null);
        fu.copy(src.getAbsolutePath(), dest.getAbsolutePath());
    }

    @Test
    public void testCopy_ErrorMessageContainsPaths() {
        File src = new File(tmp.getRoot(), "missing.txt");
        File dest = new File(tmp.getRoot(), "dest.txt");

        FileUtil fu = new FileUtil(null);
        try {
            fu.copy(src.getAbsolutePath(), dest.getAbsolutePath());
            fail("Expected RolloverFailure to be thrown");
        } catch (RolloverFailure e) {
            String msg = e.getMessage();
            assertNotNull("Exception message must not be null", msg);
            assertTrue("Message must contain source path", msg.contains(src.getAbsolutePath()));
            assertTrue("Message must contain destination path", msg.contains(dest.getAbsolutePath()));
        }
    }
}
