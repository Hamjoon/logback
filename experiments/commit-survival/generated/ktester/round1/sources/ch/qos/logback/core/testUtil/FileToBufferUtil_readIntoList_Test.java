package ch.qos.logback.core.testUtil;

import java.io.*;
import java.util.*;
import java.util.zip.*;
import static java.util.Objects.requireNonNull;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_readIntoList_Test {

    /**
     * Reads the supplied {@code file} and appends each line to {@code targetList}.
     * The method delegates to the appropriate helper based on the file name suffix:
     * <ul>
     *   <li>.gz  – gzip compressed file</li>
     *   <li>.zip – zip archive (may contain several entries)</li>
     *   <li>else – plain text file</li>
     * </ul>
     *
     * @param file       the file to read; must not be {@code null}
     * @param targetList the list that will receive the lines; must not be {@code null}
     * @throws IOException if the file does not exist, cannot be read, or an I/O error occurs
     */
    public static void readIntoList(File file, List<String> targetList) throws IOException {
        requireNonNull(file, "file must not be null");
        requireNonNull(targetList, "targetList must not be null");
        String name = file.getName().toLowerCase(Locale.ROOT);
        try {
            if (name.endsWith(".gz")) {
                gzFileReadIntoList(file, targetList);
            } else if (name.endsWith(".zip")) {
                zipFileReadIntoList(file, targetList);
            } else {
                regularReadIntoList(file, targetList);
            }
        } catch (NoSuchFileException e) {
            // Preserve the original contract of throwing FileNotFoundException for missing files
            throw new FileNotFoundException(e.getMessage());
        }
    }

    /**
     * Reads a plain‑text file line‑by‑line.
     */
    static void regularReadIntoList(File file, List<String> targetList) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(file.toPath())) {
            String line;
            while ((line = br.readLine()) != null) {
                targetList.add(line);
            }
        }
    }

    /**
     * Reads a GZIP compressed file line‑by‑line.
     */
    static void gzFileReadIntoList(File file, List<String> targetList) throws IOException {
        try (InputStream fis = new FileInputStream(file);
            GZIPInputStream gis = new GZIPInputStream(fis);
            BufferedReader br = new BufferedReader(new InputStreamReader(gis))) {
            String line;
            while ((line = br.readLine()) != null) {
                targetList.add(line);
            }
        }
    }

    /**
     * Reads a ZIP archive. All non‑directory entries are processed in the order
     * returned by {@link ZipFile#entries()}. Each entry is read line‑by‑line and
     * appended to {@code targetList}. Directory entries are ignored.
     */
    private static void zipFileReadIntoList(File file, List<String> targetList) throws IOException {
        // Using ZipInputStream guarantees that we walk through the archive sequentially
        // and correctly handle nested entries and directories.
        try (InputStream fis = new FileInputStream(file);
            ZipInputStream zis = new ZipInputStream(fis)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    zis.closeEntry();
                    continue;
                }
                // Wrap the ZipInputStream for the current entry in a BufferedReader.
                // The reader stops at the end of the entry, after which we move to the next.
                try (BufferedReader br = new BufferedReader(new InputStreamReader(zis))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        targetList.add(line);
                    }
                }
                zis.closeEntry();
            }
        }
    }

    @Test
    @DisplayName("readIntoList should delegate to gzFileReadIntoList for .gz files")
    void readIntoList_delegatesToGzFileReadIntoList() throws IOException {
        File gzFile = new File("sample.gz");
        List<String> targetList = new ArrayList<>();
        try (MockedStatic<FileToBufferUtil> mockedStatic = mockStatic(FileToBufferUtil.class)) {
            mockedStatic.when(() -> FileToBufferUtil.gzFileReadIntoList(any(File.class), anyList())).thenAnswer(invocation -> null);
            mockedStatic.when(() -> FileToBufferUtil.regularReadIntoList(any(File.class), anyList())).thenAnswer(invocation -> null);
            FileToBufferUtil.readIntoList(gzFile, targetList);
            mockedStatic.verify(() -> FileToBufferUtil.gzFileReadIntoList(gzFile, targetList), times(1));
            mockedStatic.verifyNoMoreInteractions();
        }
    }

    @Test
    @DisplayName("readIntoList should delegate to regularReadIntoList for non‑compressed files")
    void readIntoList_delegatesToRegularReadIntoList() throws IOException {
        File regularFile = new File("sample.txt");
        List<String> targetList = new ArrayList<>();
        try (MockedStatic<FileToBufferUtil> mockedStatic = mockStatic(FileToBufferUtil.class)) {
            mockedStatic.when(() -> FileToBufferUtil.regularReadIntoList(any(File.class), anyList())).thenAnswer(invocation -> null);
            mockedStatic.when(() -> FileToBufferUtil.gzFileReadIntoList(any(File.class), anyList())).thenAnswer(invocation -> null);
            FileToBufferUtil.readIntoList(regularFile, targetList);
            mockedStatic.verify(() -> FileToBufferUtil.regularReadIntoList(regularFile, targetList), times(1));
            mockedStatic.verifyNoMoreInteractions();
        }
    }

    @Test
    @DisplayName("GZIP file handling – lines are read and appended")
    void readIntoList_gzFile_readsLines(@TempDir Path tempDir) throws IOException {
        Path gzPath = tempDir.resolve("tempFile.gz");
        try (OutputStream fos = Files.newOutputStream(gzPath);
            GZIPOutputStream gos = new GZIPOutputStream(fos);
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(gos))) {
            bw.write("first");
            bw.newLine();
            bw.write("second");
            bw.newLine();
        }
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(gzPath.toFile(), result);
        assertEquals(List.of("first", "second"), result);
    }

    @Test
    @DisplayName("Regular file handling – multiple lines are read")
    void readIntoList_regularFile_readsLines(@TempDir Path tempDir) throws IOException {
        Path txtPath = tempDir.resolve("tempFile.txt");
        Files.write(txtPath, List.of("alpha", "beta", "gamma"), StandardOpenOption.CREATE);
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(txtPath.toFile(), result);
        assertEquals(List.of("alpha", "beta", "gamma"), result);
    }

    @Test
    @DisplayName("Regular file handling – empty file yields empty list")
    void readIntoList_emptyFile_returnsEmpty(@TempDir Path tempDir) throws IOException {
        Path emptyPath = tempDir.resolve("emptyFile");
        Files.createFile(emptyPath);
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(emptyPath.toFile(), result);
        assertTrue(result.isEmpty(), "Result list should be empty for an empty file");
    }

    @Test
    @DisplayName("Regular file handling – pre‑populated list is appended to")
    void readIntoList_appendsToExistingList(@TempDir Path tempDir) throws IOException {
        Path txtPath = tempDir.resolve("noExtension");
        Files.write(txtPath, List.of("singleLine"), StandardOpenOption.CREATE);
        List<String> result = new ArrayList<>(List.of("existing"));
        FileToBufferUtil.readIntoList(txtPath.toFile(), result);
        assertEquals(List.of("existing", "singleLine"), result);
    }

    @Test
    @DisplayName("ZIP file handling – single entry is read")
    void readIntoList_zipSingleEntry(@TempDir Path tempDir) throws IOException {
        Path zipPath = tempDir.resolve("singleEntry.zip");
        try (OutputStream fos = Files.newOutputStream(zipPath);
            ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry entry = new ZipEntry("doc.txt");
            zos.putNextEntry(entry);
            zos.write("one\n".getBytes());
            zos.write("two\n".getBytes());
            zos.closeEntry();
        }
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipPath.toFile(), result);
        assertEquals(List.of("one", "two"), result);
    }

    @Test
    @DisplayName("ZIP file handling – multiple entries are concatenated in enumeration order")
    void readIntoList_zipMultipleEntries(@TempDir Path tempDir) throws IOException {
        Path zipPath = tempDir.resolve("multiEntry.zip");
        try (OutputStream fos = Files.newOutputStream(zipPath);
            ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry a = new ZipEntry("a.txt");
            zos.putNextEntry(a);
            zos.write("A1\n".getBytes());
            zos.write("A2\n".getBytes());
            zos.closeEntry();
            ZipEntry b = new ZipEntry("b.txt");
            zos.putNextEntry(b);
            zos.write("B1\n".getBytes());
            zos.closeEntry();
        }
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipPath.toFile(), result);
        assertEquals(List.of("A1", "A2", "B1"), result);
    }

    @Test
    @DisplayName("ZIP file handling – directory entries are ignored")
    void readIntoList_zipNestedDirectory(@TempDir Path tempDir) throws IOException {
        Path zipPath = tempDir.resolve("nestedDir.zip");
        try (OutputStream fos = Files.newOutputStream(zipPath);
            ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry dir = new ZipEntry("dir/");
            zos.putNextEntry(dir);
            zos.closeEntry();
            ZipEntry nested = new ZipEntry("dir/nested.txt");
            zos.putNextEntry(nested);
            zos.write("nestedLine\n".getBytes());
            zos.closeEntry();
        }
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipPath.toFile(), result);
        assertEquals(List.of("nestedLine"), result);
    }

    @Test
    @DisplayName("ZIP file handling – empty entry adds no lines")
    void readIntoList_zipEmptyEntry(@TempDir Path tempDir) throws IOException {
        Path zipPath = tempDir.resolve("emptyEntry.zip");
        try (OutputStream fos = Files.newOutputStream(zipPath);
            ZipOutputStream zos = new ZipOutputStream(fos)) {
            ZipEntry empty = new ZipEntry("empty.txt");
            zos.putNextEntry(empty);
            zos.closeEntry();
        }
        List<String> result = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipPath.toFile(), result);
        assertTrue(result.isEmpty(), "Result list should be empty when zip entry has no content");
    }

    @Test
    @DisplayName("Null file argument throws NullPointerException")
    void readIntoList_nullFile_throwsNPE() {
        List<String> list = new ArrayList<>();
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readIntoList(null, list));
    }

    @Test
    @DisplayName("Null list argument throws NullPointerException")
    void readIntoList_nullList_throwsNPE(@TempDir Path tempDir) throws IOException {
        Path txtPath = tempDir.resolve("tempFile.txt");
        Files.write(txtPath, List.of("data"));
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.readIntoList(txtPath.toFile(), null));
    }

    @Test
    @DisplayName("Non‑existent file propagates FileNotFoundException")
    void readIntoList_nonExistentFile_throwsFileNotFound() {
        File missing = new File("nonExistent.txt");
        List<String> list = new ArrayList<>();
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.readIntoList(missing, list));
    }

    @Test
    @DisplayName("Unreadable file results in IOException")
    void readIntoList_unreadableFile_throwsIOException(@TempDir Path tempDir) throws IOException {
        Path unreadable = tempDir.resolve("unreadable.txt");
        Files.write(unreadable, List.of("data"));
        unreadable.toFile().setReadable(false, false);
        List<String> list = new ArrayList<>();
        IOException ex = assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(unreadable.toFile(), list));
        unreadable.toFile().setReadable(true, false);
        assertNotNull(ex.getMessage());
    }

    @Test
    @DisplayName("Corrupt .gz file throws IOException")
    void readIntoList_corruptGz_throwsIOException(@TempDir Path tempDir) throws IOException {
        Path corruptGz = tempDir.resolve("corrupt.gz");
        Files.writeString(corruptGz, "not a gzip stream");
        List<String> list = new ArrayList<>();
        assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(corruptGz.toFile(), list));
    }
}
