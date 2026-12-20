package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class RenameUtil_areOnDifferentVolumes_Test {

    /**
     * Instance of the class under test – we spy on it to verify warnings.
     */
    private RenameUtil renameUtilSpy;

    /**
     * Mocked static utilities.
     */
    private MockedStatic<EnvUtil> envUtilMock;

    private MockedStatic<FileStoreUtil> fileStoreUtilMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real RenameUtil and spy on it so that we can verify addWarn calls.
        renameUtilSpy = spy(new RenameUtil());
        // Mock static methods used inside the method under test.
        envUtilMock = mockStatic(EnvUtil.class);
        fileStoreUtilMock = mockStatic(FileStoreUtil.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mocks to avoid leakage between tests.
        envUtilMock.close();
        fileStoreUtilMock.close();
    }

    private static Stream<Arguments> sameFileStoreProvider() throws IOException {
        // Create a temporary directory that will serve as the parent of the target.
        Path parentDir = Files.createTempDirectory("parentSameStore");
        File parent = parentDir.toFile();
        // src inside the same directory.
        Path srcPath = Files.createTempFile(parentDir, "src", ".txt");
        File src = srcPath.toFile();
        File target = new File(parent, "target.txt");
        return Stream.of(Arguments.of(src, target));
    }

    private static Stream<Arguments> differentFileStoreProvider() throws IOException {
        // Create a temporary directory that will serve as the parent of the target.
        Path parentDir = Files.createTempDirectory("parentDiffStore");
        File parent = parentDir.toFile();
        // src inside the same directory (the actual volume difference is mocked).
        Path srcPath = Files.createTempFile(parentDir, "src", ".txt");
        File src = srcPath.toFile();
        File target = new File(parent, "target.txt");
        return Stream.of(Arguments.of(src, target));
    }

    @Test
    void returnsFalseWhenJdkVersionIsLowerThan7() throws Exception {
        // EnvUtil reports that we are not on JDK7+
        envUtilMock.when(EnvUtil::isJDK7OrHigher).thenReturn(false);
        File src = new File("any");
        File target = new File("any");
        Boolean result = renameUtilSpy.areOnDifferentVolumes(src, target);
        assertEquals(Boolean.FALSE, result);
        // No warnings should be emitted.
        verify(renameUtilSpy, never()).addWarn(anyString());
    }

    @Test
    void returnsNullWhenParentOfTargetIsNull() throws Exception {
        envUtilMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
        // On Unix the root "/" has no parent; on Windows we use the first root.
        // e.g., "C:\" on Windows or "/" on Unix
        File root = File.listRoots()[0];
        // parent will be null
        File target = root;
        // src file must exist for the method to reach the parent‑null check.
        Path srcPath = Files.createTempFile("src", ".txt");
        File src = srcPath.toFile();
        Boolean result = renameUtilSpy.areOnDifferentVolumes(src, target);
        assertNull(result);
        verify(renameUtilSpy).addWarn(contains("Parent of target file"));
    }

    @Test
    void returnsNullWhenParentDoesNotExist() throws Exception {
        envUtilMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
        // Create a temporary directory and delete it so the parent does not exist.
        Path tempDir = Files.createTempDirectory("nonexistentParent");
        File parent = tempDir.toFile();
        // now the directory does not exist
        assertTrue(parent.delete());
        // parent directory is missing
        File target = new File(parent, "child.txt");
        // src file must exist.
        Path srcPath = Files.createTempFile("src", ".txt");
        File src = srcPath.toFile();
        Boolean result = renameUtilSpy.areOnDifferentVolumes(src, target);
        assertNull(result);
        verify(renameUtilSpy).addWarn(contains("does not exist"));
    }

    @Test
    void returnsFalseWhenOnSameFileStore() throws Exception {
        envUtilMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
        // Create a temporary directory that will serve as the parent of the target.
        Path parentDir = Files.createTempDirectory("parent");
        File parent = parentDir.toFile();
        // Create src file inside the same temporary directory.
        Path srcPath = Files.createTempFile(parentDir, "src", ".txt");
        File src = srcPath.toFile();
        File target = new File(parent, "target.txt");
        // Mock the static call to say they are on the same file store.
        fileStoreUtilMock.when(() -> FileStoreUtil.areOnSameFileStore(src, parent)).thenReturn(true);
        Boolean result = renameUtilSpy.areOnDifferentVolumes(src, target);
        assertEquals(Boolean.FALSE, result);
        verify(renameUtilSpy, never()).addWarn(anyString());
    }

    @Test
    void returnsTrueWhenOnDifferentFileStores() throws Exception {
        envUtilMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
        Path parentDir = Files.createTempDirectory("parent");
        File parent = parentDir.toFile();
        Path srcPath = Files.createTempFile(parentDir, "src", ".txt");
        File src = srcPath.toFile();
        File target = new File(parent, "target.txt");
        // Mock the static call to say they are on different file stores.
        fileStoreUtilMock.when(() -> FileStoreUtil.areOnSameFileStore(src, parent)).thenReturn(false);
        Boolean result = renameUtilSpy.areOnDifferentVolumes(src, target);
        assertEquals(Boolean.TRUE, result);
        verify(renameUtilSpy, never()).addWarn(anyString());
    }

    @Test
    void returnsNullWhenFileStoreUtilThrowsRolloverFailure() throws Exception {
        envUtilMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
        Path parentDir = Files.createTempDirectory("parentException");
        File parent = parentDir.toFile();
        Path srcPath = Files.createTempFile(parentDir, "src", ".txt");
        File src = srcPath.toFile();
        File target = new File(parent, "target.txt");
        // Simulate an exception from the static utility.
        fileStoreUtilMock.when(() -> FileStoreUtil.areOnSameFileStore(src, parent)).thenThrow(new RolloverFailure("simulated"));
        Boolean result = renameUtilSpy.areOnDifferentVolumes(src, target);
        assertNull(result);
        verify(renameUtilSpy).addWarn(eq("Error while checking file store equality"), any(RolloverFailure.class));
    }
}