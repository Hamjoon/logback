import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.File;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Compressor_createMissingTargetDirsIfNecessary_Test {

//     private Compressor compressor;

    // not used by the method under test
//     private CompressionMode compressionMode;

    class BadFile extends File {

        BadFile(String pathname) {
            super(pathname);
        }

        @Override
        public String getAbsolutePath() {
            throw new SecurityException("access denied");
        }
    }

    /**
     * A {@link File} subclass that throws a {@link SecurityException}
     * when {@code getAbsolutePath()} is called.
     */
//     class BadFile extends File {

        BadFile(String pathname) {
            super(pathname);
        }

        @Override
        public String getAbsolutePath() {
            throw new SecurityException("access denied");
        }
    }

//     class BadFile extends File {

        BadFile(String pathname) {
            super(pathname);
        }

        @Override
        public String getAbsolutePath() {
            throw new SecurityException("access denied");
        }
    }

    /**
     * A {@link File} subclass that throws a {@link SecurityException}
     *  when {@code getAbsolutePath()} is called.
     */
    @BeforeEach
    void setupBeforeEach() {
        // A mock CompressionMode is sufficient – the method under test does not use it.
//         compressionMode = mock(CompressionMode.class);
        // Spy the compressor so we can verify calls to addError()
//         compressor = spy(new Compressor(compressionMode));
    }

//     @Test
//     void testCreateMissingTargetDirsIfNecessary_success() {
//         // GIVEN
//         File targetFile = new File("some/nonexistent/dir/file.txt");
//         try (MockedStatic<FileUtil> fileUtilMock = Mockito.mockStatic(FileUtil.class)) {
//             // Simulate successful creation of parent directories
//             fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
//             // WHEN
//             compressor.createMissingTargetDirsIfNecessary(targetFile);
//             // THEN
//             // No error should be logged
//             verify(compressor, never()).addError(anyString());
//         }
//     }

//     @Test
//     void testCreateMissingTargetDirsIfNecessary_failure() {
//         // GIVEN
//         File targetFile = new File("some/other/nonexistent/dir/file.txt");
//         try (MockedStatic<FileUtil> fileUtilMock = Mockito.mockStatic(FileUtil.class)) {
//             // Simulate failure to create parent directories
//             fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(false);
//             // WHEN
//             compressor.createMissingTargetDirsIfNecessary(targetFile);
//             // THEN
//             // An error should be logged containing the absolute path of the file
//             verify(compressor, times(1)).addError(argThat(msg -> (msg != null) && msg.contains(targetFile.getAbsolutePath())));
//         }
//     }

    /* -------------------------------------------------------------
    Successful creation of missing parent directories
    -------------------------------------------------------------
     */
//     @Test
//     void whenFileUtilReturnsTrue_noErrorLogged() {
//         File target = new File("/tmp/existing/parent/file.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
//             compressor.createMissingTargetDirsIfNecessary(target);
//             // verify that addError was never called
//             verify(compressor, never()).addError(anyString());
//         }
//     }

//     @Test
//     void whenFileIsRoot_noErrorLogged() {
//         File target = new File("/rootFile.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
//             compressor.createMissingTargetDirsIfNecessary(target);
//             verify(compressor, never()).addError(anyString());
//         }
//     }

//     @Test
//     void whenRelativePathAndFileUtilSucceeds_noErrorLogged() {
//         File target = new File("relative/path/to/file.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
//             compressor.createMissingTargetDirsIfNecessary(target);
//             verify(compressor, never()).addError(anyString());
//         }
//     }

    /* -------------------------------------------------------------
    Failure to create missing parent directories
    -------------------------------------------------------------
     */
//     @Test
//     void whenFileUtilReturnsFalse_errorIsLogged() {
//         File target = new File("/tmp/uncreatable/parent/file.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(false);
//             compressor.createMissingTargetDirsIfNecessary(target);
//             verify(compressor, times(1)).addError(argThat(msg -> (msg != null) && msg.contains(target.getAbsolutePath())));
//         }
//     }

