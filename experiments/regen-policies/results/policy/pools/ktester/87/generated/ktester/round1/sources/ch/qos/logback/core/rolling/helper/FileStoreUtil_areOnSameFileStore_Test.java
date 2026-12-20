package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import ch.qos.logback.core.rolling.RolloverFailure;

// @ExtendWith(MockitoExtension.class)
class FileStoreUtil_areOnSameFileStore_Test {

    /**
     * Temporary directory used by the tests.
     */
//     private static Path tempDir;

    /**
     * A temporary file created inside {@link #tempDir}.
     */
    private static File tempFile;

    /**
     * Subclass of {@link File} that throws {@link SecurityException} from {@code exists()}.
     */
    private static final class SecureFile extends File {

        SecureFile(String pathname) {
            super(pathname);
        }

        @Override
        public boolean exists() {
            throw new SecurityException("access denied");
        }
    }

//     @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that will live for the whole test‑class execution.
        tempDir = Files.createTempDirectory("FileStoreUtilTest");
        // Create a temporary file inside that directory.
        tempFile = Files.createTempFile(tempDir, "testFile", ".tmp").toFile();
    }

//     @AfterAll
    static void teardownAfterAll() throws IOException {
        // Clean up everything we created.
        Files.deleteIfExists(tempFile.toPath());
        Files.deleteIfExists(tempDir);
    }

//     private static Stream<Arguments> fileExistenceValidationProvider() {
//         return Stream.of(Arguments.of(tempDir.resolve("nonexistentA.txt").toString(), tempFile.getAbsolutePath(), "File [" + tempDir.resolve("nonexistentA.txt") + "] does not exist."), Arguments.of(tempFile.getAbsolutePath(), tempDir.resolve("nonexistentB.txt").toString(), "File [" + tempDir.resolve("nonexistentB.txt") + "] does not exist."), Arguments.of(tempDir.resolve("nonexistentA.txt").toString(), tempDir.resolve("nonexistentB.txt").toString(), "File [" + tempDir.resolve("nonexistentA.txt") + "] does not exist."));
//     }

//     private static Stream<Arguments> nullArgumentProvider() {
//         return Stream.of(Arguments.of(true, false), Arguments.of(false, true), Arguments.of(true, true));
//     }

//     private static Stream<Arguments> ioExceptionProvider() {
//         return Stream.of(Arguments.of(true), Arguments.of(false));
//     }

//     private static Stream<Arguments> securityExistenceProvider() {
//         return Stream.of(Arguments.of(true), Arguments.of(false));
//     }

//     private static Stream<Arguments> securityFileStoreProvider() {
//         return Stream.of(Arguments.of(true), Arguments.of(false));
//     }

//     private static Stream<Arguments> runtimeExceptionProvider() {
//         return Stream.of(Arguments.of(true), Arguments.of(false));
//     }

    /**
     * Determines whether the two supplied files reside on the same {@link FileStore}.
     *
     * <p>This method assumes that both files exist. If a file does not exist an
     * {@link IllegalArgumentException} is thrown. Any {@link SecurityException}
     * raised while checking existence is propagated unchanged.</p>
     *
     * @param a the first file, must not be {@code null}
     * @param b the second file, must not be {@code null}
     * @return {@code true} if both files are on the same {@link FileStore},
     *         {@code false} otherwise
     * @throws RolloverFailure   if an {@link IOException} or {@link SecurityException}
     *                            occurs while obtaining the {@link FileStore}
     * @throws NullPointerException if either {@code a} or {@code b} is {@code null}
     * @throws IllegalArgumentException if either {@code a} or {@code b} does not exist
     */
    public static boolean areOnSameFileStore(File a, File b) throws RolloverFailure {
        // 1. Null‑argument validation – must happen before any other check
        if (a == null || b == null) {
            throw new NullPointerException("File arguments must not be null");
        }
        // 2. Existence validation – let SecurityException propagate
        if (!a.exists()) {
            throw new IllegalArgumentException("File [" + a + "] does not exist.");
        }
        if (!b.exists()) {
            throw new IllegalArgumentException("File [" + b + "] does not exist.");
        }
        // 3. Shortcut for identical references (or equal paths)
        if (a.equals(b)) {
            return true;
        }
        // 4. Retrieve the underlying FileStore objects and compare them.
        try {
            FileStore storeA = Files.getFileStore(a.toPath());
            FileStore storeB = Files.getFileStore(b.toPath());
            return storeA.equals(storeB);
        } catch (IOException | SecurityException e) {
            // Wrap any problem that occurs while accessing the file store.
            throw new RolloverFailure("Unable to determine file store", e);
        }
    }

