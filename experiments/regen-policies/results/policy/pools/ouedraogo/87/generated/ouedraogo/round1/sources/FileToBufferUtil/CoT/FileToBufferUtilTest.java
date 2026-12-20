package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;

import static org.junit.Assert.*;

public class FileToBufferUtilTest {

    /*** -----------------------------------------------------------------
     *  List of public methods in FileToBufferUtil (as extracted from the source)
     *  -----------------------------------------------------------------
     *
     *  1. public static void readIntoList(File file, List<String> stringList) throws IOException
     *  2. public static void regularReadIntoList(File file, List<String> stringList) throws IOException
     *  3. public static void gzFileReadIntoList(File file, List<String> stringList) throws IOException
     *
     *  (readInputStream is package‑private and therefore not part of the public API,
     *   but it is exercised indirectly and also directly in a dedicated test.)
     *
     *********************************************************************/

    private List<File> tempFiles;

    @Before
    public void setUp() {
        tempFiles = new ArrayList<>();
    }

    @After
    public void tearDown() {
        for (File f : tempFiles) {
            if (f != null && f.exists()) {
                f.delete();
            }
        }
    }

    /** Helper to create a temporary file with given lines (UTF‑8). */
    private File createTempFile(String prefix, String suffix, List<String> lines) throws IOException {
        File f = Files.createTempFile(prefix, suffix).toFile();
        tempFiles.add(f);
        Files.write(f.toPath(), lines, StandardCharsets.UTF_8);
        return f;
    }

