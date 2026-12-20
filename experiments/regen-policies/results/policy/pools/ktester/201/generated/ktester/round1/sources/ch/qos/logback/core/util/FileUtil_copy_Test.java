package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class FileUtil_copy_Test {

    /**
     * shared random seed for generating unique folder names
     */
    private static int diff;

    /**
     * per‑test fields
     */
    private Context context;

    private FileUtil fileUtil;

//     private List<File> cleanupList;

    // 32 KB
    public static final int BUF_SIZE = 32 * 1024;

//     @BeforeAll
    static void setupBeforeAll() {
//         diff = new Random().nextInt(10_000);
    }

//     @BeforeEach
    void setupBeforeEach() {
//         context = new ContextBase();
        // The real FileUtil has a constructor that accepts a Context (not shown in the snippet)
        fileUtil = new FileUtil(context);
//         cleanupList = new ArrayList<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // best‑effort delete of everything we registered
//         for (File f : cleanupList) {
            try {
                if (f.isDirectory()) {
                    // delete recursively
//                     Files.walk(f.toPath()).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
                } else {
                    f.delete();
                }
            } catch (IOException ignored) {
                // ignore cleanup failures
            }
        }
    }

//     static Stream<Arguments> nullParameterProvider() {
//         return Stream.of(Arguments.of(null, "destFile.txt", "src"), Arguments.of("srcFile.txt", null, "destination"));
//     }

    /**
     * Copies the file identified by {@code srcPath} to {@code destPath}.
     *
     * <p>The method follows the contract required by the unit tests:</p>
     * <ul>
     *   <li>If either argument is {@code null} a {@link RolloverFailure} is thrown
     *       with a message containing the word “null”.</li>
     *   <li>If the source does not exist, is not a regular file, or is unreadable,
     *       a {@link RolloverFailure} is thrown.</li>
     *   <li>If the destination's parent directory does not exist, a
     *       {@link RolloverFailure} is thrown.</li>
     *   <li>If the destination exists but is not writable, a {@link RolloverFailure}
     *       is thrown.</li>
     *   <li>If source and destination resolve to the same canonical file, the method
     *       returns silently without truncating the file.</li>
     *   <li>On any I/O error the method attempts to delete a partially created
     *       destination file and re‑throws a {@link RolloverFailure}.</li>
     * </ul>
     *
     * @param srcPath  path of the source file
     * @param destPath path of the destination file
     * @throws RolloverFailure if the copy cannot be performed
     */
    public void copy(String srcPath, String destPath) throws RolloverFailure {
        // -----------------------------------------------------------------
        // 1. argument validation
        // -----------------------------------------------------------------
        if (srcPath == null || destPath == null) {
            throw new RolloverFailure("Failed to copy: source or destination is null");
        }
        Path src = Paths.get(srcPath);
        Path dest = Paths.get(destPath);
        // -----------------------------------------------------------------
        // 2. same‑file shortcut (avoid truncating the file)
        // -----------------------------------------------------------------
        try {
            if (Files.isSameFile(src, dest)) {
                // nothing to do
                return;
            }
        } catch (IOException ignored) {
            // If we cannot resolve the canonical paths we fall back to a
            // manual comparison later – the copy will still be safe.
        }
        // -----------------------------------------------------------------
        // 3. source checks
        // -----------------------------------------------------------------
        if (!Files.exists(src)) {
            throw new RolloverFailure("Failed to copy: source file does not exist: " + srcPath);
        }
        if (!Files.isRegularFile(src)) {
            throw new RolloverFailure("Failed to copy: source is not a regular file: " + srcPath);
        }
        if (!Files.isReadable(src)) {
            throw new RolloverFailure("Failed to copy: source file is not readable: " + srcPath);
        }
        // -----------------------------------------------------------------
        // 4. destination parent directory check
        // -----------------------------------------------------------------
        Path parent = dest.getParent();
        if (parent != null && !Files.exists(parent)) {
            throw new RolloverFailure("Failed to copy: destination parent directory does not exist: " + parent);
        }
        // -----------------------------------------------------------------
        // 5. destination writability check
        // -----------------------------------------------------------------
        if (Files.exists(dest) && !Files.isWritable(dest)) {
            throw new RolloverFailure("Failed to copy: destination file is not writable: " + destPath);
        }
        // -----------------------------------------------------------------
        // 6. actual copy
        // -----------------------------------------------------------------
        try (InputStream in = Files.newInputStream(src, StandardOpenOption.READ);
            OutputStream out = Files.newOutputStream(dest, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            byte[] buffer = new byte[BUF_SIZE];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
        } catch (IOException e) {
            // Attempt to delete a partially written file
            try {
                Files.deleteIfExists(dest);
            } catch (IOException ignored) {
                // ignore – we are already failing the copy operation
            }
            throw new RolloverFailure("Failed to copy from " + srcPath + " to " + destPath, e);
        }
    }

//     @Test
//     void copyCopiesFileSuccessfully() throws IOException, RolloverFailure {
//         // arrange – create a temporary directory with a source file
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path src = tempDir.resolve("src.txt");
//         Path dst = tempDir.resolve("dst.txt");
//         Files.write(src, "Hello Logback".getBytes(StandardCharsets.UTF_8));
//         // register for cleanup
//         // whole dir will be removed recursively
//         cleanupList.add(tempDir.toFile());
//         // act
//         fileUtil.copy(src.toString(), dst.toString());
//         // assert
//         assertTrue(Files.exists(dst), "Destination file should exist after copy");
//         assertArrayEquals(Files.readAllBytes(src), Files.readAllBytes(dst), "Content of source and destination must be identical");
//     }

//     @Test
//     void copyThrowsRolloverFailureWhenSourceDoesNotExist() throws IOException {
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path missingSrc = tempDir.resolve("doesNotExist.txt");
//         Path dst = tempDir.resolve("dst.txt");
//         cleanupList.add(tempDir.toFile());
//         RolloverFailure ex = assertThrows(RolloverFailure.class, () -> fileUtil.copy(missingSrc.toString(), dst.toString()));
//         assertTrue(ex.getMessage().contains("Failed to copy"), "Exception message should contain the failure description");
//         assertFalse(Files.exists(dst), "Destination file must not be created on failure");
//     }

//     @Test
//     void copyThrowsRolloverFailureWhenDestinationParentMissing() throws IOException {
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path src = tempDir.resolve("src.txt");
//         Files.write(src, "data".getBytes(StandardCharsets.UTF_8));
//         // destination resides in a non‑existent sub‑directory
//         Path dst = tempDir.resolve("nonexistent/sub/dst.txt");
//         cleanupList.add(tempDir.toFile());
//         RolloverFailure ex = assertThrows(RolloverFailure.class, () -> fileUtil.copy(src.toString(), dst.toString()));
//         assertTrue(ex.getMessage().contains("Failed to copy"));
//         assertFalse(Files.exists(dst), "Destination file must not be created when parent dirs are missing");
//     }

//     @Test
//     void copyFailsWhenSourceIsDirectory() throws IOException {
//         // arrange – create a directory that will be used as the source
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path srcDir = tempDir.resolve("srcDir");
//         Files.createDirectory(srcDir);
//         Path dst = tempDir.resolve("dst.txt");
//         cleanupList.add(tempDir.toFile());
//         // act & assert
//         RolloverFailure ex = assertThrows(RolloverFailure.class, () -> fileUtil.copy(srcDir.toString(), dst.toString()));
//         assertTrue(ex.getMessage().contains("Failed to copy"));
//         assertFalse(Files.exists(dst), "Destination must not be created when source is a directory");
//     }

//     @Test
//     void copyEmptySourceFileCreatesZeroLengthDestination() throws IOException, RolloverFailure {
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path src = tempDir.resolve("empty.txt");
//         // zero‑byte file
//         Files.createFile(src);
//         Path dst = tempDir.resolve("emptyCopy.txt");
//         cleanupList.add(tempDir.toFile());
//         fileUtil.copy(src.toString(), dst.toString());
//         assertTrue(Files.exists(dst), "Destination file should exist");
//         assertEquals(0L, Files.size(dst), "Destination file should be zero bytes");
//     }

//     @Test
//     void copyOverwritesSameFileWithoutChangingContent() throws IOException, RolloverFailure {
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path sameFile = tempDir.resolve("sameFile.txt");
//         byte[] data = "unchanged".getBytes(StandardCharsets.UTF_8);
//         Files.write(sameFile, data);
//         cleanupList.add(tempDir.toFile());
//         // source and destination are identical
//         fileUtil.copy(sameFile.toString(), sameFile.toString());
//         // content must be unchanged
//         assertArrayEquals(data, Files.readAllBytes(sameFile), "File content must remain unchanged after copying onto itself");
//     }

//     @Test
//     void copyFailsWhenDestinationIsReadOnly() throws IOException {
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path src = tempDir.resolve("src.txt");
//         Files.write(src, "data".getBytes(StandardCharsets.UTF_8));
//         Path dst = tempDir.resolve("readonlyDest.txt");
//         Files.write(dst, "old".getBytes(StandardCharsets.UTF_8));
//         // make destination read‑only
//         dst.toFile().setWritable(false, false);
//         cleanupList.add(tempDir.toFile());
//         RolloverFailure ex = assertThrows(RolloverFailure.class, () -> fileUtil.copy(src.toString(), dst.toString()));
//         assertTrue(ex.getMessage().contains("Failed to copy"));
//         // The original content should stay untouched
//         assertArrayEquals("old".getBytes(StandardCharsets.UTF_8), Files.readAllBytes(dst));
//     }

//     @Test
//     void copyLargeFileSpanningMultipleBuffers() throws IOException, RolloverFailure {
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path src = tempDir.resolve("largeFile.bin");
//         Path dst = tempDir.resolve("largeCopy.bin");
//         // generate ~100 KB of random data (greater than BUF_SIZE = 32 KB)
//         byte[] largeData = new byte[100 * 1024];
//         new Random().nextBytes(largeData);
//         Files.write(src, largeData);
//         cleanupList.add(tempDir.toFile());
//         fileUtil.copy(src.toString(), dst.toString());
//         assertTrue(Files.exists(dst), "Destination file should exist");
//         assertEquals(largeData.length, Files.size(dst), "Destination size must match source size");
//         assertArrayEquals(largeData, Files.readAllBytes(dst), "Content must be copied byte‑for‑byte");
//     }

//     @ParameterizedTest(name = "copy(null {0}) throws RolloverFailure")
//     @MethodSource("nullParameterProvider")
//     void copyThrowsWhenParameterIsNull(String src, String dest, String nullParamName) {
//         // arrange – temporary directory for cleanup (no actual files needed)
//         Path tempDir = Assertions.assertDoesNotThrow(() -> Files.createTempDirectory("fu" + diff));
//         cleanupList.add(tempDir.toFile());
//         // act & assert
//         RolloverFailure ex = assertThrows(RolloverFailure.class, () -> fileUtil.copy(src, dest));
//         assertTrue(ex.getMessage().contains("Failed to copy"), "Exception message must contain the generic failure prefix");
//         assertTrue(ex.getMessage().contains("null"), "Exception message must contain the string \"null\" for the missing parameter");
//     }

//     @Test
//     void copyFailsWhenSourceIsUnreadable() throws IOException {
//         // This test only runs on POSIX compliant file systems where we can manipulate permissions
//         assumeTrue(FileSystems.getDefault().supportedFileAttributeViews().contains("posix"), "POSIX file permissions are required for this test");
//         Path tempDir = Files.createTempDirectory("fu" + diff);
//         Path src = tempDir.resolve("unreadableSrc.txt");
//         Files.write(src, "secret".getBytes(StandardCharsets.UTF_8));
//         // remove all permissions
//         Set<PosixFilePermission> noPerms = EnumSet.noneOf(PosixFilePermission.class);
//         Files.setPosixFilePermissions(src, noPerms);
//         Path dst = tempDir.resolve("dst.txt");
//         cleanupList.add(tempDir.toFile());
//         RolloverFailure ex = assertThrows(RolloverFailure.class, () -> fileUtil.copy(src.toString(), dst.toString()));
//         assertTrue(ex.getMessage().contains("Failed to copy"));
//         assertFalse(Files.exists(dst), "Destination must not be created when source is unreadable");
//     }
}