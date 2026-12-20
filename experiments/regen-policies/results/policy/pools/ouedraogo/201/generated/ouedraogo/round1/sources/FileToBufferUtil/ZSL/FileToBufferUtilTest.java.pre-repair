package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.*;

public class FileToBufferUtilTest {

    private List<File> filesToDelete;

    @Before
    public void setUp() {
        filesToDelete = new ArrayList<>();
    }

    @After
    public void tearDown() {
        for (File f : filesToDelete) {
            if (f != null && f.exists()) {
                f.delete();
            }
        }
    }

    /** Helper to create a temporary plain‑text file with the supplied lines. */
    private File createTempTextFile(String... lines) throws IOException {
        File tmp = File.createTempFile("ftbutil-", ".txt");
        filesToDelete.add(tmp);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tmp), "UTF-8")) {
            for (String line : lines) {
                w.write(line);
                w.write(System.lineSeparator());
            }
        }
        return tmp;
    }

    /** Helper to create a GZIP file containing the supplied lines. */
    private File createTempGzipFile(String... lines) throws IOException {
        File tmp = File.createTempFile("ftbutil-", ".gz");
        filesToDelete.add(tmp);
        try (FileOutputStream fos = new FileOutputStream(tmp);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer w = new OutputStreamWriter(gzos, "UTF-8")) {
            for (String line : lines) {
                w.write(line);
                w.write(System.lineSeparator());
            }
        }
        return tmp;
    }

    /** Helper to create a ZIP file containing a single entry with the supplied lines. */
    private File createTempZipFile(String entryName, String... lines) throws IOException {
        File tmp = File.createTempFile("ftbutil-", ".zip");
        filesToDelete.add(tmp);
        try (FileOutputStream fos = new FileOutputStream(tmp);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            try (Writer w = new OutputStreamWriter(zos, "UTF-8")) {
                for (String line : lines) {
                    w.write(line);
                    w.write(System.lineSeparator());
                }
            }
            zos.closeEntry();
        }
        return tmp;
    }

    @Test
    public void testRegularReadIntoList_readsAllLines() throws IOException {
        File txt = createTempTextFile("first line", "second line", "third line");
        List<String> result = new ArrayList<>();

        FileToBufferUtil.regularReadIntoList(txt, result);

        assertThat(result, contains("first line", "second line", "third line"));
    }

    @Test
    public void testGzFileReadIntoList_readsAllLines() throws IOException {
        File gz = createTempGzipFile("alpha", "beta", "gamma");
        List<String> result = new ArrayList<>();

        FileToBufferUtil.gzFileReadIntoList(gz, result);

        assertThat(result, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void testReadInputStream_readsAllLinesFromByteArray() throws IOException {
        String data = "line1\nline2\r\nline3";
        InputStream is = new ByteArrayInputStream(data.getBytes("UTF-8"));
        List<String> result = new ArrayList<>();

        FileToBufferUtil.readInputStream(is, result);

        // BufferedReader normalises line endings, so we expect three entries.
        assertThat(result, contains("line1", "line2", "line3"));
    }

    @Test
    public void testZipFileReadIntoList_readsFirstEntryOnly() throws IOException {
        // Create a zip with two entries; the util should read only the first.
        File zip = File.createTempFile("ftbutil-", ".zip");
        filesToDelete.add(zip);
        try (FileOutputStream fos = new FileOutputStream(zip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // first entry
            ZipEntry entry1 = new ZipEntry("first.txt");
            zos.putNextEntry(entry1);
            zos.write("first entry line".getBytes("UTF-8"));
            zos.closeEntry();

            // second entry – should be ignored by the util
            ZipEntry entry2 = new ZipEntry("second.txt");
            zos.putNextEntry(entry2);
            zos.write("second entry line".getBytes("UTF-8"));
            zos.closeEntry();
        }

        List<String> result = new ArrayList<>();
        // Use the public dispatcher to trigger zip handling.
        FileToBufferUtil.readIntoList(zip, result);

        // The first entry contains a single line without a line separator.
        assertThat(result, contains("first entry line"));
    }

    @Test
    public void testReadIntoList_dispatchesBasedOnExtension() throws IOException {
        // Plain text
        File txt = createTempTextFile("plain");
        // GZIP
        File gz = createTempGzipFile("gzipped");
        // ZIP
        File zip = createTempZipFile("zip.txt", "zipped");

        List<String> listTxt = new ArrayList<>();
        List<String> listGz = new ArrayList<>();
        List<String> listZip = new ArrayList<>();

        FileToBufferUtil.readIntoList(txt, listTxt);
        FileToBufferUtil.readIntoList(gz, listGz);
        FileToBufferUtil.readIntoList(zip, listZip);

        assertThat(listTxt, contains("plain"));
        assertThat(listGz, contains("gzipped"));
        assertThat(listZip, contains("zipped"));
    }

    @Test
    public void testReadIntoList_withEmptyFileReturnsEmptyList() throws IOException {
        File empty = createTempTextFile(); // no lines
        List<String> result = new ArrayList<>();

        FileToBufferUtil.readIntoList(empty, result);

        assertTrue("Result list should be empty for an empty file", result.isEmpty());
    }
}
