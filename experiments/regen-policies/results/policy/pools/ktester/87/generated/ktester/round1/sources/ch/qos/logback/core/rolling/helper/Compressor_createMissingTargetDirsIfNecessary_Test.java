package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.util.FileUtil;

@ExtendWith(MockitoExtension.class)
class Compressor_createMissingTargetDirsIfNecessary_Test {

    /**
     * The compressor under test – spied to verify calls to {@code addError}.
     */
    private Compressor compressorSpy;

    /**
     * A dummy {@code CompressionMode} – the actual value is irrelevant for this test.
     */
    @Mock
    private CompressionMode compressionModeMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Compressor and then spy on it.
        Compressor realCompressor = new Compressor(compressionModeMock);
        compressorSpy = spy(realCompressor);
    }

    /**
     * Supplies the {@link File} instances for the success parameterized test.
     */
    private static Stream<Arguments> successFileProvider() {
        return Stream.of(// existing directory hierarchy
        Arguments.of(new File("/tmp/existingDir/subdir/file.txt")), // missing hierarchy that can be created
        Arguments.of(new File("/tmp/nonexistentDir/subdir/file.txt")), // file with no parent (current working directory)
        Arguments.of(new File("fileInCurrentDir.txt")));
    }

    @Test
    void whenParentDirectoriesCreatedSuccessfully_thenNoErrorIsAdded() {
        // GIVEN
        File targetFile = new File("some/dir/target.txt");
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
            // WHEN
            compressorSpy.createMissingTargetDirsIfNecessary(targetFile);
            // THEN
            // Verify that addError was never called.
            verify(compressorSpy, never()).addError(anyString());
        }
    }

    @Test
    void whenParentDirectoriesCreationFails_thenErrorIsAdded() {
        // GIVEN
        File targetFile = new File("/root/protectedDir/subdir/file.txt");
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(false);
            // WHEN
            compressorSpy.createMissingTargetDirsIfNecessary(targetFile);
            // THEN
            // Capture the error message passed to addError.
            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            verify(compressorSpy, times(1)).addError(captor.capture());
            String errorMessage = captor.getValue();
            assertNotNull(errorMessage, "Error message should not be null");
            assertTrue(errorMessage.contains("Failed to create parent directories for ["), "Error message should contain the expected prefix");
            assertTrue(errorMessage.contains(targetFile.getAbsolutePath()), "Error message should contain the absolute path of the file");
            assertTrue(errorMessage.endsWith("]"), "Error message should end with a closing bracket");
        }
    }

    @Test
    void whenFileArgumentIsNull_thenNullPointerExceptionIsThrown() {
        // The implementation does not guard against null, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> compressorSpy.createMissingTargetDirsIfNecessary(null), "Passing a null File should result in NullPointerException");
    }
}