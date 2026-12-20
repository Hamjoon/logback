package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenameUtil_createMissingTargetDirsIfNecessary_Test {

    private RenameUtil renameUtil;

    private MockedStatic<FileUtil> fileUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        renameUtil = new RenameUtil();
        fileUtilMock = mockStatic(FileUtil.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests
        fileUtilMock.close();
    }

    /**
     * Parameter source for successful executions.
     *
     * <p>Two situations are covered:
     * <ul>
     *   <li>Parent directory already exists.</li>
     *   <li>Parent directory hierarchy does not exist and must be created.</li>
     * </ul>
     */
//     private static Stream<Arguments> successCases() {
//         return // Existing parent directory
//         Stream.// Existing parent directory
//         of(// Non‑existing parent hierarchy
//         Arguments.of(new File("tempDir/existingParent/file.log")), Arguments.of(new File("tempDir/nonExistingParent/subdir/file.log")));
//     }

    @Test
    void createMissingTargetDirsIfNecessary_success() throws Exception {
        // GIVEN: a target file whose parent directories can be created
        File targetFile = new File("tempDir/existingParent/file.log");
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
        // WHEN / THEN: method should complete without throwing any exception
        assertDoesNotThrow(() -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
    }

    @Test
    void createMissingTargetDirsIfNecessary_failure_throwsRolloverFailure() {
        // GIVEN
        File targetFile = new File("/nonexistent/dir/file.log");
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(false);
        // WHEN
        RolloverFailure thrown = assertThrows(RolloverFailure.class, () -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
        // THEN
        assertTrue(thrown.getMessage().contains(targetFile.getAbsolutePath()), "Exception message should contain the absolute path of the target file");
    }

    @Test
    void createMissingTargetDirsIfNecessary_failure_parentCreationFails() {
        // GIVEN: a location where directory creation is not possible (e.g., permission issue)
        File targetFile = new File("/root/forbiddenDir/file.log");
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(false);
        // WHEN: the method is invoked
        RolloverFailure thrown = assertThrows(RolloverFailure.class, () -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
        // THEN: the exception message must contain the absolute path of the target file
        assertTrue(thrown.getMessage().contains(targetFile.getAbsolutePath()), "Exception message should contain the absolute path of the target file");
    }

    @Test
    void createMissingTargetDirsIfNecessary_failure_nullArgument() {
        // GIVEN: a null File reference; we make the static mock throw NPE to mimic real behaviour
        fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(null)).thenThrow(new NullPointerException("File argument is null"));
        // WHEN / THEN: a NullPointerException is expected
        assertThrows(NullPointerException.class, () -> renameUtil.createMissingTargetDirsIfNecessary(null));
    }
}