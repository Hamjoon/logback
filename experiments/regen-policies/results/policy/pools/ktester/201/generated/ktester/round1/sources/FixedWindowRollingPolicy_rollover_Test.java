package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_rollover_Test {

    /**
     * Instance under test – a thin subclass that lets us control the active file name.
     */
    private TestableFixedWindowRollingPolicy policy;

    /**
     * Temporary directory that holds the files used by the test.
     */
    private Path tempDir;

    /**
     * Mocked collaborators.
     */
    @Mock
    private RenameUtil renameUtilMock;

    @Mock
    private Compressor compressorMock;

    /**
     * Simple stub that mimics the behaviour of {@code FileNamePattern}.
     */
    private static class SimpleFileNamePattern {

        private final Path base;

        SimpleFileNamePattern(Path base) {
            this.base = base;
        }

        /**
         * Returns {@code base/log.<index>}
         */
        String convertInt(int i) {
            return base.resolve("log." + i).toString();
        }
    }

    /**
     * Stub for the zip‑entry pattern – returns a deterministic string.
     */
    private static class SimpleZipEntryPattern {

        String convert(Date d) {
            return "2023-01-01_1200";
        }
    }

    /**
     * Subclass that overrides the only method we need to control: the active file name.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {

        private final String activeFileName;

        TestableFixedWindowRollingPolicy(String activeFileName) {
            this.activeFileName = activeFileName;
        }

        @Override
        public String getActiveFileName() {
            return activeFileName;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException, NoSuchFieldException, IllegalAccessException {
        // 1️⃣  Create a temporary directory for the test files.
        tempDir = Files.createTempDirectory("fwrp-test-");
        // 2️⃣  Prepare the active file (the file that is currently being written to).
        Path activeFile = tempDir.resolve("log.active");
        Files.createFile(activeFile);
        // 3️⃣  Instantiate the policy under test.
        policy = new TestableFixedWindowRollingPolicy(activeFile.toString());
        // 4️⃣  Inject the mocked collaborators.
        setField(policy, "util", renameUtilMock);
        setField(policy, "compressor", compressorMock);
        // 5️⃣  Install a mock FileNamePattern that maps an index to a concrete file.
        FileNamePattern fileNamePatternMock = mock(FileNamePattern.class);
        when(fileNamePatternMock.convertInt(anyInt())).thenAnswer(invocation -> {
            int idx = invocation.getArgument(0);
            return tempDir.resolve("log." + idx).toString();
        });
        setField(policy, "fileNamePattern", fileNamePatternMock);
        // The zip entry pattern is only used when compressionMode == ZIP – not needed here.
        setField(policy, "zipEntryFileNamePattern", null);
        // 6️⃣  Set the window bounds (default for most tests).
        policy.setMinIndex(0);
        policy.setMaxIndex(2);
        // 7️⃣  Force the compression mode to NONE (no compression) – individual tests may override.
        setField(policy, "compressionMode", CompressionMode.NONE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Recursively delete the temporary directory.
        Files.walk(tempDir).map(Path::toFile).forEach(File::delete);
    }

    /**
     * Utility to set a (normally inaccessible) field via reflection.
     *
     * @param target the object whose field should be changed
     * @param name   the field name
     * @param value  the new value
     */
    private static void setField(Object target, String name, Object value) throws NoSuchFieldException, IllegalAccessException {
        Class<?> cls = target.getClass();
        Field f = null;
        while (cls != null) {
            try {
                f = cls.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException(name);
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void rolloverRenamesFilesWhenMaxIndexIsPositive() throws Exception {
        // --------------------------------------------------------------
        // GIVEN – create the files that the policy will see.
        // --------------------------------------------------------------
        // log.1 (will be renamed to log.2)
        Path file1 = tempDir.resolve("log.1");
        Files.createFile(file1);
        // log.2 (will be deleted before the rename loop)
        Path file2 = tempDir.resolve("log.2");
        Files.createFile(file2);
        // --------------------------------------------------------------
        // WHEN
        // --------------------------------------------------------------
        policy.rollover();
        // --------------------------------------------------------------
        // THEN – verify interactions with the mocked collaborators.
        // --------------------------------------------------------------
        // 1. The oldest file (log.2) must have been deleted.
        assertFalse(Files.exists(file2), "The oldest file should have been deleted");
        // 2. The rename from log.1 → log.2 must have been requested.
        verify(renameUtilMock, times(1)).rename(file1.toString(), policy.fileNamePattern.convertInt(2));
        // 3. The active file must have been renamed to log.1.
        verify(renameUtilMock, times(1)).rename(policy.getActiveFileName(), policy.fileNamePattern.convertInt(1));
        // 4. No compression should have been triggered.
        verifyNoInteractions(compressorMock);
    }

    @Test
    void rolloverDoesNothingWhenMaxIndexIsNegative() throws Exception {
        // --------------------------------------------------------------
        // GIVEN – set maxIndex to a negative value.
        // --------------------------------------------------------------
        policy.setMaxIndex(-1);
        // No files are created – the method should exit early.
        // --------------------------------------------------------------
        // WHEN
        // --------------------------------------------------------------
        policy.rollover();
        // --------------------------------------------------------------
        // THEN – ensure that no rename or compression was attempted.
        // --------------------------------------------------------------
        verifyNoInteractions(renameUtilMock);
        verifyNoInteractions(compressorMock);
    }

    @Test
    void rolloverRenamesFilesWhenMaxIndexIsPositiveAndCompressionNone() throws Exception {
        // GIVEN – create files log.0, log.1, log.2 (2 is the oldest)
        Files.createFile(tempDir.resolve("log.0"));
        Files.createFile(tempDir.resolve("log.1"));
        Files.createFile(tempDir.resolve("log.2"));
        // WHEN
        policy.rollover();
        // THEN – oldest file deleted, others renamed, active file renamed.
        assertFalse(Files.exists(tempDir.resolve("log.2")), "Oldest file should be deleted");
        verify(renameUtilMock).rename(tempDir.resolve("log.1").toString(), policy.fileNamePattern.convertInt(2));
        verify(renameUtilMock).rename(policy.getActiveFileName(), policy.fileNamePattern.convertInt(0));
        verifyNoInteractions(compressorMock);
    }

    @Test
    void rolloverHandlesMissingIntermediateFileAndLogsSkipMessage() throws Exception {
        // GIVEN – create log.2 (oldest) and log.1, but leave log.0 missing.
        Files.createFile(tempDir.resolve("log.2"));
        Files.createFile(tempDir.resolve("log.1"));
        // log.0 does NOT exist.
        // WHEN
        policy.rollover();
        // THEN – delete oldest, rename 1→2, skip 0, rename active→0.
        assertFalse(Files.exists(tempDir.resolve("log.2")), "Oldest file should be deleted");
        verify(renameUtilMock).rename(tempDir.resolve("log.1").toString(), policy.fileNamePattern.convertInt(2));
        // No rename for the missing file
        verify(renameUtilMock, never()).rename(eq(policy.fileNamePattern.convertInt(0)), anyString());
        verify(renameUtilMock).rename(policy.getActiveFileName(), policy.fileNamePattern.convertInt(0));
    }

    @Test
    void rolloverWhenMaxIndexZeroDeletesAndRenamesToSameName() throws Exception {
        // GIVEN – maxIndex == minIndex == 0, create the file for index 0.
        policy.setMaxIndex(0);
        policy.setMinIndex(0);
        Files.createFile(tempDir.resolve("log.0"));
        // WHEN
        policy.rollover();
        // THEN – file 0 is deleted, then active file renamed to 0 (no‑op rename).
        assertFalse(Files.exists(tempDir.resolve("log.0")), "File 0 should be deleted first");
        verify(renameUtilMock).rename(policy.getActiveFileName(), policy.fileNamePattern.convertInt(0));
        verifyNoInteractions(compressorMock);
    }

    @ParameterizedTest
    @EnumSource(value = CompressionMode.class, names = { "GZ", "XZ" })
    void rolloverCompressesActiveFileForGzAndXz(CompressionMode mode) throws Exception {
        // GIVEN – same file layout as the NONE test, but with compression mode GZ or XZ.
        Files.createFile(tempDir.resolve("log.2"));
        Files.createFile(tempDir.resolve("log.1"));
        setField(policy, "compressionMode", mode);
        // WHEN
        policy.rollover();
        // THEN – rename loop as before, then compress is called with null zip‑entry.
        verify(renameUtilMock).rename(tempDir.resolve("log.1").toString(), policy.fileNamePattern.convertInt(2));
        verify(compressorMock).compress(policy.getActiveFileName(), policy.fileNamePattern.convertInt(0), null);
    }

    @Test
    void rolloverCompressesActiveFileForZipMode() throws Exception {
        // GIVEN – create files and set ZIP mode with a deterministic zip‑entry pattern.
        Files.createFile(tempDir.resolve("log.2"));
        Files.createFile(tempDir.resolve("log.1"));
        setField(policy, "compressionMode", CompressionMode.ZIP);
        // mock a FileNamePattern for the zip entry
        FileNamePattern zipPatternMock = mock(FileNamePattern.class);
        when(zipPatternMock.convert(any(Date.class))).thenReturn("2023-01-01_1200");
        setField(policy, "zipEntryFileNamePattern", zipPatternMock);
        // WHEN
        policy.rollover();
        // THEN – rename loop then compress with the expected zip entry.
        verify(renameUtilMock).rename(tempDir.resolve("log.1").toString(), policy.fileNamePattern.convertInt(2));
        verify(compressorMock).compress(policy.getActiveFileName(), policy.fileNamePattern.convertInt(0), "2023-01-01_1200");
    }

    @Test
    void rolloverContinuesWhenOldestFileDeletionFails() throws Exception {
        // GIVEN – create a *directory* with a child file for index 2; delete() will return false.
        Path dir = tempDir.resolve("log.2");
        Files.createDirectory(dir);
        // makes delete() fail
        Files.createFile(dir.resolve("inner.txt"));
        Files.createFile(tempDir.resolve("log.1"));
        // Active file already exists from @BeforeEach.
        // WHEN
        policy.rollover();
        // THEN – despite delete() returning false, rename loop proceeds.
        // The directory still exists (delete failed).
        assertTrue(Files.isDirectory(dir), "Directory deletion should have failed");
        verify(renameUtilMock).rename(tempDir.resolve("log.1").toString(), policy.fileNamePattern.convertInt(2));
        verify(renameUtilMock).rename(policy.getActiveFileName(), policy.fileNamePattern.convertInt(0));
    }

    @Test
    void rolloverThrowsNPEWhenFileNamePatternIsNull() throws Exception {
        // GIVEN
        setField(policy, "fileNamePattern", null);
        policy.setMaxIndex(2);
        policy.setMinIndex(0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because fileNamePattern is null");
    }

    @Test
    void rolloverThrowsNPEWhenRenameUtilIsNull() throws Exception {
        // GIVEN – create a file that will trigger a rename.
        Files.createFile(tempDir.resolve("log.1"));
        setField(policy, "util", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because RenameUtil is null");
    }

    @Test
    void rolloverThrowsNPEWhenCompressorIsNullInGzMode() throws Exception {
        // GIVEN – set compression mode GZ and null compressor.
        setField(policy, "compressionMode", CompressionMode.GZ);
        setField(policy, "compressor", null);
        Files.createFile(tempDir.resolve("log.1"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because compressor is null in GZ mode");
    }

    @Test
    void rolloverThrowsNPEWhenCompressorIsNullInXzMode() throws Exception {
        // GIVEN – set compression mode XZ and null compressor.
        setField(policy, "compressionMode", CompressionMode.XZ);
        setField(policy, "compressor", null);
        Files.createFile(tempDir.resolve("log.1"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because compressor is null in XZ mode");
    }

    @Test
    void rolloverThrowsNPEWhenCompressorIsNullInZipMode() throws Exception {
        // GIVEN – set compression mode ZIP, null compressor, and a valid zip pattern.
        setField(policy, "compressionMode", CompressionMode.ZIP);
        setField(policy, "compressor", null);
        FileNamePattern zipPatternMock = mock(FileNamePattern.class);
        when(zipPatternMock.convert(any(Date.class))).thenReturn("2023-01-01_1200");
        setField(policy, "zipEntryFileNamePattern", zipPatternMock);
        Files.createFile(tempDir.resolve("log.1"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because compressor is null in ZIP mode");
    }

    @Test
    void rolloverThrowsNPEWhenZipEntryPatternIsNullInZipMode() throws Exception {
        // GIVEN – ZIP mode but zipEntryFileNamePattern is null.
        setField(policy, "compressionMode", CompressionMode.ZIP);
        setField(policy, "zipEntryFileNamePattern", null);
        Files.createFile(tempDir.resolve("log.1"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because zipEntryFileNamePattern is null in ZIP mode");
    }

    @Test
    void rolloverThrowsNPEWhenActiveFileNameIsNullInNoneMode() throws Exception {
        // GIVEN – policy returns null active file name.
        policy = new TestableFixedWindowRollingPolicy(null);
        setField(policy, "util", renameUtilMock);
        setField(policy, "compressor", compressorMock);
        // mock fileNamePattern as before
        FileNamePattern fileNamePatternMock = mock(FileNamePattern.class);
        when(fileNamePatternMock.convertInt(anyInt())).thenAnswer(invocation -> {
            int idx = invocation.getArgument(0);
            return tempDir.resolve("log." + idx).toString();
        });
        setField(policy, "fileNamePattern", fileNamePatternMock);
        setField(policy, "compressionMode", CompressionMode.NONE);
        policy.setMinIndex(0);
        policy.setMaxIndex(1);
        Files.createFile(tempDir.resolve("log.1"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because active file name is null");
    }

    @Test
    void rolloverThrowsNPEWhenActiveFileNameIsNullInGzMode() throws Exception {
        // GIVEN – active file name null, compression mode GZ.
        policy = new TestableFixedWindowRollingPolicy(null);
        setField(policy, "util", renameUtilMock);
        setField(policy, "compressor", compressorMock);
        FileNamePattern fileNamePatternMock = mock(FileNamePattern.class);
        when(fileNamePatternMock.convertInt(anyInt())).thenAnswer(invocation -> {
            int idx = invocation.getArgument(0);
            return tempDir.resolve("log." + idx).toString();
        });
        setField(policy, "fileNamePattern", fileNamePatternMock);
        setField(policy, "compressionMode", CompressionMode.GZ);
        policy.setMinIndex(0);
        policy.setMaxIndex(1);
        Files.createFile(tempDir.resolve("log.1"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.rollover(), "Expected NPE because active file name is null in GZ mode");
    }

    @Test
    void rolloverPropagatesRuntimeExceptionFromRenameUtil() throws Exception {
        // GIVEN – make renameUtil.rename throw.
        Files.createFile(tempDir.resolve("log.1"));
        doThrow(new RuntimeException("rename failed")).when(renameUtilMock).rename(anyString(), anyString());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> policy.rollover(), "Expected RuntimeException to propagate");
        assertEquals("rename failed", ex.getMessage());
    }

    @Test
    void rolloverPropagatesRuntimeExceptionFromCompressorInGzMode() throws Exception {
        // GIVEN – set up files and make compressor.compress throw.
        Files.createFile(tempDir.resolve("log.1"));
        setField(policy, "compressionMode", CompressionMode.GZ);
        doThrow(new RuntimeException("compress failed")).when(compressorMock).compress(anyString(), anyString(), isNull());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> policy.rollover(), "Expected RuntimeException to propagate from compressor");
        assertEquals("compress failed", ex.getMessage());
    }

    @Test
    void rolloverPropagatesRuntimeExceptionFromCompressorInZipMode() throws Exception {
        // GIVEN – ZIP mode with a deterministic zip entry pattern, compressor throws.
        Files.createFile(tempDir.resolve("log.1"));
        setField(policy, "compressionMode", CompressionMode.ZIP);
        FileNamePattern zipPatternMock = mock(FileNamePattern.class);
        when(zipPatternMock.convert(any(Date.class))).thenReturn("2023-01-01_1200");
        setField(policy, "zipEntryFileNamePattern", zipPatternMock);
        doThrow(new RuntimeException("compress failed")).when(compressorMock).compress(anyString(), anyString(), anyString());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> policy.rollover(), "Expected RuntimeException to propagate from compressor in ZIP mode");
        assertEquals("compress failed", ex.getMessage());
    }
}
