/*
 * Comprehensive JUnit 4 test suite for {@link ch.qos.logback.core.testUtil.FileToBufferUtil}.
 *
 * The tests cover:
 *   • regular text files
 *   • gzip compressed files
 *   • zip archives (single entry)
 *   • direct InputStream handling via {@code readInputStream}
 *   • the public {@code readIntoList} dispatcher logic
 *
 * All temporary files are created in the default temporary‑directory and deleted after each test.
 */
package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.After;
import org.junit.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.*;

import static org.junit.Assert.*;

public class FileToBufferUtilTest {

    // Keep a reference to every temporary file we create so we can clean them up.
    private final List<File> tempFiles = new ArrayList<>();

    /** Helper that creates a temporary file, writes the supplied lines (with platform line separator) and returns the file. */
    private File createTempTextFile(String prefix, String... lines) throws IOException {
        File tmp = File.createTempFile(prefix, ".txt");
        tempFiles.add(tmp);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(w)) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return tmp;
    }

    /** Helper that creates a gzip file containing the supplied lines. */
    private File createTempGzipFile(String prefix, String... lines) throws IOException {
        File tmp = File.createTempFile(prefix, ".gz");
        tempFiles.add(tmp);
        try (FileOutputStream fos = new FileOutputStream(tmp);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gzos, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw)) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return tmp;
    }

    /** Helper that creates a zip file with a *single* entry named {@code entryName}. */
    private File createTempZipFile(String prefix, String entryName, String... lines) throws IOException {
        File tmp = File.createTempFile(prefix, ".zip");
        tempFiles.add(tmp);
        try (FileOutputStream fos = new FileOutputStream(tmp);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            for (String line : lines) {
                zos.write(line.getBytes(StandardCharsets.UTF_8));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        return tmp;
    }

    /** Clean up all temporary files created during the test run. */
    @After
    public void tearDown() {
        for (File f : tempFiles) {
            if (f != null && f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
        tempFiles.clear();
    }

    /** Verify that {@code readInputStream} correctly reads all lines from a plain InputStream. */
    @Test
    public void testReadInputStream() throws IOException {
        String[] data = {"alpha", "beta", "gamma"};
        ByteArrayInputStream bais = new ByteArrayInputStream(
                String.join(System.lineSeparator(), data).getBytes(StandardCharsets.UTF_8));

        List<String> result = new ArrayList<>();
        FileToBufferUtil.readInputStream(bais, result);

        assertEquals("Number of lines read", data.length, result.size());
        for (int i = 0; i < data.length; i++) {
            assertEquals(data[i], result.get(i));
        }
    }

    /** Regular (uncompressed) file reading via {@code regularReadIntoList}. */
    @Test
    public void testRegularReadIntoList() throws IOException {
        String[] lines = {"line1", "line2", "line3"};
        File txtFile = createTempTextFile("regular", lines);

        List<String> result = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(txtFile, result);

        assertEquals("All lines should be read", lines.length, result.size());
        for (int i = 0; i < lines.length; i++) {
            assertEquals(lines[i], result.get(i));
        }
    }

    /** GZIP compressed file reading via {@code gzFileReadIntoList}. */
    @Test
    public void testGzFileReadIntoList() throws IOException {
        String[] lines = {"gz1", "gz2", "gz3"};
        File gzFile = createTempGzipFile("gzip", lines);

        List<String> result = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gzFile, result);

        assertEquals("All gz lines should be read", lines.length, result.size());
        for (int i = 0; i < lines.length; i++) {
            assertEquals(lines[i], result.get(i));
        }
    }

    /** ZIP archive reading via the private {@code zipFileReadIntoList} (indirectly exercised through {@code readIntoList}). */
    @Test
    public void testZipFileReadIntoList() throws IOException {
        String entryName = "myEntry.txt";
        String[] lines = {"zipA", "zipB", "zipC"};
        File zipFile = createTempZipFile("zip", entryName, lines);

        List<String> result = new ArrayList<>();
        // Use the public dispatcher – it will forward to the private method.
        FileToBufferUtil.readIntoList(zipFile, result);

        assertEquals("All zip lines should be read", lines.length, result.size());
        for (int i = 0; i < lines.length; i++) {
            assertEquals(lines[i], result.get(i));
        }
    }

    /** The dispatcher {@code readIntoList} selects the correct implementation based on file extension. */
    @Test
    public void testReadIntoListDispatcher() throws IOException {
        String[] txtLines = {"t1", "t2"};
        String[] gzLines = {"g1", "g2"};
        String[] zipLines = {"z1", "z2"};

        File txt = createTempTextFile("dispatchTxt", txtLines);
        File gz = createTempGzipFile("dispatchGz", gzLines);
        File zip = createTempZipFile("dispatchZip", "entry.txt", zipLines);

        // 1. Regular file
        List<String> txtResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(txt, txtResult);
        assertEquals(txtLines.length, txtResult.size());
        assertArrayEquals(txtLines, txtResult.toArray());

        // 2. GZIP file
        List<String> gzResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(gz, gzResult);
        assertEquals(gzLines.length, gzResult.size());
        assertArrayEquals(gzLines, gzResult.toArray());

        // 3. ZIP file
        List<String> zipResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(zip, zipResult);
        assertEquals(zipLines.length, zipResult.size());
        assertArrayEquals(zipLines, zipResult.toArray());
    }

    /** Ensure that reading an empty regular file yields an empty list (no exceptions). */
    @Test
    public void testEmptyRegularFile() throws IOException {
        File empty = createTempTextFile("empty", new String[0]);

        List<String> result = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(empty, result);

        assertTrue("Result list should be empty for an empty file", result.isEmpty());
    }

    /** Ensure that reading an empty gzip file yields an empty list. */
    @Test
    public void testEmptyGzipFile() throws IOException {
        File emptyGz = createTempGzipFile("emptyGz"); // no lines

        List<String> result = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(emptyGz, result);

        assertTrue("Result list should be empty for an empty gzip file", result.isEmpty());
    }

    /** Ensure that reading an empty zip file (with a single empty entry) yields an empty list. */
    @Test
    public void testEmptyZipFile() throws IOException {
        // Create a zip with one entry that contains no data.
        File zip = File.createTempFile("emptyZip", ".zip");
        tempFiles.add(zip);
        try (FileOutputStream fos = new FileOutputStream(zip);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {
            ZipEntry entry = new ZipEntry("empty.txt");
            zos.putNextEntry(entry);
            // No data written.
            zos.closeEntry();
        }

        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zip, result);

        assertTrue("Result list should be empty for an empty zip entry", result.isEmpty());
    }
}
