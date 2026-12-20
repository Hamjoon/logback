package ch.qos.logback.core.testUtil;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import java.io.*;
import java.util.*;
import java.util.zip.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileToBufferUtilTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /* --------------------------------------------------------------
     *  List of public (and package‑private) methods of FileToBufferUtil
     * --------------------------------------------------------------
     *
     *  public static void readIntoList(File file, List<String> stringList) throws IOException
     *  public static void regularReadIntoList(File file, List<String> stringList) throws IOException
     *  public static void gzFileReadIntoList(File file, List<String> stringList) throws IOException
     *  static void readInputStream(InputStream is, List<String> stringList) throws IOException   (package‑private)
     *
     * -------------------------------------------------------------- */

    /** Helper that writes the given lines (each terminated by a newline) to a plain text file. */
    private File createPlainFile(String fileName, List<String> lines) throws IOException {
        File file = temporaryFolder.newFile(fileName);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            for (String l : lines) {
                w.write(l);
                w.write(System.lineSeparator());
            }
        }
        return file;
    }

    /** Helper that creates a .gz file containing the supplied lines. */
    private File createGzipFile(String fileName, List<String> lines) throws IOException {
        File file = temporaryFolder.newFile(fileName);
        try (FileOutputStream fos = new FileOutputStream(file);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer w = new OutputStreamWriter(gzos, "UTF-8")) {
            for (String l : lines) {
                w.write(l);
                w.write(System.lineSeparator());
            }
        }
        return file;
    }

    /** Helper that creates a .zip file with the given map: entryName -> lines. */
    private File createZipFile(String fileName, Map<String, List<String>> entries) throws IOException {
        File file = temporaryFolder.newFile(fileName);
        try (FileOutputStream fos = new FileOutputStream(file);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            for (Map.Entry<String, List<String>> e : entries.entrySet()) {
                ZipEntry zipEntry = new ZipEntry(e.getKey());
                zos.putNextEntry(zipEntry);
                for (String line : e.getValue()) {
                    zos.write(line.getBytes("UTF-8"));
                    zos.write('\n');
                }
                zos.closeEntry();
            }
        }
        return file;
    }

    /* --------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testRegularReadIntoList_readsAllLines() throws IOException {
        List<String> expected = Arrays.asList("first line", "second line", "third line");
        File file = createPlainFile("regular.txt", expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(file, actual);

        assertThat(actual, is(expected));
    }

    @Test
    public void testGzFileReadIntoList_readsAllLines() throws IOException {
        List<String> expected = Arrays.asList("gz line 1", "gz line 2");
        File gzFile = createGzipFile("data.gz", expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gzFile, actual);

        assertThat(actual, is(expected));
    }

    @Test
    public void testZipFileReadIntoList_readsFirstEntryOnly() throws IOException {
        Map<String, List<String>> entries = new LinkedHashMap<>();
        entries.put("first.txt", Arrays.asList("first entry line 1", "first entry line 2"));
        entries.put("second.txt", Arrays.asList("second entry line 1"));
        File zipFile = createZipFile("multiple.zip", entries);

        List<String> actual = new ArrayList<>();
        // zipFileReadIntoList is private – we test the public dispatcher
        FileToBufferUtil.readIntoList(zipFile, actual);

        // only the first entry should be read
        assertThat(actual, is(entries.get("first.txt")));
    }

    @Test
    public void testReadInputStream_readsAllLines() throws IOException {
        List<String> lines = Arrays.asList("alpha", "beta", "gamma");
        ByteArrayInputStream bais = new ByteArrayInputStream(
                String.join(System.lineSeparator(), lines).getBytes("UTF-8"));
        List<String> target = new ArrayList<>();

        FileToBufferUtil.readInputStream(bais, target);

        assertThat(target, is(lines));
    }

    @Test
    public void testReadIntoList_delegatesBasedOnExtension() throws IOException {
        List<String> txtLines = Collections.singletonList("plain");
        List<String> gzLines = Collections.singletonList("compressed");
        List<String> zipLines = Collections.singletonList("zipped");

        File txtFile = createPlainFile("sample.txt", txtLines);
        File gzFile = createGzipFile("sample.gz", gzLines);
        File zipFile = createZipFile("sample.zip",
                Collections.singletonMap("entry.txt", zipLines));

        List<String> result = new ArrayList<>();

        // plain file
        FileToBufferUtil.readIntoList(txtFile, result);
        assertThat(result, is(txtLines));
        result.clear();

        // gz file
        FileToBufferUtil.readIntoList(gzFile, result);
        assertThat(result, is(gzLines));
        result.clear();

        // zip file (first entry)
        FileToBufferUtil.readIntoList(zipFile, result);
        assertThat(result, is(zipLines));
    }

    /* --------------------------------------------------------------
     *  Edge‑case & exception tests
     * -------------------------------------------------------------- */

    @Test(expected = FileNotFoundException.class)
    public void testRegularReadIntoList_fileDoesNotExist_throwsException() throws IOException {
        File nonExistent = new File(temporaryFolder.getRoot(), "does-not-exist.txt");
        FileToBufferUtil.regularReadIntoList(nonExistent, new ArrayList<>());
    }

    @Test(expected = FileNotFoundException.class)
    public void testGzFileReadIntoList_fileDoesNotExist_throwsException() throws IOException {
        File nonExistent = new File(temporaryFolder.getRoot(), "missing.gz");
        FileToBufferUtil.gzFileReadIntoList(nonExistent, new ArrayList<>());
    }

    @Test(expected = IOException.class)
    public void testGzFileReadIntoList_invalidGzip_throwsIOException() throws IOException {
        // Create a file with .gz extension but without gzip header
        File badGz = temporaryFolder.newFile("bad.gz");
        try (FileWriter fw = new FileWriter(badGz)) {
            fw.write("not a gzip stream");
        }
        FileToBufferUtil.gzFileReadIntoList(badGz, new ArrayList<>());
    }

    @Test(expected = NoSuchElementException.class)
    public void testZipFileReadIntoList_emptyZip_throwsNoSuchElementException() throws IOException {
        // Create an empty zip (no entries)
        File emptyZip = temporaryFolder.newFile("empty.zip");
        try (FileOutputStream fos = new FileOutputStream(emptyZip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // no entries added
        }
        // Directly invoke the private method via reflection to isolate the behavior
        try {
            java.lang.reflect.Method m = FileToBufferUtil.class.getDeclaredMethod(
                    "zipFileReadIntoList", File.class, List.class);
            m.setAccessible(true);
            m.invoke(null, emptyZip, new ArrayList<>());
        } catch (java.lang.reflect.InvocationTargetException e) {
            // Unwrap the underlying exception for JUnit's expected clause
            throw (RuntimeException) e.getCause();
        }
    }

    @Test(expected = NullPointerException.class)
    public void testReadInputStream_nullInputStream_throwsNPE() throws IOException {
        FileToBufferUtil.readInputStream(null, new ArrayList<>());
    }

    @Test
    public void testReadIntoList_emptyPlainFile_returnsEmptyList() throws IOException {
        File empty = createPlainFile("empty.txt", Collections.emptyList());
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(empty, result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testReadIntoList_emptyGzipFile_returnsEmptyList() throws IOException {
        // Create a valid gzip file with no content
        File emptyGz = temporaryFolder.newFile("empty.gz");
        try (FileOutputStream fos = new FileOutputStream(emptyGz);
             GZIPOutputStream gzos = new GZIPOutputStream(fos)) {
            // write nothing
        }
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(emptyGz, result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testReadIntoList_emptyZipFile_throwsNoSuchElementException() throws IOException {
        // Create a zip with a single empty entry – this is allowed and should produce an empty list
        File zip = temporaryFolder.newFile("emptyEntry.zip");
        try (FileOutputStream fos = new FileOutputStream(zip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry("empty.txt");
            zos.putNextEntry(entry);
            // no data written
            zos.closeEntry();
        }

        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zip, result);
        assertTrue(result.isEmpty());
    }
}
