package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileToBufferUtilTest {

    private List<String> resultList;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        resultList = new ArrayList<>();
        tempDir = createTempDirectory();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    /* -------------------------------------------------
     *  Helper methods for creating test files
     * ------------------------------------------------- */

    private File createTempDirectory() throws IOException {
        File dir = File.createTempFile("ftbuTest", "");
        assertTrue(dir.delete());
        assertTrue(dir.mkdir());
        dir.deleteOnExit();
        return dir;
    }

    private File createPlainTextFile(String name, String... lines) throws IOException {
        File f = new File(tempDir, name);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
            for (String line : lines) {
                w.write(line);
                w.write(System.lineSeparator());
            }
        }
        f.deleteOnExit();
        return f;
    }

    private File createGzFile(String name, String... lines) throws IOException {
        File plain = createPlainTextFile(name + ".tmp", lines);
        File gz = new File(tempDir, name + ".gz");
        try (FileInputStream fis = new FileInputStream(plain);
             FileOutputStream fos = new FileOutputStream(gz);
             GZIPOutputStream gzos = new GZIPOutputStream(fos)) {

            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                gzos.write(buffer, 0, read);
            }
        }
        plain.delete();
        gz.deleteOnExit();
        return gz;
    }

    private File createZipFile(String name, String entryName, String... lines) throws IOException {
        File zip = new File(tempDir, name + ".zip");
        try (FileOutputStream fos = new FileOutputStream(zip);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {

            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            for (String line : lines) {
                zos.write(line.getBytes(StandardCharsets.UTF_8));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        zip.deleteOnExit();
        return zip;
    }

    private File createZipFileWithMultipleEntries(String name,
                                                  String firstEntryName, String[] firstLines,
                                                  String secondEntryName, String[] secondLines) throws IOException {
        File zip = new File(tempDir, name + ".zip");
        try (FileOutputStream fos = new FileOutputStream(zip);
             ZipOutputStream zos = new ZipOutputStream(fos, StandardCharsets.UTF_8)) {

            // first entry
            ZipEntry e1 = new ZipEntry(firstEntryName);
            zos.putNextEntry(e1);
            for (String line : firstLines) {
                zos.write(line.getBytes(StandardCharsets.UTF_8));
                zos.write('\n');
            }
            zos.closeEntry();

            // second entry
            ZipEntry e2 = new ZipEntry(secondEntryName);
            zos.putNextEntry(e2);
            for (String line : secondLines) {
                zos.write(line.getBytes(StandardCharsets.UTF_8));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        zip.deleteOnExit();
        return zip;
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /* -------------------------------------------------
     *  Tests for readInputStream (the core private helper)
     * ------------------------------------------------- */

    @Test
    public void testReadInputStream_readsAllLines() throws IOException {
        String content = "first line\nsecond line\nthird line";
        InputStream is = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        FileToBufferUtil.readInputStream(is, resultList);

        assertThat(resultList, contains("first line", "second line", "third line"));
    }

    @Test
    public void testReadInputStream_emptyStream() throws IOException {
        InputStream is = new ByteArrayInputStream(new byte[0]);

        FileToBufferUtil.readInputStream(is, resultList);

        assertTrue(resultList.isEmpty());
    }

    /* -------------------------------------------------
     *  Tests for regularReadIntoList
     * ------------------------------------------------- */

    @Test
    public void testRegularReadIntoList_multipleLines() throws IOException {
        File f = createPlainTextFile("regular.txt", "alpha", "beta", "gamma");

        FileToBufferUtil.regularReadIntoList(f, resultList);

        assertThat(resultList, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void testRegularReadIntoList_emptyFile() throws IOException {
        File f = createPlainTextFile("empty.txt"); // no lines

        FileToBufferUtil.regularReadIntoList(f, resultList);

        assertTrue(resultList.isEmpty());
    }

    @Test(expected = FileNotFoundException.class)
    public void testRegularReadIntoList_fileDoesNotExist() throws IOException {
        File f = new File(tempDir, "nonexistent.txt");
        FileToBufferUtil.regularReadIntoList(f, resultList);
    }

    /* -------------------------------------------------
     *  Tests for gzFileReadIntoList
     * ------------------------------------------------- */

    @Test
    public void testGzFileReadIntoList_readsContent() throws IOException {
        File gz = createGzFile("sample", "one", "two", "three");

        FileToBufferUtil.gzFileReadIntoList(gz, resultList);

        assertThat(resultList, contains("one", "two", "three"));
    }

    @Test
    public void testGzFileReadIntoList_emptyGz() throws IOException {
        // Create a gz file that contains an empty text file
        File emptyPlain = createPlainTextFile("emptyTmp", new String[0]);
        File gz = new File(tempDir, "empty.gz");
        try (FileInputStream fis = new FileInputStream(emptyPlain);
             FileOutputStream fos = new FileOutputStream(gz);
             GZIPOutputStream gzos = new GZIPOutputStream(fos)) {

            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                gzos.write(buffer, 0, read);
            }
        }
        emptyPlain.delete();

        FileToBufferUtil.gzFileReadIntoList(gz, resultList);
        assertTrue(resultList.isEmpty());
    }

    /* -------------------------------------------------
     *  Tests for zipFileReadIntoList
     * ------------------------------------------------- */

    @Test
    public void testZipFileReadIntoList_singleEntry() throws IOException {
        File zip = createZipFile("single", "data.txt", "x", "y", "z");

        // The public method readIntoList decides the type based on extension
        FileToBufferUtil.readIntoList(zip, resultList);

        assertThat(resultList, contains("x", "y", "z"));
    }

    @Test
    public void testZipFileReadIntoList_multipleEntriesOnlyFirstIsRead() throws IOException {
        File zip = createZipFileWithMultipleEntries(
                "multi",
                "first.txt", new String[]{"a", "b"},
                "second.txt", new String[]{"c", "d"}
        );

        FileToBufferUtil.readIntoList(zip, resultList);

        // Only lines from the first entry should be present
        assertThat(resultList, contains("a", "b"));
        // Ensure second entry lines are NOT present
        assertThat(resultList, not(hasItem("c")));
        assertThat(resultList, not(hasItem("d")));
    }

    @Test
    public void testZipFileReadIntoList_emptyEntry() throws IOException {
        File zip = createZipFile("emptyEntry", "empty.txt"); // no lines written

        FileToBufferUtil.readIntoList(zip, resultList);

        assertTrue(resultList.isEmpty());
    }

    /* -------------------------------------------------
     *  Tests for readIntoList dispatch logic
     * ------------------------------------------------- */

    @Test
    public void testReadIntoList_dispatchesToRegularForPlainFile() throws IOException {
        File f = createPlainTextFile("dispatch.txt", "p", "q");

        FileToBufferUtil.readIntoList(f, resultList);

        assertThat(resultList, contains("p", "q"));
    }

    @Test
    public void testReadIntoList_dispatchesToGzForGzFile() throws IOException {
        File gz = createGzFile("dispatchGz", "g1", "g2");

        FileToBufferUtil.readIntoList(gz, resultList);

        assertThat(resultList, contains("g1", "g2"));
    }

    @Test
    public void testReadIntoList_dispatchesToZipForZipFile() throws IOException {
        File zip = createZipFile("dispatchZip", "z.txt", "z1", "z2");

        FileToBufferUtil.readIntoList(zip, resultList);

        assertThat(resultList, contains("z1", "z2"));
    }

    @Test(expected = IOException.class)
    public void testReadIntoList_propagatesIOExceptionWhenFileIsUnreadable() throws IOException {
        // Create a file and remove read permission (platform dependent)
        File f = createPlainTextFile("noRead.txt", "secret");
        assertTrue(f.setReadable(false));

        try {
            FileToBufferUtil.readIntoList(f, resultList);
        } finally {
            // Restore permission so that tearDown can delete the file
            f.setReadable(true);
        }
    }
}
