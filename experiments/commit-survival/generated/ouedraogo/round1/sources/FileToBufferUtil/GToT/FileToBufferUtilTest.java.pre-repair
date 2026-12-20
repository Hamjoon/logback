package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.*;
import java.util.zip.*;

public class FileToBufferUtilTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /* -------------------------------------------------------------
     * Helper methods to create test resources
     * ------------------------------------------------------------- */

    /** Writes the supplied lines (each terminated by a newline) into a regular file. */
    private File createPlainFile(String name, String... lines) throws IOException {
        File f = folder.newFile(name);
        try (Writer w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), "UTF-8"))) {
            for (String line : lines) {
                w.write(line);
                w.write("\n");
            }
        }
        return f;
    }

    /** Creates a GZIP‑compressed file containing the supplied lines. */
    private File createGzFile(String name, String... lines) throws IOException {
        File f = folder.newFile(name);
        try (FileOutputStream fos = new FileOutputStream(f);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer w = new BufferedWriter(new OutputStreamWriter(gzos, "UTF-8"))) {
            for (String line : lines) {
                w.write(line);
                w.write("\n");
            }
        }
        return f;
    }

    /** Creates a ZIP file with a single entry (named entryName) that contains the supplied lines. */
    private File createZipFile(String name, String entryName, String... lines) throws IOException {
        File f = folder.newFile(name);
        try (FileOutputStream fos = new FileOutputStream(f);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            for (String line : lines) {
                zos.write(line.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        return f;
    }

    /** Creates a ZIP file with *two* entries – used to verify that only the first entry is read. */
    private File createZipFileWithTwoEntries(String name,
                                              String firstEntryName, String[] firstLines,
                                              String secondEntryName, String[] secondLines) throws IOException {
        File f = folder.newFile(name);
        try (FileOutputStream fos = new FileOutputStream(f);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            ZipEntry e1 = new ZipEntry(firstEntryName);
            zos.putNextEntry(e1);
            for (String line : firstLines) {
                zos.write(line.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();

            ZipEntry e2 = new ZipEntry(secondEntryName);
            zos.putNextEntry(e2);
            for (String line : secondLines) {
                zos.write(line.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        return f;
    }

    /** Returns an InputStream that yields the supplied lines (each terminated by '\n'). */
    private InputStream linesAsInputStream(String... lines) {
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            sb.append(line).append('\n');
        }
        return new ByteArrayInputStream(sb.toString().getBytes());
    }

    /* -------------------------------------------------------------
     * Tests for regularReadIntoList
     * ------------------------------------------------------------- */

    @Test
    public void regularReadIntoList_multipleLines() throws IOException {
        File f = createPlainFile("regular.txt", "alpha", "beta", "gamma");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(f, out);
        assertThat(out, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void regularReadIntoList_emptyFile() throws IOException {
        File f = createPlainFile("empty.txt"); // no lines
        List<String> out = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(f, out);
        assertTrue(out.isEmpty());
    }

    @Test(expected = IOException.class)
    public void regularReadIntoList_nonExistingFile() throws IOException {
        File f = new File(folder.getRoot(), "doesNotExist.txt");
        FileToBufferUtil.regularReadIntoList(f, new ArrayList<>());
    }

    /* -------------------------------------------------------------
     * Tests for gzFileReadIntoList
     * ------------------------------------------------------------- */

    @Test
    public void gzFileReadIntoList_multipleLines() throws IOException {
        File gz = createGzFile("data.gz", "one", "two", "three");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gz, out);
        assertThat(out, contains("one", "two", "three"));
    }

    @Test(expected = IOException.class)
    public void gzFileReadIntoList_corruptGzip() throws IOException {
        // create a file that is *not* a valid gzip stream
        File f = folder.newFile("bad.gz");
        try (FileWriter fw = new FileWriter(f)) {
            fw.write("not a gzip");
        }
        FileToBufferUtil.gzFileReadIntoList(f, new ArrayList<>());
    }

    /* -------------------------------------------------------------
     * Tests for readInputStream (package‑private)
     * ------------------------------------------------------------- */

    @Test
    public void readInputStream_readsAllLines() throws IOException {
        InputStream is = linesAsInputStream("line1", "line2", "line3");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readInputStream(is, out);
        assertThat(out, contains("line1", "line2", "line3"));
    }

    @Test
    public void readInputStream_emptyStream() throws IOException {
        InputStream is = new ByteArrayInputStream(new byte[0]);
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readInputStream(is, out);
        assertTrue(out.isEmpty());
    }

    /* -------------------------------------------------------------
     * Tests for readIntoList – dispatch logic
     * ------------------------------------------------------------- */

    @Test
    public void readIntoList_dispatchesToRegular() throws IOException {
        File f = createPlainFile("plain.txt", "a", "b");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(f, out);
        assertThat(out, contains("a", "b"));
    }

    @Test
    public void readIntoList_dispatchesToGz() throws IOException {
        File gz = createGzFile("archive.gz", "x", "y");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(gz, out);
        assertThat(out, contains("x", "y"));
    }

    @Test
    public void readIntoList_dispatchesToZip() throws IOException {
        File zip = createZipFile("bundle.zip", "entry.txt", "p", "q");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(zip, out);
        // zipFileReadIntoList reads ONLY the first entry
        assertThat(out, contains("p", "q"));
    }

    @Test(expected = NullPointerException.class)
    public void readIntoList_nullFile() throws IOException {
        FileToBufferUtil.readIntoList(null, new ArrayList<>());
    }

    @Test(expected = NullPointerException.class)
    public void readIntoList_nullList() throws IOException {
        File f = createPlainFile("dummy.txt", "x");
        FileToBufferUtil.readIntoList(f, null);
    }

    /* -------------------------------------------------------------
     * Tests for zip handling edge cases
     * ------------------------------------------------------------- */

    @Test(expected = NoSuchElementException.class)
    public void zipFileReadIntoList_emptyZip_throwsNoSuchElementException() throws IOException {
        // Create a zip with no entries
        File emptyZip = folder.newFile("empty.zip");
        try (FileOutputStream fos = new FileOutputStream(emptyZip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // deliberately write nothing
        }
        // readIntoList will delegate to zipFileReadIntoList and fail on nextElement()
        FileToBufferUtil.readIntoList(emptyZip, new ArrayList<>());
    }

    @Test
    public void zipFileReadIntoList_multipleEntriesOnlyFirstIsRead() throws IOException {
        File zip = createZipFileWithTwoEntries(
                "twopart.zip",
                "first.txt", new String[]{"first1", "first2"},
                "second.txt", new String[]{"second1", "second2"});

        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(zip, out);
        // Expect only lines from the first entry
        assertThat(out, contains("first1", "first2"));
    }

    /* -------------------------------------------------------------
     * Tests for error handling in zipFileReadIntoList (corrupt zip)
     * ------------------------------------------------------------- */

    @Test(expected = IOException.class)
    public void zipFileReadIntoList_corruptZipThrowsIOException() throws IOException {
        // Create a file that is not a valid zip archive
        File badZip = folder.newFile("bad.zip");
        try (FileWriter fw = new FileWriter(badZip)) {
            fw.write("this is not a zip file");
        }
        FileToBufferUtil.readIntoList(badZip, new ArrayList<>());
    }
}
