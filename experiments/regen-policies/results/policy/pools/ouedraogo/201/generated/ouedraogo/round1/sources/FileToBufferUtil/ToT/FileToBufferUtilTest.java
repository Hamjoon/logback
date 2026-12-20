package ch.qos.logback.core.testUtil;

// ---------------------------------------------------------------------------
// Imports required for the tests
// ---------------------------------------------------------------------------
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import java.io.*;
import java.util.*;
import java.util.zip.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// ---------------------------------------------------------------------------
// Test class for FileToBufferUtil
// ---------------------------------------------------------------------------
public class FileToBufferUtilTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will hold all test files.
        tempDir = new File(System.getProperty("java.io.tmpdir"),
                "FileToBufferUtilTest-" + System.nanoTime());
        assertTrue("Failed to create temporary directory", tempDir.mkdir());
    }

    @After
    public void tearDown() {
        deleteRecursively(tempDir);
    }

    // -----------------------------------------------------------------------
    // Helper utilities
    // -----------------------------------------------------------------------
    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Writes the given lines (each terminated by a platform‑independent '\n')
     * into the supplied file using the default charset.
     */
    private void writeLinesToFile(File file, String... lines) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
             BufferedWriter bw = new BufferedWriter(w)) {
            for (String line : lines) {
                bw.write(line);
                bw.write('\n');
            }
        }
    }

    /**
     * Creates a gzip file that contains the supplied lines.
     */
    private File createGzipFile(String name, String... lines) throws IOException {
        File gzFile = new File(tempDir, name);
        try (FileOutputStream fos = new FileOutputStream(gzFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gzos, "UTF-8");
             BufferedWriter bw = new BufferedWriter(osw)) {
            for (String line : lines) {
                bw.write(line);
                bw.write('\n');
            }
        }
        return gzFile;
    }

    /**
     * Creates a zip file that contains a single entry with the supplied name
     * and lines.  Additional entries can be added later by the caller.
     */
    private File createZipFile(String zipName, String entryName, String... lines) throws IOException {
        File zipFile = new File(tempDir, zipName);
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            for (String line : lines) {
                zos.write(line.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();
        }
        return zipFile;
    }

    /**
     * Adds an additional entry to an existing zip file.
     */
    private void addEntryToZip(File zipFile, String entryName, String... lines) throws IOException {
        // Java does not support appending to an existing ZipFile directly.
        // Therefore we create a new temporary zip that merges the old content
        // with the new entry, then replace the original file.
        File tempZip = new File(zipFile.getParentFile(),
                zipFile.getName() + ".tmp");

        try (ZipFile existing = new ZipFile(zipFile);
             FileOutputStream fos = new FileOutputStream(tempZip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // copy existing entries
            Enumeration<? extends ZipEntry> en = existing.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                zos.putNextEntry(new ZipEntry(e.getName()));
                try (InputStream is = existing.getInputStream(e)) {
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = is.read(buffer)) != -1) {
                        zos.write(buffer, 0, len);
                    }
                }
                zos.closeEntry();
            }

            // add the new entry
            ZipEntry newEntry = new ZipEntry(entryName);
            zos.putNextEntry(newEntry);
            for (String line : lines) {
                zos.write(line.getBytes("UTF-8"));
                zos.write('\n');
            }
            zos.closeEntry();
        }

        // replace original with the merged zip
        assertTrue("Failed to delete original zip", zipFile.delete());
        assertTrue("Failed to rename temp zip", tempZip.renameTo(zipFile));
    }

    // -----------------------------------------------------------------------
    // 1. regularReadIntoList – normal file
    // -----------------------------------------------------------------------
    @Test
    public void regularReadIntoList_readsAllLines() throws IOException {
        File f = new File(tempDir, "regular.txt");
        writeLinesToFile(f, "alpha", "beta", "gamma");

        List<String> out = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(f, out);

        assertThat(out, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void regularReadIntoList_emptyFile_returnsEmptyList() throws IOException {
        File empty = new File(tempDir, "empty.txt");
        assertTrue("Failed to create empty file", empty.createNewFile());

        List<String> out = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(empty, out);

        assertTrue("List should be empty for empty file", out.isEmpty());
    }

    @Test(expected = FileNotFoundException.class)
    public void regularReadIntoList_missingFile_throwsIOException() throws IOException {
        File missing = new File(tempDir, "does-not-exist.txt");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(missing, out);
    }

    // -----------------------------------------------------------------------
    // 2. gzFileReadIntoList – gzip compressed file
    // -----------------------------------------------------------------------
    @Test
    public void gzFileReadIntoList_readsAllLines() throws IOException {
        File gz = createGzipFile("sample.gz", "one", "two", "three");

        List<String> out = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gz, out);

        assertThat(out, contains("one", "two", "three"));
    }

    @Test
    public void gzFileReadIntoList_emptyGzip_returnsEmptyList() throws IOException {
        File gz = createGzipFile("empty.gz"); // no lines

        List<String> out = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gz, out);

        assertTrue(out.isEmpty());
    }

    // -----------------------------------------------------------------------
    // 3. zipFileReadIntoList – zip file (first entry only)
    // -----------------------------------------------------------------------
    @Test
    public void zipFileReadIntoList_readsFirstEntryOnly() throws IOException {
        // First entry contains "first", second entry contains "second"
        File zip = createZipFile("dual.zip", "first.txt", "first", "line");
        addEntryToZip(zip, "second.txt", "second", "line");

        List<String> out = new ArrayList<>();
        // The implementation reads only the first entry (entries.nextElement())
        FileToBufferUtil.zipFileReadIntoList(zip, out);

        assertThat(out, contains("first", "line"));
        // Ensure that data from the second entry is NOT present
        assertThat(out, not(hasItem("second")));
    }

    @Test
    public void zipFileReadIntoList_emptyEntry_returnsEmptyList() throws IOException {
        // Create a zip with an empty entry
        File zip = createZipFile("emptyEntry.zip", "empty.txt"); // no lines

        List<String> out = new ArrayList<>();
        FileToBufferUtil.zipFileReadIntoList(zip, out);

        assertTrue("List should be empty when entry has no content", out.isEmpty());
    }

    @Test(expected = NoSuchElementException.class)
    public void zipFileReadIntoList_emptyZip_throwsNoSuchElementException() throws IOException {
        // Create a zip file with no entries at all
        File zip = new File(tempDir, "noEntries.zip");
        try (FileOutputStream fos = new FileOutputStream(zip);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            // deliberately write nothing
        }

        List<String> out = new ArrayList<>();
        FileToBufferUtil.zipFileReadIntoList(zip, out);
    }

    // -----------------------------------------------------------------------
    // 4. readIntoList – dispatcher based on file extension
    // -----------------------------------------------------------------------
    @Test
    public void readIntoList_dispatchesToRegularRead() throws IOException {
        File f = new File(tempDir, "plain.txt");
        writeLinesToFile(f, "a", "b");

        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(f, out);

        assertThat(out, contains("a", "b"));
    }

    @Test
    public void readIntoList_dispatchesToGzRead() throws IOException {
        File gz = createGzipFile("data.gz", "x", "y");

        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(gz, out);

        assertThat(out, contains("x", "y"));
    }

    @Test
    public void readIntoList_dispatchesToZipRead() throws IOException {
        File zip = createZipFile("archive.zip", "log.txt", "zip", "content");

        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(zip, out);

        assertThat(out, contains("zip", "content"));
    }

    @Test(expected = IOException.class)
    public void readIntoList_nonExistingFile_throwsIOException() throws IOException {
        File missing = new File(tempDir, "missing.txt");
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(missing, out);
    }

    // -----------------------------------------------------------------------
    // 5. readInputStream – low‑level stream reader
    // -----------------------------------------------------------------------
    @Test
    public void readInputStream_readsAllLinesFromPlainInputStream() throws IOException {
        String data = "line1\nline2\nline3\n";
        InputStream is = new ByteArrayInputStream(data.getBytes("UTF-8"));

        List<String> out = new ArrayList<>();
        FileToBufferUtil.readInputStream(is, out);

        assertThat(out, contains("line1", "line2", "line3"));
    }

    @Test
    public void readInputStream_handlesEmptyStream() throws IOException {
        InputStream empty = new ByteArrayInputStream(new byte[0]);

        List<String> out = new ArrayList<>();
        FileToBufferUtil.readInputStream(empty, out);

        assertTrue(out.isEmpty());
    }
}
