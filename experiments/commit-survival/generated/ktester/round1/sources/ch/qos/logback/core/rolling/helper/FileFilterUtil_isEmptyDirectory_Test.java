package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Comparator;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_isEmptyDirectory_Test {

    /**
     * Temporary directory that will be created once for the whole test class
     */
    private static Path rootTempDir;

    /**
     * A temporary regular file (not a directory)
     */
    private static Path regularFile;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a root temporary folder that lives for the whole test run
        rootTempDir = Files.createTempDirectory("FileFilterUtilTestRoot");
        // Create a regular file inside that folder – it will be used to test the
        // “not a directory” branch.
        regularFile = Files.createTempFile(rootTempDir, "regular", ".txt");
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete everything we created under the root folder.
        Files.walk(rootTempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
    }

    /**
     * Provides a stream of arguments for {@link #testIsEmptyDirectory(String, String, String)}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>case identifier (matches the JSON “value” field)</li>
     *   <li>expected result as a string ("true", "false", or the exception class name)</li>
     *   <li>human‑readable description (used only for documentation)</li>
     * </ul>
     * The test method creates the required file system objects on‑the‑fly.
     */
    private static Stream<Arguments> provideIsEmptyDirectoryCases() {
        return Stream.of(Arguments.of("tempEmptyDir", "true", "Directory exists and contains no files or sub‑directories; should return true."), Arguments.of("tempNonEmptyDir", "false", "Directory exists and contains at least one regular file; should return false."), Arguments.of("tempDirWithSubDir", "false", "Directory exists and contains a sub‑directory (no regular files); list() is non‑empty, so false."), Arguments.of("tempUnreadableDir", "true", "Directory exists but is not readable (list() returns null); null is treated as empty, so true."), Arguments.of("tempFile", "IllegalArgumentException", "Provided File object points to a regular file, not a directory; must throw IllegalArgumentException."), Arguments.of("null", "NullPointerException", "Parameter is null; invoking dir.isDirectory() triggers NullPointerException."), Arguments.of("tempSymlinkToDir", "true", "Symbolic link that resolves to an empty directory; isDirectory() returns true and list() is empty, so true."), Arguments.of("tempDirWithHiddenFile", "false", "Directory contains a hidden file (e.g., \".hidden\"); hidden files are returned by list(), so false."), Arguments.of("nonExistentDir", "IllegalArgumentException", "File object points to a path that does not exist; dir.isDirectory() returns false, causing IllegalArgumentException."), Arguments.of("tempDirSecured", "SecurityException", "SecurityManager denies access to the directory path; invoking dir.isDirectory() throws SecurityException."), Arguments.of("tempDirReadDenied", "SecurityException", "Directory exists and is recognized as a directory, but SecurityManager denies read permission, causing dir.list() to throw SecurityException."));
    }

    @Test
    void shouldThrowExceptionWhenArgumentIsNotADirectory() {
        File notADir = regularFile.toFile();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> FileFilterUtil.isEmptyDirectory(notADir));
        assertTrue(ex.getMessage().contains(notADir.toString()));
    }

    @Test
    void shouldReturnTrueWhenDirectoryIsEmpty() throws IOException {
        // Create an empty sub‑directory under the root temporary folder.
        Path emptyDir = Files.createDirectory(rootTempDir.resolve("emptyDir"));
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir.toFile()));
    }

    @Test
    void shouldReturnFalseWhenDirectoryContainsFiles() throws IOException {
        // Create a sub‑directory and put a file inside it.
        Path nonEmptyDir = Files.createDirectory(rootTempDir.resolve("nonEmptyDir"));
        Files.createTempFile(nonEmptyDir, "some", ".txt");
        assertFalse(FileFilterUtil.isEmptyDirectory(nonEmptyDir.toFile()));
    }

    @Test
    void shouldReturnTrueWhenListReturnsNull() {
        // Mock a File object so that list() returns null (simulating an I/O error)
        File mockedDir = mock(File.class);
        when(mockedDir.isDirectory()).thenReturn(true);
        when(mockedDir.list()).thenReturn(null);
        assertTrue(FileFilterUtil.isEmptyDirectory(mockedDir));
        verify(mockedDir).isDirectory();
        verify(mockedDir).list();
    }

    @Test
    void shouldReturnTrueWhenListReturnsEmptyArray() {
        // Mock a File object where list() returns an empty array
        File mockedDir = mock(File.class);
        when(mockedDir.isDirectory()).thenReturn(true);
        when(mockedDir.list()).thenReturn(new String[0]);
        assertTrue(FileFilterUtil.isEmptyDirectory(mockedDir));
        verify(mockedDir).isDirectory();
        verify(mockedDir).list();
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideIsEmptyDirectoryCases")
    void testIsEmptyDirectory(String caseId, String expected, String description) throws IOException {
        File dirUnderTest;
        switch(caseId) {
            case "tempEmptyDir":
                dirUnderTest = Files.createDirectory(rootTempDir.resolve("tempEmptyDir")).toFile();
                break;
            case "tempNonEmptyDir":
                Path nonEmpty = Files.createDirectory(rootTempDir.resolve("tempNonEmptyDir"));
                Files.createTempFile(nonEmpty, "file", ".txt");
                dirUnderTest = nonEmpty.toFile();
                break;
            case "tempDirWithSubDir":
                Path withSub = Files.createDirectory(rootTempDir.resolve("tempDirWithSubDir"));
                Files.createDirectory(withSub.resolve("sub"));
                dirUnderTest = withSub.toFile();
                break;
            case "tempUnreadableDir":
                // Mocked File: list() returns null, isDirectory() true
                File mockedUnreadable = mock(File.class);
                when(mockedUnreadable.isDirectory()).thenReturn(true);
                when(mockedUnreadable.list()).thenReturn(null);
                dirUnderTest = mockedUnreadable;
                break;
            case "tempFile":
                // regular (non‑directory) file created in @BeforeAll
                dirUnderTest = regularFile.toFile();
                break;
            case "null":
                dirUnderTest = null;
                break;
            case "tempSymlinkToDir":
                // Create a real empty directory first
                Path target = Files.createDirectory(rootTempDir.resolve("symlinkTarget"));
                // Create a symlink pointing to the target
                Path symlink = rootTempDir.resolve("tempSymlinkToDir");
                try {
                    Files.createSymbolicLink(symlink, target);
                } catch (UnsupportedOperationException | IOException e) {
                    // If the platform does not support symlinks, skip the test.
                    assumeTrue(false, "Symbolic links not supported on this platform");
                }
                dirUnderTest = symlink.toFile();
                break;
            case "tempDirWithHiddenFile":
                Path hiddenDir = Files.createDirectory(rootTempDir.resolve("tempDirWithHiddenFile"));
                Files.createFile(hiddenDir.resolve(".hidden"));
                dirUnderTest = hiddenDir.toFile();
                break;
            case "nonExistentDir":
                // not created
                dirUnderTest = rootTempDir.resolve("nonExistentDir").toFile();
                break;
            case "tempDirSecured":
                // Mocked File where isDirectory() throws SecurityException
                File mockedSecured = mock(File.class);
                when(mockedSecured.isDirectory()).thenThrow(new SecurityException("Access denied"));
                dirUnderTest = mockedSecured;
                break;
            case "tempDirReadDenied":
                // Mocked File where isDirectory() succeeds but list() throws SecurityException
                File mockedReadDenied = mock(File.class);
                when(mockedReadDenied.isDirectory()).thenReturn(true);
                when(mockedReadDenied.list()).thenThrow(new SecurityException("Read denied"));
                dirUnderTest = mockedReadDenied;
                break;
            default:
                throw new IllegalArgumentException("Unknown caseId: " + caseId);
        }
        // -----------------------------------------------------------------
        // Execute the method under test and verify the expected outcome.
        // -----------------------------------------------------------------
        if ("true".equals(expected)) {
            assertTrue(FileFilterUtil.isEmptyDirectory(dirUnderTest), () -> "Expected true for case: " + caseId);
        } else if ("false".equals(expected)) {
            assertFalse(FileFilterUtil.isEmptyDirectory(dirUnderTest), () -> "Expected false for case: " + caseId);
        } else {
            // Expected an exception – map the string to the actual class.
            Class<? extends Throwable> expectedException;
            switch(expected) {
                case "IllegalArgumentException":
                    expectedException = IllegalArgumentException.class;
                    break;
                case "NullPointerException":
                    expectedException = NullPointerException.class;
                    break;
                case "SecurityException":
                    expectedException = SecurityException.class;
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported expected exception: " + expected);
            }
            Executable exec = () -> FileFilterUtil.isEmptyDirectory(dirUnderTest);
            Throwable thrown = assertThrows(expectedException, exec, () -> "Expected " + expectedException.getSimpleName() + " for case: " + caseId);
            // For IllegalArgumentException we also verify that the message contains the path,
            // mirroring the behaviour of the original test.
            if (thrown instanceof IllegalArgumentException && dirUnderTest != null) {
                assertTrue(thrown.getMessage().contains(dirUnderTest.toString()), "Exception message should contain the offending path");
            }
        }
    }
}
