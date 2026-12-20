package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.util.*;
import java.util.zip.*;

import static org.junit.Assert.*;

public class FileToBufferUtilTest {

    private File tempFile;
    private List<String> result;

    @Before
    public void setUp() throws Exception {
        result = new ArrayList<>();
    }

    @After
    public void tearDown() throws Exception {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods to create temporary files of different flavours        */
    /* --------------------------------------------------------------------- */

    private File createTempTextFile(String... lines) throws IOException {
        tempFile = File.createTempFile("fuutil", ".txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tempFile), "UTF-8")) {
            for (String l : lines) {
                w.write(l);
                w.write(System.lineSeparator());
            }
        }
        return tempFile;
    }

    private File createTempGzFile(String... lines) throws IOException {
        tempFile = File.createTempFile("fuutil", ".gz");
        try (FileOutputStream fos = new FileOutputStream(tempFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer w = new OutputStreamWriter(gzos, "UTF-8")) {
            for (String l : lines) {
                w.write(l);
                w.write(System.lineSeparator());
            }
        }
        return tempFile;
    }

    private File createTempZipFile(String entryName, String... lines) throws IOException {
        tempFile = File.createTempFile("fuutil", ".zip");
        try (FileOutputStream fos = new FileOutputStream(tempFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            for (String l : lines) {
                zos.write(l.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        return tempFile;
    }

    private File createEmptyZipFile() throws IOException {
        tempFile = File.createTempFile("fuutil", ".zip");
        try (FileOutputStream fos = new FileOutputStream(tempFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // No entries added
        }
        return tempFile;
    }

    private File createCorruptGzFile() throws IOException {
        tempFile = File.createTempFile("fuutil", ".gz");
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("this is not a gzipped stream");
        }
        return tempFile;
    }

    /* --------------------------------------------------------------------- */
    /* Tests for regularReadIntoList                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void regularReadIntoList_normalFile() throws Exception {
        createTempTextFile("first line", "second line", "third line");
        FileToBufferUtil.regularReadIntoList(tempFile, result);
        assertEquals(Arrays.asList("first line", "second line", "third line"), result);
    }

    @Test
    public void regularReadIntoList_emptyFile() throws Exception {
        createTempTextFile(); // no lines
        FileToBufferUtil.regularReadIntoList(tempFile, result);
        assertTrue(result.isEmpty());
    }

    @Test(expected = FileNotFoundException.class)
    public void regularReadIntoList_nonExistentFile() throws Exception {
        File missing = new File("nonexistent_" + System.nanoTime() + ".txt");
        FileToBufferUtil.regularReadIntoList(missing, result);
    }

    @Test(expected = FileNotFoundException.class)
    public void regularReadIntoList_directory() throws Exception {
        File dir = new File(System.getProperty("java.io.tmpdir"));
        FileToBufferUtil.regularReadIntoList(dir, result);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for gzFileReadIntoList                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void gzFileReadIntoList_validGz() throws Exception {
        createTempGzFile("alpha", "beta", "gamma");
        FileToBufferUtil.gzFileReadIntoList(tempFile, result);
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), result);
    }

    @Test(expected = IOException.class)
    public void gzFileReadIntoList_corruptGz() throws Exception {
        createCorruptGzFile();
        FileToBufferUtil.gzFileReadIntoList(tempFile, result);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for zipFileReadIntoList (invoked via readIntoList)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void readIntoList_zipSingleEntry() throws Exception {
        createTempZipFile("myEntry.txt", "one", "two", "three");
        FileToBufferUtil.readIntoList(tempFile, result);
        assertEquals(Arrays.asList("one", "two", "three"), result);
    }

    @Test(expected = NoSuchElementException.class)
    public void readIntoList_zipEmptyEntries() throws Exception {
        createEmptyZipFile();
        FileToBufferUtil.readIntoList(tempFile, result);
    }

    @Test
    public void readIntoList_zipMultipleEntriesOnlyFirstRead() throws Exception {
        // create a zip with two entries; only the first must be read
        tempFile = File.createTempFile("fuutil", ".zip");
        try (FileOutputStream fos = new FileOutputStream(tempFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // first entry
            ZipEntry e1 = new ZipEntry("first.txt");
            zos.putNextEntry(e1);
            zos.write("A\nB\n".getBytes("UTF-8"));
            zos.closeEntry();

            // second entry
            ZipEntry e2 = new ZipEntry("second.txt");
            zos.putNextEntry(e2);
            zos.write("X\nY\n".getBytes("UTF-8"));
            zos.closeEntry();
        }

        FileToBufferUtil.readIntoList(tempFile, result);
        // Only lines from first entry should be present
        assertEquals(Arrays.asList("A", "B"), result);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for readIntoList with regular files (no recognised suffix)      */
    /* --------------------------------------------------------------------- */

    @Test
    public void readIntoList_regularFile_noExtension() throws Exception {
        createTempTextFile("foo", "bar");
        // rename to have no extension
        File noExt = new File(tempFile.getParentFile(),
                "noExtFile_" + System.nanoTime());
        assertTrue(tempFile.renameTo(noExt));
        tempFile = noExt;

        FileToBufferUtil.readIntoList(tempFile, result);
        assertEquals(Arrays.asList("foo", "bar"), result);
    }

    @Test(expected = NullPointerException.class)
    public void readIntoList_nullFile() throws Exception {
        FileToBufferUtil.readIntoList(null, result);
    }

    /* --------------------------------------------------------------------- */
    /* Direct tests for the package‑private readInputStream helper           */
    /* --------------------------------------------------------------------- */

    @Test
    public void readInputStream_multipleLinesIncludingEmpty() throws Exception {
        String data = "line1\n\nline3\n";
        InputStream is = new ByteArrayInputStream(data.getBytes("UTF-8"));
        FileToBufferUtil.readInputStream(is, result);
        assertEquals(Arrays.asList("line1", "", "line3"), result);
    }

    @Test
    public void readInputStream_emptyStream() throws Exception {
        InputStream is = new ByteArrayInputStream(new byte[0]);
        FileToBufferUtil.readInputStream(is, result);
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity: readIntoList selects the right concrete method     */
    /* --------------------------------------------------------------------- */

    @Test
    public void readIntoList_selectsGzBasedOnExtension() throws Exception {
        // Create a valid gz file but give it a .txt extension – it should be read as regular text
        createTempGzFile("should be read as regular");
        File txtFile = new File(tempFile.getParentFile(),
                "fake.txt");
        assertTrue(tempFile.renameTo(txtFile));
        tempFile = txtFile;

        FileToBufferUtil.readIntoList(tempFile, result);
        // Because the file is not actually gzipped (it is gzipped data but treated as plain text),
        // the regular reader will see binary data; we only assert that no exception is thrown
        // and the result list is *not* the original textual lines.
        assertFalse(result.contains("should be read as regular"));
    }

    @Test
    public void readIntoList_selectsGzWhenExtensionIsGz() throws Exception {
        createTempGzFile("gzLine1", "gzLine2");
        FileToBufferUtil.readIntoList(tempFile, result);
        assertEquals(Arrays.asList("gzLine1", "gzLine2"), result);
    }
}
