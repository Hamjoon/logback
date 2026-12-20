package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.*;

import static org.junit.Assert.*;

public class FileToBufferUtilTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * Helper that writes the supplied lines (terminated by '\n') into a regular file.
     */
    private File createPlainFile(String... lines) throws IOException {
        File f = folder.newFile("plain.txt");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) {
            for (String l : lines) {
                w.write(l);
                w.write('\n');
            }
        }
        return f;
    }

    /**
     * Helper that creates a GZIP file containing the supplied lines.
     */
    private File createGzFile(String... lines) throws IOException {
        File f = folder.newFile("compressed.gz");
        try (FileOutputStream fos = new FileOutputStream(f);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer w = new OutputStreamWriter(gzos, "UTF-8")) {
            for (String l : lines) {
                w.write(l);
                w.write('\n');
            }
        }
        return f;
    }

    /**
     * Helper that creates a ZIP file. The first entry will contain {@code firstLines},
     * the second entry will contain {@code secondLines}.
     */
    private File createZipFile(String firstEntryName, String[] firstLines,
                               String secondEntryName, String[] secondLines) throws IOException {
        File f = folder.newFile("archive.zip");
        try (FileOutputStream fos = new FileOutputStream(f);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // first entry
            ZipEntry e1 = new ZipEntry(firstEntryName);
            zos.putNextEntry(e1);
            for (String l : firstLines) {
                zos.write(l.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();

            // second entry
            ZipEntry e2 = new ZipEntry(secondEntryName);
            zos.putNextEntry(e2);
            for (String l : secondLines) {
                zos.write(l.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        return f;
    }

    /**
     * Helper that creates a ZIP file with **no** entries (edge case).
     */
    private File createEmptyZipFile() throws IOException {
        File f = folder.newFile("empty.zip");
        try (FileOutputStream fos = new FileOutputStream(f);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // deliberately write nothing
        }
        return f;
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for regularReadIntoList (plain text files)                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void regularReadIntoList_readsAllLines() throws IOException {
        File f = createPlainFile("line1", "line2", "line3");
        List<String> out = new ArrayList<>();

        FileToBufferUtil.regularReadIntoList(f, out);

        assertEquals(3, out.size());
        assertEquals("line1", out.get(0));
        assertEquals("line2", out.get(1));
        assertEquals("line3", out.get(2));
    }

    @Test
    public void regularReadIntoList_emptyFileProducesEmptyList() throws IOException {
        File f = createPlainFile(); // no lines
        List<String> out = new ArrayList<>();

        FileToBufferUtil.regularReadIntoList(f, out);

        assertTrue(out.isEmpty());
    }

    @Test(expected = FileNotFoundException.class)
    public void regularReadIntoList_nonExistingFileThrows() throws IOException {
        File f = new File(folder.getRoot(), "does-not-exist.txt");
        List<String> out = new ArrayList<>();

        FileToBufferUtil.regularReadIntoList(f, out);
    }

    @Test(expected = NullPointerException.class)
    public void regularReadIntoList_nullFileThrowsNPE() throws IOException {
        FileToBufferUtil.regularReadIntoList(null, new ArrayList<>());
    }

    @Test(expected = NullPointerException.class)
    public void regularReadIntoList_nullListThrowsNPE() throws IOException {
        File f = createPlainFile("a");
        FileToBufferUtil.regularReadIntoList(f, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for gzFileReadIntoList (gzip compressed files)                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void gzFileReadIntoList_readsAllLines() throws IOException {
        File f = createGzFile("gz1", "gz2");
        List<String> out = new ArrayList<>();

        FileToBufferUtil.gzFileReadIntoList(f, out);

        assertEquals(2, out.size());
        assertEquals("gz1", out.get(0));
        assertEquals("gz2", out.get(1));
    }

    @Test
    public void gzFileReadIntoList_emptyGzProducesEmptyList() throws IOException {
        File f = createGzFile(); // empty gzip
        List<String> out = new ArrayList<>();

        FileToBufferUtil.gzFileReadIntoList(f, out);

        assertTrue(out.isEmpty());
    }

    @Test(expected = IOException.class)
    public void gzFileReadIntoList_invalidGzipThrowsIOException() throws IOException {
        // create a plain text file but give it a .gz extension
        File f = folder.newFile("bogus.gz");
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) {
            w.write("not a gzip payload");
        }
        FileToBufferUtil.gzFileReadIntoList(f, new ArrayList<>());
    }

    @Test(expected = NullPointerException.class)
    public void gzFileReadIntoList_nullFileThrowsNPE() throws IOException {
        FileToBufferUtil.gzFileReadIntoList(null, new ArrayList<>());
    }

    @Test(expected = NullPointerException.class)
    public void gzFileReadIntoList_nullListThrowsNPE() throws IOException {
        File f = createGzFile("a");
        FileToBufferUtil.gzFileReadIntoList(f, null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for readIntoList (dispatches based on file extension)           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void readIntoList_delegatesToRegularRead() throws IOException {
        File f = createPlainFile("r1", "r2");
        List<String> out = new ArrayList<>();

        FileToBufferUtil.readIntoList(f, out);

        assertEquals(2, out.size());
        assertEquals("r1", out.get(0));
        assertEquals("r2", out.get(1));
    }

    @Test
    public void readIntoList_delegatesToGzRead() throws IOException {
        File f = createGzFile("gzA", "gzB");
        List<String> out = new ArrayList<>();

        FileToBufferUtil.readIntoList(f, out);

        assertEquals(2, out.size());
        assertEquals("gzA", out.get(0));
        assertEquals("gzB", out.get(1));
    }

    @Test
    public void readIntoList_delegatesToZipReadAndUsesFirstEntryOnly() throws IOException {
        File f = createZipFile("first.txt", new String[]{"zip1", "zip2"},
                               "second.txt", new String[]{"ignore1", "ignore2"});
        List<String> out = new ArrayList<>();

        FileToBufferUtil.readIntoList(f, out);

        // only the first entry is read
        assertEquals(2, out.size());
        assertEquals("zip1", out.get(0));
        assertEquals("zip2", out.get(1));
    }

    @Test(expected = NoSuchElementException.class)
    public void readIntoList_zipFileWithNoEntriesThrows() throws IOException {
        File f = createEmptyZipFile();
        FileToBufferUtil.readIntoList(f, new ArrayList<>());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for readInputStream (used internally)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void readInputStream_readsAllLinesFromPlainInputStream() throws IOException {
        String data = "alpha\nbeta\ngamma\n";
        InputStream is = new ByteArrayInputStream(data.getBytes("UTF-8"));
        List<String> out = new ArrayList<>();

        FileToBufferUtil.readInputStream(is, out);

        assertEquals(3, out.size());
        assertEquals("alpha", out.get(0));
        assertEquals("beta", out.get(1));
        assertEquals("gamma", out.get(2));
    }

    @Test
    public void readInputStream_emptyStreamProducesEmptyList() throws IOException {
        InputStream is = new ByteArrayInputStream(new byte[0]);
        List<String> out = new ArrayList<>();

        FileToBufferUtil.readInputStream(is, out);

        assertTrue(out.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void readInputStream_nullStreamThrowsNPE() throws IOException {
        FileToBufferUtil.readInputStream(null, new ArrayList<>());
    }

    @Test(expected = NullPointerException.class)
    public void readInputStream_nullListThrowsNPE() throws IOException {
        InputStream is = new ByteArrayInputStream("x".getBytes("UTF-8"));
        FileToBufferUtil.readInputStream(is, null);
    }
}