//     @Test
//     void whenParentIsExistingFile_errorIsLogged() {
//         File target = new File("/tmp/existingFile/child.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(false);
//             compressor.createMissingTargetDirsIfNecessary(target);
//             verify(compressor, times(1)).addError(argThat(msg -> (msg != null) && msg.contains(target.getAbsolutePath())));
//         }
//     }

    /* -------------------------------------------------------------
    Null argument – should throw NPE
    -------------------------------------------------------------
     */
//     @Test
//     void whenFileIsNull_NullPointerExceptionIsThrown() {
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             // Return false so that the code reaches addError and triggers NPE
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(isNull())).thenReturn(false);
//             assertThrows(NullPointerException.class, () -> compressor.createMissingTargetDirsIfNecessary(null));
//         }
//     }

    /* -------------------------------------------------------------
    Exceptions thrown by FileUtil – they must propagate
    -------------------------------------------------------------
     */
//     @Test
//     void whenFileUtilThrowsSecurityException_itPropagates() {
//         File target = new File("/tmp/secure/secret.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenThrow(new SecurityException("no permission"));
//             SecurityException ex = assertThrows(SecurityException.class, () -> compressor.createMissingTargetDirsIfNecessary(target));
//             assertEquals("no permission", ex.getMessage());
//             // addError must not be invoked because the exception occurs earlier
//             verify(compressor, never()).addError(anyString());
//         }
//     }

//     @Test
//     void whenFileUtilThrowsIllegalArgumentException_itPropagates() {
//         File target = new File("/invalid<>path/file.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenThrow(new IllegalArgumentException("bad path"));
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> compressor.createMissingTargetDirsIfNecessary(target));
//             assertEquals("bad path", ex.getMessage());
//             verify(compressor, never()).addError(anyString());
//         }
//     }

//     @Test
//     void whenFileUtilThrowsRuntimeException_itPropagates() {
//         File target = new File("/tmp/runtime/exception.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenThrow(new RuntimeException("boom"));
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> compressor.createMissingTargetDirsIfNecessary(target));
//             assertEquals("boom", ex.getMessage());
//             verify(compressor, never()).addError(anyString());
//         }
//     }

    /* -------------------------------------------------------------
    SecurityException from file.getAbsolutePath after failure
    -------------------------------------------------------------
     */
//     @Test
//     void whenGetAbsolutePathThrowsSecurityException_itPropagates() {
//         // Subclass File to override getAbsolutePath()
//         class BadFile extends File {
// 
//             BadFile(String pathname) {
//                 super(pathname);
//             }
// 
//             @Override
//             public String getAbsolutePath() {
//                 throw new SecurityException("access denied");
//             }
//         }
//         File target = new BadFile("/secure/parent/file.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             // forces the call to getAbsolutePath()
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(false);
//             SecurityException ex = assertThrows(SecurityException.class, () -> compressor.createMissingTargetDirsIfNecessary(target));
//             assertEquals("access denied", ex.getMessage());
//             // addError is never reached because getAbsolutePath already threw
//             verify(compressor, never()).addError(anyString());
//         }
//     }

    /* -------------------------------------------------------------
    addError itself throws – should propagate
    -------------------------------------------------------------
     */
//     @Test
//     void whenAddErrorThrowsRuntimeException_itPropagates() {
//         File target = new File("/tmp/uncreatable/parent/file.txt");
//         try (MockedStatic<FileUtil> fileUtil = Mockito.mockStatic(FileUtil.class)) {
//             fileUtil.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(false);
//             // Force addError to throw
//             doThrow(new RuntimeException("logging failure")).when(compressor).addError(anyString());
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> compressor.createMissingTargetDirsIfNecessary(target));
//             assertEquals("logging failure", ex.getMessage());
//         }
//     }
}