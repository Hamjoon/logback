package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.attribute.PosixFilePermission;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_readIntoList_Test {

    @TempDir
    Path // JUnit will create and clean up this directory
    temporaryFolder;

    @Test
    void testReadIntoListWithRegularFile() throws IOException {
        // GIVEN
        Path filePath = temporaryFolder.resolve("regular.txt");
        List<String> expected = Arrays.asList("first line", "second line", "third line");
        Files.write(filePath, expected, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        List<String> actual = new ArrayList<>();
        // WHEN
        FileToBufferUtil.readIntoList(filePath.toFile(), actual);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void testReadIntoListWithGzFile() throws IOException {
        // GIVEN
        Path gzPath = temporaryFolder.resolve("compressed.gz");
        List<String> expected = Arrays.asList("alpha", "beta", "gamma");
        // Write gzipped content
        try (OutputStream fos = Files.newOutputStream(gzPath);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            GZIPOutputStream gos = new GZIPOutputStream(bos);
            OutputStreamWriter osw = new OutputStreamWriter(gos);
            BufferedWriter writer = new BufferedWriter(osw)) {
            for (String line : expected) {
                writer.write(line);
                writer.newLine();
            }
        }
        List<String> actual = new ArrayList<>();
        // WHEN
        FileToBufferUtil.readIntoList(gzPath.toFile(), actual);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void testReadIntoListWithZipFile() throws IOException {
        // GIVEN
        Path zipPath = temporaryFolder.resolve("archive.zip");
        List<String> expected = Arrays.asList("one", "two", "three");
        // Create a zip containing a single entry "data.txt"
        try (FileOutputStream fos = new FileOutputStream(zipPath.toFile());
            ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry("data.txt");
            zos.putNextEntry(entry);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(zos));
            for (String line : expected) {
                writer.write(line);
                writer.newLine();
            }
            // important to flush before closing entry
            writer.flush();
            zos.closeEntry();
        }
        List<String> actual = new ArrayList<>();
        // WHEN
        FileToBufferUtil.readIntoList(zipPath.toFile(), actual);
        // THEN
        assertEquals(expected, actual);
    }

    @Test
    void testReadIntoListWithNonExistingFileThrowsIOException() {
        // GIVEN
        File missing = temporaryFolder.resolve("does-not-exist.txt").toFile();
        List<String> actual = new ArrayList<>();
        // WHEN / THEN
        assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(missing, actual));
    }

    @Test
    void testReadIntoListWithNullFileThrowsNullPointerException() {
        // GIVEN
        File nullFile = null;
        List<String> list = new ArrayList<>();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readIntoList(nullFile, list));
    }

    @Test
    void testReadIntoListWithNullListThrowsNullPointerException() {
        // GIVEN
        Path filePath = temporaryFolder.resolve("sample.txt");
        try {
            Files.write(filePath, Collections.singletonList("content"));
        } catch (IOException e) {
            fail("Unable to create sample file", e);
        }
        List<String> nullList = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readIntoList(filePath.toFile(), nullList));
    }

    @Test
    void testReadIntoListWithInvalidGzFileThrowsIOException() throws IOException {
        // GIVEN: a file ending with .gz but containing plain text (not a valid GZIP stream)
        Path invalidGz = temporaryFolder.resolve("invalid.gz");
        Files.write(invalidGz, Collections.singletonList("not a gzip stream"));
        List<String> actual = new ArrayList<>();
        // WHEN / THEN
        assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(invalidGz.toFile(), actual));
    }

    @Test
    void testReadIntoListWithInvalidZipFileThrowsIOException() throws IOException {
        // GIVEN: a file ending with .zip but containing plain text (not a valid ZIP archive)
        Path invalidZip = temporaryFolder.resolve("invalid.zip");
        Files.write(invalidZip, Collections.singletonList("not a zip archive"));
        List<String> actual = new ArrayList<>();
        // WHEN / THEN
        assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(invalidZip.toFile(), actual));
    }

    @Test
    void testReadIntoListWithUnreadableFileThrowsIOException() throws IOException {
        // GIVEN: a regular file whose read permission is removed (POSIX only)
        Path unreadable = temporaryFolder.resolve("unreadable.txt");
        Files.write(unreadable, Collections.singletonList("secret"));
        // Try to make the file unreadable; if the platform does not support POSIX permissions,
        // the test is skipped.
        try {
            Set<PosixFilePermission> perms = Files.getPosixFilePermissions(unreadable);
            perms.remove(PosixFilePermission.OWNER_READ);
            Files.setPosixFilePermissions(unreadable, perms);
        } catch (UnsupportedOperationException | IOException e) {
            Assumptions.assumeTrue(false, "POSIX file permissions not supported on this platform – skipping unreadable‑file test");
            return;
        }
        List<String> actual = new ArrayList<>();
        // WHEN / THEN
        assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(unreadable.toFile(), actual));
    }

    @Test
    void testReadIntoListWithDirectoryThrowsIOException() {
        // GIVEN: a directory (the temporary folder itself)
        File directory = temporaryFolder.toFile();
        List<String> actual = new ArrayList<>();
        // WHEN / THEN
        assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(directory, actual));
    }

    @Test
    void testReadIntoListWithImmutableListThrowsUnsupportedOperationException() throws IOException {
        // GIVEN: a regular text file
        Path filePath = temporaryFolder.resolve("sample.txt");
        List<String> lines = Arrays.asList("line1", "line2");
        Files.write(filePath, lines, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        // An immutable list (Collections.emptyList()) will reject add operations
        List<String> immutableList = Collections.emptyList();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> FileToBufferUtil.readIntoList(filePath.toFile(), immutableList));
    }
}
