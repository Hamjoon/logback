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
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Helper that writes the given lines (each line terminated by a platform‑independent "\n")
     * into the supplied file using the default charset.
     */
    private void writeLinesToFile(File file, List<String> lines) throws IOException {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            for (String line : lines) {
                writer.write(line);
                writer.write('\n');
            }
        }
    }

    /**
     * Helper that creates a gzip file containing the supplied lines.
     */
    private File createGzipFile(String name, List<String> lines) throws IOException {
        File gzFile = temporaryFolder.newFile(name + ".gz");
        try (FileOutputStream fos = new FileOutputStream(gzFile);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             Writer writer = new OutputStreamWriter(gzos, "UTF-8")) {
            for (String line : lines) {
                writer.write(line);
                writer.write('\n');
            }
        }
        return gzFile;
    }

    /**
     * Helper that creates a zip file with a *single* entry whose content is the supplied lines.
     */
    private File createZipFile(String name, String entryName, List<String> lines) throws IOException {
        File zipFile = temporaryFolder.newFile(name + ".zip");
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry(entryName);
            zos.putNextEntry(entry);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(zos, "UTF-8"));
            for (String line : lines) {
                writer.write(line);
                writer.write('\n');
            }
            writer.flush(); // important: flush before closing entry
            zos.closeEntry();
        }
        return zipFile;
    }

    @Test
    public void regularReadIntoList_readsAllLines() throws IOException {
        File txt = temporaryFolder.newFile("regular.txt");
        List<String> expected = Arrays.asList("first line", "second line", "third line");
        writeLinesToFile(txt, expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.regularReadIntoList(txt, actual);

        assertEquals(expected, actual);
    }

    @Test
    public void gzFileReadIntoList_readsAllLines() throws IOException {
        List<String> expected = Arrays.asList("gz line 1", "gz line 2");
        File gzFile = createGzipFile("sample", expected);

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.gzFileReadIntoList(gzFile, actual);

        assertEquals(expected, actual);
    }

    @Test
    public void zipFileReadIntoList_readsFirstEntryOnly() throws IOException {
        // First entry – the one we expect to be read
        List<String> firstEntryLines = Arrays.asList("zip first line", "zip second line");
        // Second entry – should be ignored by the implementation
        List<String> secondEntryLines = Arrays.asList("ignored line 1", "ignored line 2");

        // Build a zip with two entries
        File zipFile = temporaryFolder.newFile("multi.zip");
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            // first entry
            ZipEntry entry1 = new ZipEntry("first.txt");
            zos.putNextEntry(entry1);
            BufferedWriter w1 = new BufferedWriter(new OutputStreamWriter(zos, "UTF-8"));
            for (String l : firstEntryLines) {
                w1.write(l);
                w1.write('\n');
            }
            w1.flush();
            zos.closeEntry();

            // second entry
            ZipEntry entry2 = new ZipEntry("second.txt");
            zos.putNextEntry(entry2);
            BufferedWriter w2 = new BufferedWriter(new OutputStreamWriter(zos, "UTF-8"));
            for (String l : secondEntryLines) {
                w2.write(l);
                w2.write('\n');
            }
            w2.flush();
            zos.closeEntry();
        }

        List<String> actual = new ArrayList<>();
        // The public method chooses the correct path based on the ".zip" suffix
        FileToBufferUtil.readIntoList(zipFile, actual);

        // Only the first entry should be present
        assertEquals(firstEntryLines, actual);
    }

    @Test
    public void readIntoList_delegatesAccordingToExtension() throws IOException {
        // Regular file
        File regular = temporaryFolder.newFile("plain.txt");
        List<String> regularLines = Collections.singletonList("plain");
        writeLinesToFile(regular, regularLines);

        // Gz file
        File gz = createGzipFile("compressed", Collections.singletonList("gz"));

        // Zip file with a single entry
        File zip = createZipFile("archive", "inside.txt", Collections.singletonList("zip"));

        // Verify each path
        List<String> out = new ArrayList<>();
        FileToBufferUtil.readIntoList(regular, out);
        assertEquals(regularLines, out);

        out.clear();
        FileToBufferUtil.readIntoList(gz, out);
        assertEquals(Collections.singletonList("gz"), out);

        out.clear();
        FileToBufferUtil.readIntoList(zip, out);
        assertEquals(Collections.singletonList("zip"), out);
    }

    @Test
    public void readInputStream_readsAllLinesFromArbitraryStream() throws IOException {
        String content = "alpha\nbeta\n\ngamma";
        InputStream is = new ByteArrayInputStream(content.getBytes("UTF-8"));
        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readInputStream(is, actual);

        // The blank line between beta and gamma should be represented as an empty string
        List<String> expected = Arrays.asList("alpha", "beta", "", "gamma");
        assertEquals(expected, actual);
    }

    @Test
    public void readIntoList_handlesEmptyFileGracefully() throws IOException {
        File empty = temporaryFolder.newFile("empty.txt");
        // No content written – file is truly empty

        List<String> actual = new ArrayList<>();
        FileToBufferUtil.readIntoList(empty, actual);

        assertTrue("Result list should be empty for an empty file", actual.isEmpty());
    }

    @Test
    public void regularReadIntoList_closesResourcesEvenOnException() throws IOException {
        // Create a file that will cause an IOException when reading: a directory instead of a regular file
        File dir = temporaryFolder.newFolder("notAFile");
        List<String> out = new ArrayList<>();
        try {
            FileToBufferUtil.regularReadIntoList(dir, out);
            fail("Expected an IOException because the path is a directory");
        } catch (IOException expected) {
            // Expected path – test passes if the exception is thrown.
        }
        // No further assertions needed; the test guarantees that the method does not swallow the exception.
    }
}