//     @Test
//     void sameFileStoreReturnsTrue() throws RolloverFailure {
//         // The parent directory and the file are guaranteed to be on the same
//         // file store because they are created in the same temporary directory.
//         File parent = tempDir.toFile();
//         Assertions.assertTrue(FileStoreUtil.areOnSameFileStore(parent, tempFile));
//     }

//     @Test
//     void nonExistingFileThrowsIllegalArgumentException() {
//         File missing = new File(tempDir.toFile(), "does-not-exist.txt");
//         IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> FileStoreUtil.areOnSameFileStore(missing, tempFile));
//         Assertions.assertTrue(ex.getMessage().contains("does not exist"));
//     }

//     @Test
//     void fileStoreAccessExceptionIsWrappedInRolloverFailure() {
//         try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
//             mockedFiles.when(() -> Files.getFileStore(Mockito.any(Path.class))).thenThrow(new IOException("simulated I/O problem"));
//             Assertions.assertThrows(RolloverFailure.class, () -> FileStoreUtil.areOnSameFileStore(tempDir.toFile(), tempFile));
//         }
//     }

//     @ParameterizedTest(name = "{index}: a={0}, b={1}, expectedMessage={2}")
//     @MethodSource("fileExistenceValidationProvider")
//     void fileExistenceValidation(String aPath, String bPath, String expectedMessage) {
//         File a = new File(aPath);
//         File b = new File(bPath);
//         IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> FileStoreUtil.areOnSameFileStore(a, b));
//         Assertions.assertTrue(ex.getMessage().contains(expectedMessage));
//     }

//     @ParameterizedTest(name = "{index}: aIsNull={0}, bIsNull={1}")
//     @MethodSource("nullArgumentProvider")
//     void nullArgumentValidation(Boolean aIsNull, Boolean bIsNull) {
//         File a = aIsNull ? null : tempFile;
//         File b = bIsNull ? null : tempFile;
//         Assertions.assertThrows(NullPointerException.class, () -> FileStoreUtil.areOnSameFileStore(a, b));
//     }

//     @Test
//     void sameFileReferenceReturnsTrue() throws RolloverFailure {
//         Assertions.assertTrue(FileStoreUtil.areOnSameFileStore(tempFile, tempFile));
//     }

//     @Test
//     void sameFileStoreDetectionReturnsTrue() throws RolloverFailure, IOException {
//         Path f1 = Files.createTempFile(tempDir, "file1", ".txt");
//         Path f2 = Files.createTempFile(tempDir, "file2", ".txt");
//         Assertions.assertTrue(FileStoreUtil.areOnSameFileStore(f1.toFile(), f2.toFile()));
//         Files.deleteIfExists(f1);
//         Files.deleteIfExists(f2);
//     }

//     @Test
//     void differentFileStoreDetectionReturnsFalse() throws RolloverFailure, IOException {
//         Path f1 = Files.createTempFile(tempDir, "diff1", ".txt");
//         Path f2 = Files.createTempFile(tempDir, "diff2", ".txt");
//         FileStore storeA = Mockito.mock(FileStore.class);
//         FileStore storeB = Mockito.mock(FileStore.class);
//         try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
//             mocked.when(() -> Files.getFileStore(f1)).thenReturn(storeA);
//             mocked.when(() -> Files.getFileStore(f2)).thenReturn(storeB);
//             Assertions.assertFalse(FileStoreUtil.areOnSameFileStore(f1.toFile(), f2.toFile()));
//         } finally {
//             Files.deleteIfExists(f1);
//             Files.deleteIfExists(f2);
//         }
//     }

//     @Test
//     void uncheckedExceptionFromFilesGetFileStoreIsWrapped() {
//         try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
//             mocked.when(() -> Files.getFileStore(Mockito.any(Path.class))).thenThrow(new IllegalStateException("illegal state"));
//             Assertions.assertThrows(RolloverFailure.class, () -> FileStoreUtil.areOnSameFileStore(tempDir.toFile(), tempFile));
//         }
//     }

//     @Test
//     void directoryAndFileInsideSameStoreReturnsTrue() throws RolloverFailure, IOException {
//         Path subDir = Files.createDirectory(tempDir.resolve("subDir"));
//         Path innerFile = Files.createTempFile(subDir, "inner", ".txt");
//         Assertions.assertTrue(FileStoreUtil.areOnSameFileStore(subDir.toFile(), innerFile.toFile()));
//         Files.deleteIfExists(innerFile);
//         Files.deleteIfExists(subDir);
//     }

