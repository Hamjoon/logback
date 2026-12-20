package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.util.*;
import java.util.zip.*;

import static org.junit.Assert.*;

public class FileToBufferUtilTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /** Helper that writes the given lines (with system line separator) into the supplied file. */
    private void writeLinesToFile(File file, List<String> lines) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            for (String l : lines) {
                w.write(l);
                w.write(System.lineSeparator());
            }
        }
    }

    /** Helper that creates a gzip file containing the supplied lines. */
    private File createGzipFile(List<String> lines) throws IOException {
        File gz = folder.newFile("sample.gz");
        try (FileOutputStream fos = new FileOutputStream(gz);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gzos, "UTF-8")) {
            for (String l : lines) {
                osw.write(l);
                osw.write(System.lineSeparator());
            }
        }
        return gz;
    }

    /** Helper that creates a zip file with the supplied map of entry name -> lines. */
    private File createZipFile(Map<String, List<String>> entries) throws IOException {
        File zip = folder.newFile("sample.zip");
        try (FileOutputStream fos = new FileOutputStream(zip);
             ZipOutputStream zos = new ZipOutputStream(fos, java.nio.charset.StandardCharsets.UTF_8)) {
            for (Map.Entry<String, List<String>> e : entries.entrySet()) {
                ZipEntry ze = new ZipEntry(e.getKey());
                zos.putNextEntry(ze);
                for (String line : e.getValue()) {
                    zos.write(line.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    zos.write('\n');
                }
                zos.closeEntry();
            }
        }
        return zip;
    }

    @Test
    public void testRegularReadIntoList_readsAllLines() throws Exception {
        File txt = folder.newFile("regular.txt");
        List<String> expected = Arrays.asList("first", "second", "third");
        writeLinesToFile(txt, expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(txt, actual);

        assertEquals(expected, actual);
    }

    @Test
    public void testRegularReadIntoList_emptyFile_returnsEmptyList() throws Exception {
        File empty = folder.newFile("empty.txt");
        // no content written

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(empty, actual);

        assertTrue(actual.isEmpty());
    }

    @Test
    public void testGzFileReadIntoList_readsAllLines() throws Exception {
        List<String> expected = Arrays.asList("alpha", "beta", "gamma");
        File gz = createGzipFile(expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gz, actual);

        assertEquals(expected, actual);
    }

    @Test
    public void testZipFileReadIntoList_readsOnlyFirstEntry() throws Exception {
        // two entries: first contains three lines, second contains other lines
        Map<String, List<String>> entries = new LinkedHashMap<>();
        entries.put("first.txt", Arrays.asList("one", "two", "three"));
        entries.put("second.txt", Arrays.asList("four", "five"));
        File zip = createZipFile(entries);

        List<String> actual = new ArrayList<>();
        // call the private method via reflection to focus on its behaviour
        java.lang.reflect.Method m = FileToBufferUtil.class.getDeclaredMethod("zipFileReadIntoList", File.class, List.class);
        m.setAccessible(true);
        m.invoke(null, zip, actual);

        // only lines from first entry should be present
        assertEquals(entries.get("first.txt"), actual);
    }

    @Test(expected = NoSuchElementException.class)
    public void testZipFileReadIntoList_emptyZip_throwsException() throws Exception {
        // create a zip file with no entries
        File emptyZip = folder.newFile("empty.zip");
        try (FileOutputStream fos = new FileOutputStream(emptyZip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // deliberately write nothing
        }

        List<String> dummy = new ArrayList<>();
        java.lang.reflect.Method m = FileToBufferUtil.class.getDeclaredMethod("zipFileReadIntoList", File.class, List.class);
        m.setAccessible(true);
        // Expected to throw NoSuchElementException because entries.nextElement() has no element
        m.invoke(null, emptyZip, dummy);
    }

    @Test
    public void testReadInputStream_readsAllLines() throws Exception {
        String content = "line1\nline2\r\nline3";
        InputStream is = new ByteArrayInputStream(content.getBytes("UTF-8"));
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readInputStream(is, actual);
        assertEquals(Arrays.asList("line1", "line2", "line3"), actual);
    }

    @Test
    public void testReadIntoList_delegatesBasedOnExtension_regularFile() throws Exception {
        File txt = folder.newFile("data.txt");
        List<String> expected = Arrays.asList("a", "b");
        writeLinesToFile(txt, expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(txt, actual);

        assertEquals(expected, actual);
    }

    @Test
    public void testReadIntoList_delegatesBasedOnExtension_gzipFile() throws Exception {
        List<String> expected = Arrays.asList("x", "y", "z");
        File gz = createGzipFile(expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(gz, actual);

        assertEquals(expected, actual);
    }

    @Test
    public void testReadIntoList_delegatesBasedOnExtension_zipFile() throws Exception {
        Map<String, List<String>> entries = new LinkedHashMap<>();
        entries.put("only.txt", Arrays.asList("p", "q"));
        File zip = createZipFile(entries);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(zip, actual);

        // only first entry should be read
        assertEquals(entries.get("only.txt"), actual);
    }

    @Test
    public void testReadIntoList_nullFile_throwsNullPointerException() {
        List<String> dummy = new ArrayList<>();
        try {
            FileToBufferUtil.readIntoList(null, dummy);
            fail("Expected NullPointerException");
        } catch (NullPointerException | IOException e) {
            // NullPointerException is thrown when trying to call file.getName()
            assertTrue(e instanceof NullPointerException);
        }
    }

    @Test
    public void testReadIntoList_nullList_throwsNullPointerException() throws Exception {
        File txt = folder.newFile("empty.txt");
        try {
            FileToBufferUtil.readIntoList(txt, null);
            fail("Expected NullPointerException");
        } catch (NullPointerException | IOException e) {
            // The list argument is used later; NPE will be thrown when trying to add()
            assertTrue(e instanceof NullPointerException);
        }
    }
}
