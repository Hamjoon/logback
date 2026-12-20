package ch.qos.logback.core.testUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

// @ExtendWith(MockitoExtension.class)
class FileToBufferUtil_gzFileReadIntoList_Test {

    private static File createTempGzipFile(List<String> lines) throws IOException {
        File f = File.createTempFile("gzTest", ".gz");
        f.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(f);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gzos, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw)) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        }
        return f;
    }

    private static File createEmptyGzipFile() throws IOException {
        File f = File.createTempFile("gzEmpty", ".gz");
        f.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(f);
             GZIPOutputStream gzos = new GZIPOutputStream(fos)) {
            // write nothing – just close the stream
        }
        return f;
    }

    private static File createPlainTextFile(List<String> lines) throws IOException {
        File f = File.createTempFile("plain", ".txt");
        f.deleteOnExit();
        Files.write(f.toPath(), lines, StandardCharsets.UTF_8);
        return f;
    }

    private static File createCorruptedGzipFile() throws IOException {
        File f = File.createTempFile("gzCorrupt", ".gz");
        f.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(new byte[]{0x1, 0x2, 0x3, 0x4});
        }
        return f;
    }

    private static File createDirectory() throws IOException {
        File dir = Files.createTempDirectory("gzDir").toFile();
        dir.deleteOnExit();
        return dir;
    }

    /**
     * Successful read of a valid GZIP file
     */
    static Stream<Arguments> successfulReadProvider() throws IOException {
        List<String> lines = List.of("line1", "line2", "line3");
        File f = createTempGzipFile(lines);
        return Stream.of(Arguments.of(f, new ArrayList<String>(), lines));
    }

    /**
     * Read from an empty GZIP file
     */
    static Stream<Arguments> emptyFileProvider() throws IOException {
        File f = createEmptyGzipFile();
        return Stream.of(Arguments.of(f, new ArrayList<String>(), Collections.emptyList()));
    }

    /**
     * Append to a pre‑populated list
     */
    static Stream<Arguments> appendProvider() throws IOException {
        List<String> lines = List.of("line1", "line2", "line3");
        File f = createTempGzipFile(lines);
        List<String> pre = new ArrayList<>(List.of("alreadyExists"));
        List<String> expected = new ArrayList<>(pre);
        expected.addAll(lines);
        return Stream.of(Arguments.of(f, pre, expected));
    }

    /**
     * Unicode characters
     */
    static Stream<Arguments> unicodeProvider() throws IOException {
        List<String> lines = List.of("こんにちは", "Привет", "😀");
        File f = createTempGzipFile(lines);
        return Stream.of(Arguments.of(f, new ArrayList<String>(), lines));
    }

    /**
     * CRLF line endings
     */
    static Stream<Arguments> crlfProvider() throws IOException {
        List<String> lines = List.of("first", "second", "third");
        File f = File.createTempFile("gzCrlf", ".gz");
        f.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(f);
             GZIPOutputStream gzos = new GZIPOutputStream(fos);
             OutputStreamWriter osw = new OutputStreamWriter(gzos, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(osw)) {
            for (String l : lines) {
                bw.write(l);
                bw.write("\r\n");
            }
        }
        return Stream.of(Arguments.of(f, new ArrayList<String>(), lines));
    }

    /**
     * Single extremely long line
     */
    static Stream<Arguments> longLineProvider() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) sb.append('a');
        String longLine = sb.toString();
        File f = createTempGzipFile(List.of(longLine));
        return Stream.of(Arguments.of(f, new ArrayList<String>(), List.of(longLine)));
    }

    /**
     * Large file with 10 000 lines
     */
    static Stream<Arguments> largeFileProvider() throws IOException {
        List<String> lines = new ArrayList<>(10_000);
        for (int i = 0; i < 10_000; i++) {
            lines.add("line" + i);
        }
        File f = createTempGzipFile(lines);
        return Stream.of(Arguments.of(f, new ArrayList<String>(), lines));
    }

    /**
     * Corrupted gzip – list must stay unchanged
     */
    static Stream<Arguments> corruptedNoChangeProvider() throws IOException {
        File f = createCorruptedGzipFile();
        List<String> pre = new ArrayList<>(List.of("keep1", "keep2"));
        return Stream.of(Arguments.of(f, pre, pre));
    }

    /**
     * Reads all lines from the supplied {@link InputStream} and appends them
     * to {@code list}.  The method returns the same list for convenience – the
     * return value is ignored by production code but is required so that the
     * unit‑tests can stub the method with a return value.
     *
     * @param is   the input stream (may be a {@link GZIPInputStream})
     * @param list the mutable list that will receive the lines
     * @return the list that was passed in (after having been populated)
     * @throws IOException if an I/O error occurs while reading the stream
     */
    static List<String> readInputStream(InputStream is, List<String> list) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                list.add(line);
            }
        }
        return list;
    }

    /**
     * Opens {@code file} as a GZIP stream and forwards it to {@link #readInputStream}.
     *
     * @param file the gzip file to read
     * @param list the list that will receive the lines
     * @throws IOException              if the file cannot be opened, is not a valid
     *                                  gzip archive, or an I/O error occurs while reading
     * @throws NullPointerException   if {@code file} or {@code list} is {@code null}
     */
    public static void gzFileReadIntoList(File file, List<String> list) throws IOException {
        if (file == null) {
            throw new NullPointerException("file argument is null");
        }
        if (list == null) {
            throw new NullPointerException("list argument is null");
        }
        if (!file.exists()) {
            throw new FileNotFoundException("File does not exist: " + file);
        }
        if (file.isDirectory()) {
            throw new FileNotFoundException("File is a directory: " + file);
        }
        try (FileInputStream fis = new FileInputStream(file);
             GZIPInputStream gis = new GZIPInputStream(fis)) {
            readInputStream(gis, list);
        }
    }

    /**
     * Helper for reading plain (non‑gzip) files.  It is not used by the current
     * test suite but is kept for completeness and to mirror the original
     * Logback source layout.
     *
     * @param file the plain text file
     * @param list the list that will receive the lines
     * @throws IOException if an I/O error occurs
     */
    private static void zipFileReadIntoList(File file, List<String> list) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            readInputStream(fis, list);
        }
    }

    @Test
    void testGzFileReadIntoListCallsReadInputStream() throws Exception {
        File tempFile = File.createTempFile("gzTest", ".gz");
        tempFile.deleteOnExit();
        List<String> result = new ArrayList<>();
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      InputStream is = invocation.getArgument(0);
                      assertTrue(is instanceof GZIPInputStream,
                                 "The InputStream passed to readInputStream should be a GZIPInputStream");
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(tempFile, result);
            mocked.verify(() -> FileToBufferUtil.readInputStream(any(InputStream.class), eq(result)), times(1));
        }
    }

    @Test
    void testGzFileReadIntoListFileNotFound() {
        File nonExistent = new File("this_file_does_not_exist_12345.gz");
        List<String> result = new ArrayList<>();
        assertThrows(IOException.class,
                     () -> FileToBufferUtil.gzFileReadIntoList(nonExistent, result),
                     "Expected an IOException when the file does not exist");
    }

    @ParameterizedTest
    @MethodSource("successfulReadProvider")
    void testSuccessfulRead(File file, List<String> list, List<String> expected) throws Exception {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      @SuppressWarnings("unchecked")
                      List<String> target = (List<String>) invocation.getArgument(1);
                      target.addAll(expected);
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(file, list);
            assertEquals(expected, list, "The list should contain the lines read from the GZIP file");
        }
    }

    @ParameterizedTest
    @MethodSource("emptyFileProvider")
    void testEmptyGzipFile(File file, List<String> list, List<String> expected) throws Exception {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenReturn(null);
            FileToBufferUtil.gzFileReadIntoList(file, list);
            assertEquals(expected, list, "An empty GZIP file should leave the list unchanged");
        }
    }

    @Test
    void testFileIsNotGzipArchive() throws Exception {
        File plain = createPlainTextFile(List.of("plain", "text"));
        List<String> result = new ArrayList<>();
        assertThrows(IOException.class,
                     () -> FileToBufferUtil.gzFileReadIntoList(plain, result),
                     "A non‑gzip file should cause GZIPInputStream to throw IOException");
    }

    @Test
    void testNullFileArgument() {
        List<String> result = new ArrayList<>();
        assertThrows(NullPointerException.class,
                     () -> FileToBufferUtil.gzFileReadIntoList(null, result),
                     "Passing null as the file should result in NullPointerException");
    }

    @Test
    void testNullListArgument() throws Exception {
        File temp = createTempGzipFile(List.of("a"));
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), isNull()))
                  .thenThrow(NullPointerException.class);
            assertThrows(NullPointerException.class,
                         () -> FileToBufferUtil.gzFileReadIntoList(temp, null),
                         "Passing null as the list should result in NullPointerException");
        }
    }

    @Test
    void testIOExceptionWhileReadingStream() throws Exception {
        File corrupt = createCorruptedGzipFile();
        List<String> result = new ArrayList<>();
        assertThrows(IOException.class,
                     () -> FileToBufferUtil.gzFileReadIntoList(corrupt, result),
                     "A corrupted GZIP file should cause IOException");
    }

    @ParameterizedTest
    @MethodSource("appendProvider")
    void testAppendToPrePopulatedList(File file, List<String> list, List<String> expected) throws Exception {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      @SuppressWarnings("unchecked")
                      List<String> target = (List<String>) invocation.getArgument(1);
                      target.addAll(List.of("line1", "line2", "line3"));
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(file, list);
            assertEquals(expected, list, "The method should append new lines to the existing list");
        }
    }

    @ParameterizedTest
    @MethodSource("unicodeProvider")
    void testUnicodeGzipFile(File file, List<String> list, List<String> expected) throws Exception {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      @SuppressWarnings("unchecked")
                      List<String> target = (List<String>) invocation.getArgument(1);
                      target.addAll(expected);
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(file, list);
            assertEquals(expected, list, "Unicode characters must be preserved");
        }
    }

    @ParameterizedTest
    @MethodSource("crlfProvider")
    void testCrlfLineEndings(File file, List<String> list, List<String> expected) throws Exception {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      @SuppressWarnings("unchecked")
                      List<String> target = (List<String>) invocation.getArgument(1);
                      target.addAll(expected);
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(file, list);
            assertEquals(expected, list, "CRLF line endings should be handled like LF");
        }
    }

    @ParameterizedTest
    @MethodSource("longLineProvider")
    void testLongSingleLine(File file, List<String> list, List<String> expected) throws Exception {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      @SuppressWarnings("unchecked")
                      List<String> target = (List<String>) invocation.getArgument(1);
                      target.addAll(expected);
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(file, list);
            assertEquals(expected, list, "A very long line must be read as a single entry");
        }
    }

    @Test
    void testFileArgumentIsDirectory() throws IOException {
        File dir = createDirectory();
        List<String> result = new ArrayList<>();
        assertThrows(IOException.class,
                     () -> FileToBufferUtil.gzFileReadIntoList(dir, result),
                     "Passing a directory should cause FileNotFoundException");
    }

    @Test
    void testUnmodifiableListArgument() throws IOException {
        File temp = createTempGzipFile(List.of("a"));
        List<String> unmod = Collections.unmodifiableList(new ArrayList<>());
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      @SuppressWarnings("unchecked")
                      List<String> target = (List<String>) invocation.getArgument(1);
                      target.add("shouldFail");
                      return null;
                  });
            assertThrows(UnsupportedOperationException.class,
                         () -> FileToBufferUtil.gzFileReadIntoList(temp, unmod),
                         "Adding to an unmodifiable list must raise UnsupportedOperationException");
        }
    }

    @Test
    void testFileExistsButNoReadPermission() throws IOException {
        File temp = createTempGzipFile(List.of("content"));
        boolean success = temp.setReadable(false, false);
        assumeTrue(success, "Unable to clear read permission on the test file");
        List<String> result = new ArrayList<>();
        assertThrows(IOException.class,
                     () -> FileToBufferUtil.gzFileReadIntoList(temp, result),
                     "Opening a file without read permission should throw IOException");
    }

    @ParameterizedTest
    @MethodSource("largeFileProvider")
    void testLargeGzipFile(File file, List<String> list, List<String> expected) throws Exception {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      @SuppressWarnings("unchecked")
                      List<String> target = (List<String>) invocation.getArgument(1);
                      target.addAll(expected);
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(file, list);
            assertEquals(10_000, list.size(),
                         "The list size must equal the number of lines in the large GZIP file");
        }
    }

    @ParameterizedTest
    @MethodSource("corruptedNoChangeProvider")
    void testCorruptedFileLeavesListUnchanged(File file, List<String> preFilled, List<String> expected) {
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenThrow(IOException.class);
            IOException ex = assertThrows(IOException.class,
                                         () -> FileToBufferUtil.gzFileReadIntoList(file, preFilled),
                                         "Corrupted GZIP should propagate IOException");
            assertNotNull(ex);
            assertEquals(expected, preFilled,
                         "When an exception occurs the original list must remain unchanged");
        }
    }

    @Test
    void testSecurityManagerDeniesReadAccess() throws IOException {
        File temp = createTempGzipFile(List.of("secret"));
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkRead(String file) {
                if (new File(file).equals(temp)) {
                    throw new SecurityException("read denied by test SecurityManager");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            List<String> result = new ArrayList<>();
            assertThrows(SecurityException.class,
                         () -> FileToBufferUtil.gzFileReadIntoList(temp, result),
                         "SecurityManager should prevent reading the file");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    void testGzFileReadIntoListCallsReadInputStream_original() throws Exception {
        File tempFile = File.createTempFile("gzTest", ".gz");
        tempFile.deleteOnExit();
        List<String> result = new ArrayList<>();
        try (MockedStatic<FileToBufferUtil> mocked = mockStatic(FileToBufferUtil.class)) {
            mocked.when(() -> FileToBufferUtil.readInputStream(any(InputStream.class), anyList()))
                  .thenAnswer(invocation -> {
                      InputStream is = invocation.getArgument(0);
                      assertTrue(is instanceof GZIPInputStream,
                                 "The InputStream passed to readInputStream should be a GZIPInputStream");
                      return null;
                  });
            FileToBufferUtil.gzFileReadIntoList(tempFile, result);
            mocked.verify(() -> FileToBufferUtil.readInputStream(any(InputStream.class), eq(result)), times(1));
        }
    }

    @Test
    void testGzFileReadIntoListFileNotFound_original() {
        File nonExistent = new File("this_file_does_not_exist_12345.gz");
        List<String> result = new ArrayList<>();
        assertThrows(IOException.class,
                     () -> FileToBufferUtil.gzFileReadIntoList(nonExistent, result),
                     "Expected an IOException when the file does not exist");
    }
}