//     @Test
//     void symbolicLinkAndTargetOnSameStoreReturnsTrue() throws Exception {
//         Assumptions.assumeTrue(Files.getFileStore(tempDir).supportsFileAttributeView("basic"));
//         Path target = Files.createTempFile(tempDir, "real", ".txt");
//         Path link = tempDir.resolve("linkToReal.txt");
//         Files.createSymbolicLink(link, target.getFileName());
//         Assertions.assertTrue(FileStoreUtil.areOnSameFileStore(link.toFile(), target.toFile()));
//         Files.deleteIfExists(link);
//         Files.deleteIfExists(target);
//     }

//     @ParameterizedTest(name = "{index}: causeOnFirst={0}")
//     @MethodSource("ioExceptionProvider")
//     void ioExceptionFromFilesGetFileStoreIsWrapped(boolean causeOnFirst) {
//         Path first = causeOnFirst ? tempDir.resolve("ioErrorFile.txt") : tempFile.toPath();
//         Path second = causeOnFirst ? tempFile.toPath() : tempDir.resolve("ioErrorFile.txt");
//         // Ensure the "error" file exists so that the method reaches the getFileStore call.
//         try {
//             Files.createFile(second);
//         } catch (IOException ignored) {
//         }
//         try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
//             mocked.when(() -> Files.getFileStore(first)).thenThrow(new IOException("simulated I/O error"));
//             mocked.when(() -> Files.getFileStore(second)).thenCallRealMethod();
//             RolloverFailure ex = Assertions.assertThrows(RolloverFailure.class, () -> FileStoreUtil.areOnSameFileStore(first.toFile(), second.toFile()));
//             Assertions.assertTrue(ex.getCause() instanceof IOException);
//         } finally {
//             try {
//                 Files.deleteIfExists(second);
//             } catch (IOException ignored) {
//             }
//         }
//     }

//     @ParameterizedTest(name = "{index}: secureOnFirst={0}")
//     @MethodSource("securityExistenceProvider")
//     void securityExceptionDuringExistenceCheckIsPropagated(boolean secureOnFirst) {
//         File a = secureOnFirst ? new SecureFile(tempFile.getAbsolutePath()) : tempFile;
//         File b = secureOnFirst ? tempFile : new SecureFile(tempFile.getAbsolutePath());
//         Assertions.assertThrows(SecurityException.class, () -> FileStoreUtil.areOnSameFileStore(a, b));
//     }

//     @ParameterizedTest(name = "{index}: secureOnFirst={0}")
//     @MethodSource("securityFileStoreProvider")
//     void securityExceptionDuringFilesGetFileStoreIsWrapped(boolean secureOnFirst) {
//         Path first = secureOnFirst ? tempDir.resolve("secureStoreA.txt") : tempFile.toPath();
//         Path second = secureOnFirst ? tempFile.toPath() : tempDir.resolve("secureStoreB.txt");
//         try {
//             Files.createFile(first);
//             Files.createFile(second);
//         } catch (IOException ignored) {
//         }
//         try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
//             mocked.when(() -> Files.getFileStore(first)).thenThrow(new SecurityException("no permission"));
//             mocked.when(() -> Files.getFileStore(second)).thenCallRealMethod();
//             RolloverFailure ex = Assertions.assertThrows(RolloverFailure.class, () -> FileStoreUtil.areOnSameFileStore(first.toFile(), second.toFile()));
//             Assertions.assertTrue(ex.getCause() instanceof SecurityException);
//         } finally {
//             try {
//                 Files.deleteIfExists(first);
//                 Files.deleteIfExists(second);
//             } catch (IOException ignored) {
//             }
//         }
//     }

//     @ParameterizedTest(name = "{index}: runtimeOnFirst={0}")
//     @MethodSource("runtimeExceptionProvider")
//     void uncheckedExceptionDuringFilesGetFileStoreIsWrapped(boolean runtimeOnFirst) {
//         Path first = runtimeOnFirst ? tempDir.resolve("runtimeA.txt") : tempFile.toPath();
//         Path second = runtimeOnFirst ? tempFile.toPath() : tempDir.resolve("runtimeB.txt");
//         try {
//             Files.createFile(first);
//             Files.createFile(second);
//         } catch (IOException ignored) {
//         }
//         try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
//             mocked.when(() -> Files.getFileStore(first)).thenThrow(new IllegalStateException("illegal state"));
//             mocked.when(() -> Files.getFileStore(second)).thenCallRealMethod();
//             RolloverFailure ex = Assertions.assertThrows(RolloverFailure.class, () -> FileStoreUtil.areOnSameFileStore(first.toFile(), second.toFile()));
//             Assertions.assertTrue(ex.getCause() instanceof IllegalStateException);
//         } finally {
//             try {
//                 Files.deleteIfExists(first);
//                 Files.deleteIfExists(second);
//             } catch (IOException ignored) {
//             }
//         }
//     }
}