    /** Helper to create a gzip file containing the supplied lines. */
    private File createGzipFile(String prefix, List<String> lines) throws IOException {
        File f = Files.createTempFile(prefix, ".gz").toFile();
        tempFiles.add(f);
        try (FileOutputStream fos = new FileOutputStream(f);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gzos, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw)) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return f;
    }

    /** Helper to create a zip file with a single entry. */
    private File createZipFile(String prefix, String entryName, List<String> lines) throws IOException {
        File f = Files.createTempFile(prefix, ".zip").toFile();
        tempFiles.add(f);
        try (FileOutputStream fos = new FileOutputStream(f);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            for (String line : lines) {
                zos.write(line.getBytes(StandardCharsets.UTF_8));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        return f;
    }

    /** Helper to create a zip file with *multiple* entries. */
    private File createMultiEntryZipFile(String prefix, Map<String, List<String>> entries) throws IOException {
        File f = Files.createTempFile(prefix, ".zip").toFile();
        tempFiles.add(f);
        try (FileOutputStream fos = new FileOutputStream(f);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, List<String>> e : entries.entrySet()) {
                ZipEntry entry = new ZipEntry(e.getKey());
                zos.putNextEntry(entry);
                for (String line : e.getValue()) {
                    zos.write(line.getBytes(StandardCharsets.UTF_8));
                    zos.write('\n');
                }
                zos.closeEntry();
            }
        }
        return f;
    }

    /** Helper to create an *empty* zip file (no entries). */
    private File createEmptyZipFile(String prefix) throws IOException {
        File f = Files.createTempFile(prefix, ".zip").toFile();
        tempFiles.add(f);
        // Just open and close a ZipOutputStream without adding entries.
        try (FileOutputStream fos = new FileOutputStream(f);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {
            // nothing added
        }
        return f;
    }

    /*** ---------------------------- BASIC FUNCTIONALITY TESTS ---------------------------- */

    @Test
    public void testRegularReadIntoList_readsAllLines() throws IOException {
        List<String> expected = Arrays.asList("first line", "second line", "third line");
        File f = createTempFile("regular", ".txt", expected);
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(f, actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testReadIntoList_dispatchesToRegularRead() throws IOException {
        List<String> expected = Collections.singletonList("only line");
        File f = createTempFile("dispatchRegular", ".log", expected);
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(f, actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testGzFileReadIntoList_readsAllLines() throws IOException {
        List<String> expected = Arrays.asList("gz line 1", "gz line 2");
        File gz = createGzipFile("gzip", expected);
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gz, actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testReadIntoList_dispatchesToGzRead() throws IOException {
        List<String> expected = Arrays.asList("gz dispatch 1", "gz dispatch 2");
        File gz = createGzipFile("gzDispatch", expected);
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(gz, actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testZipFileReadIntoList_readsFirstEntryOnly() throws IOException {
        Map<String, List<String>> entries = new LinkedHashMap<>();
        entries.put("first.txt", Arrays.asList("first entry line1", "first entry line2"));
        entries.put("second.txt", Arrays.asList("second entry line1"));
        File zip = createMultiEntryZipFile("multiZip", entries);
        List<String> actual = new ArrayList<>();
        // readIntoList will delegate to zipFileReadIntoList
        FileToBufferUtil.readIntoList(zip, actual);
        // Only lines from the first entry should be present
        assertEquals(entries.get("first.txt"), actual);
    }

    @Test
    public void testReadIntoList_emptyRegularFile_returnsEmptyList() throws IOException {
        File empty = createTempFile("empty", ".txt", Collections.emptyList());
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(empty, actual);
        assertTrue(actual.isEmpty());
    }

    /*** ---------------------------- EDGE CASE & EXCEPTION TESTS ---------------------------- */

    @Test(expected = FileNotFoundException.class)
    public void testReadIntoList_nonExistentFile_throwsFileNotFoundException() throws IOException {
        File missing = new File("nonexistent_12345.tmp");
        // Ensure the file really does not exist
        if (missing.exists()) {
            missing.delete();
        }
        List<String> dummy = new ArrayList<>();
        FileToBufferUtil.readIntoList(missing, dummy);
    }

    @Test(expected = IOException.class)
    public void testGzFileReadIntoList_invalidGzipContent_throwsIOException() throws IOException {
        // Create a file with .gz extension but plain text inside
        List<String> plain = Collections.singletonList("not a gzip");
        File fakeGz = createTempFile("fakeGz", ".gz", plain);
        List<String> out = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(fakeGz, out);
    }

    @Test(expected = NoSuchElementException.class)
    public void testZipFileReadIntoList_emptyZip_throwsNoSuchElementException() throws IOException {
        File emptyZip = createEmptyZipFile("emptyZip");
        List<String> out = new ArrayList<>();
        // Directly invoke the private helper via the public dispatcher
        FileToBufferUtil.readIntoList(emptyZip, out);
    }

    @Test
    public void testReadInputStream_withEmptyStream_returnsEmptyList() throws IOException {
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readInputStream(emptyStream, out);
        assertTrue(out.isEmpty());
    }

    /*** ---------------------------- ADDITIONAL VALIDATION ---------------------------- */

    @Test
    public void testReadIntoList_handlesFileWithoutExtension_asRegular() throws IOException {
        List<String> expected = Arrays.asList("no ext line1", "no ext line2");
        File f = createTempFile("noExtension", "", expected);
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(f, actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testReadIntoList_handlesUpperCaseExtension() throws IOException {
        // The implementation checks endsWith(".gz") and ".zip" case‑sensitively.
        // A file named ".GZ" should be treated as a regular file.
        List<String> expected = Collections.singletonList("upper case ext line");
        File f = createTempFile("upperCase", ".GZ", expected);
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(f, actual);
        // Should be read as regular text, not as gzip
        assertEquals(expected, actual);
    }

    @Test
    public void testReadIntoList_multipleLinesWithDifferentLineEndings() throws IOException {
        // Create a file with Windows CRLF line endings
        File f = Files.createTempFile("crlf", ".txt").toFile();
        tempFiles.add(f);
        try (FileWriter fw = new FileWriter(f, StandardCharsets.UTF_8)) {
            fw.write("line1\r\nline2\r\nline3");
        }
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(f, actual);
        assertEquals(Arrays.asList("line1", "line2", "line3"), actual);
    }
}
