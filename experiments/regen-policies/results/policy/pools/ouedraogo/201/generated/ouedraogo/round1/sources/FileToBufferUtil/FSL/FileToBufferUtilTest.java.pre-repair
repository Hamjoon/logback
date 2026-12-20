package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.*;
import java.util.*;
import java.util.zip.*;

import static org.junit.Assert.*;

public class FileToBufferUtilTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory for all test files
        tempDir = new File(System.getProperty("java.io.tmpdir"), "FileToBufferUtilTest-" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdir());
    }

    @After
    public void tearDown() {
        // Recursively delete the temporary directory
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
     * Helper to write lines to a regular file (no compression).
     */
    private File writeLinesToFile(String fileName, List<String> lines) throws IOException {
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
     * Helper to create a .gz file containing the given lines.
     */
    private File writeLinesToGzFile(String fileName, List<String> lines) throws IOException {
        File gzFile = new File(tempDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(gzFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(gzos))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return gzFile;
    }

    /**
     * Helper to create a .zip file with the supplied map of entry name -> lines.
     */
    private File writeEntriesToZipFile(String fileName, Map<String, List<String>> entries) throws IOException {
        File zipFile = new File(tempDir, fileName);
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            for (Map.Entry<String, List<String>> e : entries.entrySet()) {
                ZipEntry zipEntry = new ZipEntry(e.getKey());
                zos.putNextEntry(zipEntry);
                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(zos));
                for (String line : e.getValue()) {
                    bw.write(line);
                    bw.newLine();
                }
                bw.flush(); // ensure data is written before closing entry
                zos.closeEntry();
            }
        }
        return zipFile;
    }

    @Test
    public void testRegularReadIntoList_readsAllLines() throws IOException {
        List<String> expected = Arrays.asList("first line", "second line", "third line");
        File file = writeLinesToFile("regular.txt", expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(file, actual);

        assertEquals("All lines should be read from a regular file", expected, actual);
    }

    @Test
    public void testReadIntoList_delegatesToRegularRead() throws IOException {
        List<String> expected = Arrays.asList("alpha", "beta");
        File file = writeLinesToFile("plain.dat", expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(file, actual);

        assertEquals("readIntoList should delegate to regularReadIntoList for non‑compressed files",
                expected, actual);
    }

    @Test
    public void testGzFileReadIntoList_readsAllLines() throws IOException {
        List<String> expected = Arrays.asList("gz line 1", "gz line 2");
        File gzFile = writeLinesToGzFile("sample.gz", expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gzFile, actual);

        assertEquals("All lines should be read from a .gz file", expected, actual);
    }

    @Test
    public void testReadIntoList_delegatesToGzRead() throws IOException {
        List<String> expected = Collections.singletonList("only line");
        File gzFile = writeLinesToGzFile("only.gz", expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(gzFile, actual);

        assertEquals("readIntoList should delegate to gzFileReadIntoList for .gz files",
                expected, actual);
    }

    @Test
    public void testZipFileReadIntoList_readsFirstEntryOnly() throws IOException {
        // Prepare two entries; only the first should be read
        Map<String, List<String>> entries = new LinkedHashMap<>();
        entries.put("first.txt", Arrays.asList("first entry line 1", "first entry line 2"));
        entries.put("second.txt", Arrays.asList("second entry line 1", "second entry line 2"));
        File zipFile = writeEntriesToZipFile("multi.zip", entries);

        List<String> actual = new ArrayList<>();
        // Directly invoke the private method via reflection to focus on zip handling
        try {
            java.lang.reflect.Method m = FileToBufferUtil.class.getDeclaredMethod("zipFileReadIntoList", File.class, List.class);
            m.setAccessible(true);
            m.invoke(null, zipFile, actual);
        } catch (Exception e) {
            fail("Reflection call to zipFileReadIntoList failed: " + e);
        }

        List<String> expected = entries.get("first.txt");
        assertEquals("Only the first zip entry should be read", expected, actual);
    }

    @Test
    public void testReadIntoList_delegatesToZipRead() throws IOException {
        Map<String, List<String>> entries = new LinkedHashMap<>();
        entries.put("only.txt", Arrays.asList("zip line A", "zip line B"));
        File zipFile = writeEntriesToZipFile("single.zip", entries);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipFile, actual);

        assertEquals("readIntoList should delegate to zipFileReadIntoList for .zip files",
                entries.get("only.txt"), actual);
    }

    @Test
    public void testReadInputStream_readsAllLinesFromStream() throws IOException {
        String content = "line1\nline2\nline3";
        InputStream is = new ByteArrayInputStream(content.getBytes("UTF-8"));
        List<String> actual = new ArrayList<>();

        FileToBufferUtil.readInputStream(is, actual);

        List<String> expected = Arrays.asList("line1", "line2", "line3");
        assertEquals("readInputStream must read every line from the supplied InputStream",
                expected, actual);
    }

    @Test
    public void testEmptyFilesYieldEmptyList() throws IOException {
        // Empty regular file
        File emptyRegular = writeLinesToFile("empty.txt", Collections.emptyList());
        List<String> regularResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(emptyRegular, regularResult);
        assertTrue("Empty regular file should produce an empty list", regularResult.isEmpty());

        // Empty gzip file
        File emptyGz = writeLinesToGzFile("empty.gz", Collections.emptyList());
        List<String> gzResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(emptyGz, gzResult);
        assertTrue("Empty .gz file should produce an empty list", gzResult.isEmpty());

        // Empty zip entry (single entry, no content)
        Map<String, List<String>> zipEntries = new LinkedHashMap<>();
        zipEntries.put("emptyEntry.txt", Collections.emptyList());
        File emptyZip = writeEntriesToZipFile("empty.zip", zipEntries);
        List<String> zipResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(emptyZip, zipResult);
        assertTrue("Empty zip entry should produce an empty list", zipResult.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoList_nullFileThrowsException() throws IOException {
        // The implementation does not guard against null, so a NPE is expected
        FileToBufferUtil.readIntoList(null, new ArrayList<>());
    }

    @Test
    public void testReadIntoList_nullListThrowsException() throws IOException {
        File file = writeLinesToFile("dummy.txt", Arrays.asList("x"));
        try {
            FileToBufferUtil.readIntoList(file, null);
            fail("Expected NullPointerException when passing null list");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
