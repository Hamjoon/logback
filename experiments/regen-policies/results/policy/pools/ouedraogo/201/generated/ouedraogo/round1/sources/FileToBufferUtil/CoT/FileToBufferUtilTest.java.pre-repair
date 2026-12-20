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

    private List<String> resultList;

    @Before
    public void setUp() {
        resultList = new ArrayList<>();
    }

    @After
    public void tearDown() {
        resultList.clear();
    }

    /* -------------------------------------------------
     *  Public method signatures extracted from FileToBufferUtil
     * -------------------------------------------------
     *  public static void readIntoList(File file, List<String> stringList) throws IOException
     *  public static void regularReadIntoList(File file, List<String> stringList) throws IOException
     *  public static void gzFileReadIntoList(File file, List<String> stringList) throws IOException
     * ------------------------------------------------- */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testRegularReadIntoList_SimpleFile() throws IOException {
        File tempFile = createTempFileWithContent("line1\nline2\nline3");
        FileToBufferUtil.regularReadIntoList(tempFile, resultList);
        assertEquals(Arrays.asList("line1", "line2", "line3"), resultList);
        tempFile.delete();
    }

    @Test
    public void testReadIntoList_RegularFile() throws IOException {
        File tempFile = createTempFileWithContent("a\nb");
        FileToBufferUtil.readIntoList(tempFile, resultList);
        assertEquals(Arrays.asList("a", "b"), resultList);
        tempFile.delete();
    }

    @Test
    public void testGzFileReadIntoList_SimpleGzip() throws IOException {
        File gzipFile = createGzipFileWithContent("g1\ng2");
        FileToBufferUtil.gzFileReadIntoList(gzipFile, resultList);
        assertEquals(Arrays.asList("g1", "g2"), resultList);
        gzipFile.delete();
    }

    @Test
    public void testReadIntoList_GzipFile() throws IOException {
        File gzipFile = createGzipFileWithContent("x\ny\nz");
        FileToBufferUtil.readIntoList(gzipFile, resultList);
        assertEquals(Arrays.asList("x", "y", "z"), resultList);
        gzipFile.delete();
    }

    @Test
    public void testReadIntoList_ZipFile_SingleEntry() throws IOException {
        File zipFile = createZipFileWithEntries(
                new AbstractMap.SimpleEntry<>("entry.txt", "e1\ne2"));
        FileToBufferUtil.readIntoList(zipFile, resultList);
        // Only the first entry is read
        assertEquals(Arrays.asList("e1", "e2"), resultList);
        zipFile.delete();
    }

    /* -------------------------------------------------
     *  Edge case & exception handling tests
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testReadIntoList_NullFile() throws IOException {
        FileToBufferUtil.readIntoList(null, resultList);
    }

    @Test(expected = NullPointerException.class)
    public void testReadIntoList_NullList() throws IOException {
        File tempFile = createTempFileWithContent("content");
        FileToBufferUtil.readIntoList(tempFile, null);
        tempFile.delete();
    }

    @Test
    public void testReadIntoList_EmptyRegularFile() throws IOException {
        File emptyFile = File.createTempFile("empty", ".txt");
        emptyFile.deleteOnExit();
        FileToBufferUtil.readIntoList(emptyFile, resultList);
        assertTrue(resultList.isEmpty());
        emptyFile.delete();
    }

    @Test
    public void testReadIntoList_EmptyGzipFile() throws IOException {
        File emptyGzip = createGzipFileWithContent("");
        FileToBufferUtil.readIntoList(emptyGzip, resultList);
        assertTrue(resultList.isEmpty());
        emptyGzip.delete();
    }

    @Test(expected = IOException.class)
    public void testReadIntoList_CorruptGzipFile() throws IOException {
        File corruptGzip = createCorruptGzipFile();
        FileToBufferUtil.readIntoList(corruptGzip, resultList);
        corruptGzip.delete();
    }

    @Test(expected = NoSuchElementException.class)
    public void testReadIntoList_EmptyZipFile() throws IOException {
        File emptyZip = createEmptyZipFile();
        FileToBufferUtil.readIntoList(emptyZip, resultList);
        emptyZip.delete();
    }

    @Test
    public void testReadIntoList_ZipFile_MultipleEntries_FirstOnly() throws IOException {
        File zipFile = createZipFileWithEntries(
                new AbstractMap.SimpleEntry<>("first.txt", "first1\nfirst2"),
                new AbstractMap.SimpleEntry<>("second.txt", "second1\nsecond2"));
        FileToBufferUtil.readIntoList(zipFile, resultList);
        // Should contain only the lines from the first entry
        assertEquals(Arrays.asList("first1", "first2"), resultList);
        zipFile.delete();
    }

    /* -------------------------------------------------
     *  Helper methods for creating test files
     * ------------------------------------------------- */

    private File createTempFileWithContent(String content) throws IOException {
        File temp = File.createTempFile("test", ".txt");
        temp.deleteOnExit();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(temp), "UTF-8")) {
            writer.write(content);
        }
        return temp;
    }

    private File createGzipFileWithContent(String content) throws IOException {
        File gzipFile = File.createTempFile("test", ".gz");
        gzipFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(gzipFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer writer = new OutputStreamWriter(gzos, "UTF-8")) {
            writer.write(content);
        }
        return gzipFile;
    }

    private File createCorruptGzipFile() throws IOException {
        File corrupt = File.createTempFile("corrupt", ".gz");
        corrupt.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(corrupt)) {
            // Write random bytes that do not represent a valid gzip stream
            fos.write(new byte[]{0x1, 0x2, 0x3, 0x4});
        }
        return corrupt;
    }

    private File createZipFileWithEntries(AbstractMap.SimpleEntry<String, String>... entries) throws IOException {
        File zipFile = File.createTempFile("test", ".zip");
        zipFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            for (AbstractMap.SimpleEntry<String, String> entry : entries) {
                ZipEntry zipEntry = new ZipEntry(entry.getKey());
                zos.putNextEntry(zipEntry);
                byte[] data = entry.getValue().getBytes("UTF-8");
                zos.write(data, 0, data.length);
                zos.closeEntry();
            }
        }
        return zipFile;
    }

    private File createEmptyZipFile() throws IOException {
        File zipFile = File.createTempFile("empty", ".zip");
        zipFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // No entries added
        }
        return zipFile;
    }
}
