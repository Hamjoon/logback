package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileToBufferUtilTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory for all test files
        tempDir = File.createTempFile("FileToBufferUtilTest", "");
        if (!tempDir.delete()) {
            throw new IOException("Could not delete temp file: " + tempDir);
        }
        if (!tempDir.mkdir()) {
            throw new IOException("Could not create temp directory: " + tempDir);
        }
    }

    @After
    public void tearDown() {
        // Recursively delete temporary directory and its contents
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

    /**
     * Helper that writes the given lines into a plain text file.
     */
    private File writePlainFile(String fileName, String... lines) throws IOException {
        File file = new File(tempDir, fileName);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return file;
    }

    /**
     * Helper that writes the given lines into a GZIP compressed file.
     */
    private File writeGzipFile(String fileName, String... lines) throws IOException {
        File file = new File(tempDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(file);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(gzos))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return file;
    }

    /**
     * Helper that writes the given lines into a ZIP file containing a single entry.
     */
    private File writeZipFile(String fileName, String entryName, String... lines) throws IOException {
        File zipFile = new File(tempDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(zos));
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
            bw.flush(); // make sure everything is written before closing entry
            zos.closeEntry();
        }
        return zipFile;
    }

    @Test
    public void testRegularReadIntoList() throws IOException {
        String[] lines = {"first line", "second line", "third line"};
        File plainFile = writePlainFile("regular.txt", lines);

        List<String> result = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(plainFile, result);

        assertThat(result, hasSize(lines.length));
        assertThat(result, contains(lines));
    }

    @Test
    public void testReadInputStream() throws IOException {
        String content = "alpha\nbeta\ngamma\n";
        InputStream is = new ByteArrayInputStream(content.getBytes("UTF-8"));
        List<String> result = new ArrayList<>();

        FileToBufferUtil.readInputStream(is, result);

        assertThat(result, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void testGzFileReadIntoList() throws IOException {
        String[] lines = {"gz line 1", "gz line 2"};
        File gzFile = writeGzipFile("sample.gz", lines);

        List<String> result = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gzFile, result);

        assertThat(result, contains(lines));
    }

    @Test
    public void testZipFileReadIntoList_SingleEntry() throws IOException {
        String[] lines = {"zip line A", "zip line B"};
        File zipFile = writeZipFile("sample.zip", "inner.txt", lines);

        List<String> result = new ArrayList<>();
        // The public API dispatches based on file suffix, so we use readIntoList
        FileToBufferUtil.readIntoList(zipFile, result);

        assertThat(result, contains(lines));
    }

    @Test
    public void testReadIntoList_DispatchesCorrectly() throws IOException {
        String[] plainLines = {"plain 1", "plain 2"};
        String[] gzLines = {"gz 1", "gz 2"};
        String[] zipLines = {"zip 1", "zip 2"};

        File plainFile = writePlainFile("plain.txt", plainLines);
        File gzFile = writeGzipFile("plain.gz", gzLines);
        File zipFile = writeZipFile("plain.zip", "entry.txt", zipLines);

        List<String> plainResult = new ArrayList<>();
        List<String> gzResult = new ArrayList<>();
        List<String> zipResult = new ArrayList<>();

        FileToBufferUtil.readIntoList(plainFile, plainResult);
        FileToBufferUtil.readIntoList(gzFile, gzResult);
        FileToBufferUtil.readIntoList(zipFile, zipResult);

        assertThat("plain file read", plainResult, contains(plainLines));
        assertThat("gz file read", gzResult, contains(gzLines));
        assertThat("zip file read", zipResult, contains(zipLines));
    }

    @Test
    public void testZipFileReadIntoList_IgnoresAdditionalEntries() throws IOException {
        // Create a zip with two entries; the implementation only reads the first one.
        File zipFile = new File(tempDir, "multiEntry.zip");
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // First entry
            ZipEntry entry1 = new ZipEntry("first.txt");
            zos.putNextEntry(entry1);
            zos.write("only first\n".getBytes("UTF-8"));
            zos.closeEntry();

            // Second entry
            ZipEntry entry2 = new ZipEntry("second.txt");
            zos.putNextEntry(entry2);
            zos.write("should be ignored\n".getBytes("UTF-8"));
            zos.closeEntry();
        }

        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipFile, result);

        // Expect only the line from the first entry
        assertThat(result, contains("only first"));
    }

    @Test
    public void testReadIntoList_EmptyFile() throws IOException {
        File emptyFile = writePlainFile("empty.txt"); // no lines
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(emptyFile, result);
        assertTrue("Result list should be empty for an empty file", result.isEmpty());
    }

    @Test(expected = IOException.class)
    public void testReadIntoList_NonExistingFileThrows() throws IOException {
        File nonExisting = new File(tempDir, "doesNotExist.txt");
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(nonExisting, result);
    }
}
