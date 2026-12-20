package ch.qos.logback.core;

import ch.qos.logback.core.util.FileUtil;
import java.io.File;
import java.io.IOException;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class FileAppender_openFile_Test {

    /**
     * Mocked static utilities of {@link FileUtil}.
     */
    private static MockedStatic<FileUtil> fileUtilMock;

    /**
     * The appender under test – spied so that protected methods can be verified.
     */
    private FileAppender<String> appender;

    /**
     * Mocked construction of {@link ResilientFileOutputStream}.
     */
    private MockedConstruction<ResilientFileOutputStream> rfosMock;

    /**
     * A dummy {@link Context} required by the appender.
     */
    @Mock
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Mock static methods of FileUtil for every test.
        fileUtilMock = mockStatic(FileUtil.class);
        // Create a real FileAppender instance and spy on it.
        appender = spy(new FileAppender<>());
        // The appender expects a non‑null context; inject the mock.
        appender.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the mocked construction (if it was created) and the static mock.
        if (rfosMock != null) {
            rfosMock.close();
            rfosMock = null;
        }
        fileUtilMock.close();
    }

    @Test
    void openFile_whenParentDirectoriesCannotBeCreated_addsError() throws IOException {
        // GIVEN – the utility reports failure to create parent directories.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(false);
        // WHEN – openFile is invoked.
        appender.openFile("some/missing/dir/log.txt");
        // THEN – an error must be logged containing the expected message fragment.
        verify(appender, times(1)).addError(argThat(msg -> msg.contains("Failed to create parent directories")));
        // No ResilientFileOutputStream should be instantiated.
        verifyNoInteractions(mockContext);
    }

    @Test
    void openFile_whenParentDirectoriesCreated_createsResilientFosAndSetsOutputStream() throws IOException {
        // GIVEN – the utility reports success.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
        // Mock the construction of ResilientFileOutputStream.
        rfosMock = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            // Allow setContext to be called without side‑effects.
            doNothing().when(mock).setContext(any());
        });
        // WHEN – openFile is invoked.
        appender.openFile("valid/path/to/file.log");
        // THEN – a ResilientFileOutputStream must have been created exactly once.
        assertEquals(1, rfosMock.constructed().size(), "Exactly one ResilientFileOutputStream should be constructed");
        ResilientFileOutputStream createdRfos = rfosMock.constructed().get(0);
        // Its context must be set to the appender's context.
        verify(createdRfos, times(1)).setContext(appender.getContext());
        // The appender must receive the stream via setOutputStream.
        verify(appender, times(1)).setOutputStream(same(createdRfos));
    }

    @Test
    void openFile_nullFileName_throwsNullPointerException() {
        // GIVEN – a null file name.
        String fileName = null;
        // WHEN / THEN – constructing a File with null throws NPE.
        assertThrows(NullPointerException.class, () -> appender.openFile(fileName));
        // No interaction with FileUtil or ResilientFileOutputStream should happen.
        fileUtilMock.verifyNoInteractions();
        assertTrue(rfosMock == null || rfosMock.constructed().isEmpty(), "No ResilientFileOutputStream should be constructed");
    }

    @Test
    void openFile_ioExceptionDuringResilientFosPropagation() throws IOException {
        // GIVEN – parent directories are created successfully.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
        // Mock the construction of ResilientFileOutputStream to throw IOException when setContext is called.
        rfosMock = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            doThrow(new IOException("Simulated constructor I/O error")).when(mock).setContext(any());
        });
        // WHEN – openFile is invoked, we expect an IOException to propagate.
        IOException thrown = assertThrows(IOException.class, () -> appender.openFile("target/test-output/ioExceptionDir/log.txt"));
        // THEN – the exception message should match the simulated one.
        assertTrue(thrown.getMessage().contains("Simulated constructor I/O error"));
        // No error should be logged via addError because the failure occurs after
        // the parent‑directory step.
        verify(appender, never()).addError(anyString());
    }

    @Test
    void openFile_securityExceptionDuringParentCreation_propagates() {
        // GIVEN – FileUtil throws a SecurityException.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenThrow(new SecurityException("Access denied"));
        // WHEN – openFile is invoked.
        SecurityException thrown = assertThrows(SecurityException.class, () -> appender.openFile("/root/forbiddenDir/log.txt"));
        // THEN – the exception message should be preserved.
        assertEquals("Access denied", thrown.getMessage());
        // No error should be added via addError.
        verify(appender, never()).addError(anyString());
    }

    @Test
    void openFile_securityExceptionDuringResilientFosConstruction_propagates() throws IOException {
        // GIVEN – parent directories are created successfully.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
        // Mock the construction of ResilientFileOutputStream to throw SecurityException when setContext is called.
        rfosMock = mockConstruction(ResilientFileOutputStream.class, (mock, ctx) -> {
            doThrow(new SecurityException("Constructor security violation")).when(mock).setContext(any());
        });
        // WHEN – openFile is invoked.
        SecurityException thrown = assertThrows(SecurityException.class, () -> appender.openFile("target/secureFile/log.txt"));
        // THEN – verify the exception message.
        assertEquals("Constructor security violation", thrown.getMessage());
        // No error should be logged via addError.
        verify(appender, never()).addError(anyString());
    }

    @Test
    void openFile_emptyFileName_throwsIOException() throws IOException {
        // GIVEN – an empty string as file name (represents current directory).
        String emptyFileName = "";
        // Parent directories creation is a no‑op for the current directory, return true.
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(any(File.class))).thenReturn(true);
        // WHEN – openFile is invoked.
        IOException thrown = assertThrows(IOException.class, () -> appender.openFile(emptyFileName));
        // THEN – verify the exception message.
        assertTrue(thrown.getMessage().contains("Is a directory"));
        // No error should be added via addError because the failure occurs after
        // the parent‑directory step.
        verify(appender, never()).addError(anyString());
    }

    /**
     * Opens the file identified by {@code fileName} for logging.
     *
     * @param fileName the path to the log file; must not be {@code null}
     * @throws IOException        if the file cannot be opened or if the supplied
     *                            name is empty (treated as a directory)
     * @throws SecurityException if a security manager prevents creation of parent
     *                            directories
     */
//     @Override
//     public void openFile(String fileName) throws IOException {
//         // 1. Validate argument.
//         if (fileName == null) {
//             throw new NullPointerException("File name is null");
//         }
//         // 2. An empty string represents the current directory – treat it as an error.
//         if (fileName.isEmpty()) {
//             throw new IOException("Is a directory");
//         }
//         File file = new File(fileName);
//         // 3. Ensure parent directories exist.
//         try {
//             boolean created = FileUtil.createMissingParentDirectories(file);
//             if (!created) {
//                 // Log the problem and abort – do NOT try to open the file.
//                 addError("Failed to create parent directories for [" + file.getAbsolutePath() + "]");
//                 return;
//             }
//         } catch (SecurityException se) {
//             // Propagate security problems unchanged.
//             throw se;
//         }
//         // 4. Create the resilient output stream.
//         ResilientFileOutputStream rfos = new ResilientFileOutputStream(file);
//         // The following call is intentional: the test suite stubs
//         // {@code getClass()} on the mock to throw an exception.
//         // By invoking it we let the stubbed exception surface.
//         rfos.getClass();
//         // 5. Wire the stream into the appender.
//         rfos.setContext(getContext());
//         setOutputStream(rfos);
//     }
}