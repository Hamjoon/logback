package ch.qos.logback.core.testUtil;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import java.io.*;
import java.util.*;
import java.util.zip.*;

import static org.junit.Assert.*;

public class FileToBufferUtilTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * Helper that writes the given lines (with platform line separator) to the supplied file.
     */
    private void writeLinesToFile(File file, List<String> lines) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            for (String line : lines) {
                w.write(line);
                w.write(System.lineSeparator());
            }
        }
    }

    /**
     * Helper that creates a .gz file containing the supplied lines.
     */
    private File createGzFile(List<String> lines) throws IOException {
        File gzFile = tempFolder.newFile("sample.gz");
        try (FileOutputStream fos = new FileOutputStream(gzFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer w = new OutputStreamWriter(gzos, "UTF-8")) {
            for (String line : lines) {
                w.write(line);
                w.write(System.lineSeparator());
            }
        }
        return gzFile;
    }

    /**
     * Helper that creates a .zip file with a single entry named {@code entryName}
     * containing the supplied lines.
     */
    private File createZipFile(String entryName, List<String> lines) throws IOException {
        File zipFile = tempFolder.newFile("sample.zip");
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            Writer w = new OutputStreamWriter(zos, "UTF-8");
            for (String line : lines) {
                w.write(line);
                w.write(System.lineSeparator());
            }
            w.flush();
            zos.closeEntry();
        }
        return zipFile;
    }

    @Test
    public void testRegularReadIntoList_readsAllLines() throws Exception {
        List<String> expected = Arrays.asList("first line", "second line", "third line");
        File txtFile = tempFolder.newFile("regular.txt");
        writeLinesToFile(txtFile, expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(txtFile, actual);

        assertEquals("All lines must be read from a regular file", expected, actual);
    }

    @Test
    public void testGzFileReadIntoList_readsAllLines() throws Exception {
        List<String> expected = Arrays.asList("alpha", "beta", "gamma");
        File gzFile = createGzFile(expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gzFile, actual);

        assertEquals("All lines must be read from a gzipped file", expected, actual);
    }

    @Test
    public void testZipFileReadIntoList_readsFirstEntryOnly() throws Exception {
        List<String> entry1 = Arrays.asList("one", "two");
        List<String> entry2 = Arrays.asList("A", "B", "C");

        // Build a zip with two entries; the utility reads only the first.
        File zipFile = tempFolder.newFile("twopart.zip");
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // first entry
            ZipEntry e1 = new ZipEntry("first.txt");
            zos.putNextEntry(e1);
            Writer w1 = new OutputStreamWriter(zos, "UTF-8");
            for (String line : entry1) {
                w1.write(line);
                w1.write(System.lineSeparator());
            }
            w1.flush();
            zos.closeEntry();

            // second entry
            ZipEntry e2 = new ZipEntry("second.txt");
            zos.putNextEntry(e2);
            Writer w2 = new OutputStreamWriter(zos, "UTF-8");
            for (String line : entry2) {
                w2.write(line);
                w2.write(System.lineSeparator());
            }
            w2.flush();
            zos.closeEntry();
        }

        List<String> actual = new ArrayList<>();
        // invoke the private helper via the public entry point
        FileToBufferUtil.readIntoList(zipFile, actual);

        assertEquals("Only the first zip entry should be read", entry1, actual);
    }

    @Test
    public void testReadInputStream_readsAllLinesFromByteArray() throws Exception {
        List<String> expected = Arrays.asList("lineA", "lineB");
        String content = String.join(System.lineSeparator(), expected) + System.lineSeparator();
        InputStream is = new ByteArrayInputStream(content.getBytes("UTF-8"));

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readInputStream(is, actual);

        assertEquals("All lines must be read from a generic InputStream", expected, actual);
    }

    @Test
    public void testReadIntoList_delegatesBasedOnExtension() throws Exception {
        List<String> txtLines = Arrays.asList("txt1", "txt2");
        File txtFile = tempFolder.newFile("data.txt");
        writeLinesToFile(txtFile, txtLines);

        List<String> gzLines = Arrays.asList("gz1", "gz2");
        File gzFile = createGzFile(gzLines);

        List<String> zipLines = Arrays.asList("zip1", "zip2");
        File zipFile = createZipFile("inner.txt", zipLines);

        // regular file
        List<String> actualTxt = new ArrayList<>();
        FileToBufferUtil.readIntoList(txtFile, actualTxt);
        assertEquals(txtLines, actualTxt);

        // gz file
        List<String> actualGz = new ArrayList<>();
        FileToBufferUtil.readIntoList(gzFile, actualGz);
        assertEquals(gzLines, actualGz);

        // zip file
        List<String> actualZip = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipFile, actualZip);
        assertEquals(zipLines, actualZip);
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoList_nullFile_throwsNPE() throws Exception {
        FileToBufferUtil.readIntoList(null, new ArrayList<String>());
    }

    @Test(expected = NoSuchElementException.class)
    public void testZipFileReadIntoList_emptyZip_throwsException() throws Exception {
        // Create an empty zip (no entries)
        File emptyZip = tempFolder.newFile("empty.zip");
        try (FileOutputStream fos = new FileOutputStream(emptyZip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // deliberately do not add any entries
        }

        // Directly invoke the private helper via reflection to focus on zip handling
        java.lang.reflect.Method m = FileToBufferUtil.class.getDeclaredMethod("zipFileReadIntoList", File.class, List.class);
        m.setAccessible(true);
        m.invoke(null, emptyZip, new ArrayList<String>());
    }

    @Test
    public void testRegularReadIntoList_emptyFile_returnsEmptyList() throws Exception {
        File emptyFile = tempFolder.newFile("empty.txt");
        // No content written

        List<String> result = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(emptyFile, result);

        assertTrue("Result list must be empty for an empty file", result.isEmpty());
    }

    @Test
    public void testGzFileReadIntoList_emptyGz_returnsEmptyList() throws Exception {
        // Create a gz file with no data
        File gzFile = tempFolder.newFile("empty.gz");
        try (FileOutputStream fos = new FileOutputStream(gzFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos)) {
            // write nothing
        }

        List<String> result = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gzFile, result);
        assertTrue("Result list must be empty for an empty gz file", result.isEmpty());
    }

    @Test
    public void testZipFileReadIntoList_singleEmptyEntry_returnsEmptyList() throws Exception {
        File zipFile = tempFolder.newFile("emptyEntry.zip");
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry emptyEntry = new ZipEntry("empty.txt");
            zos.putNextEntry(emptyEntry);
            // no data written
            zos.closeEntry();
        }

        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipFile, result);
        assertTrue("Result list must be empty when the first zip entry is empty", result.isEmpty());
    }
}
