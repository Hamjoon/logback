package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Date;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.rolling.RolloverFailure;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_rollover_Test {

    @Mock
    RenameUtil mockRenameUtil;

    @Mock
    Compressor mockCompressor;

    @Mock
    FileNamePattern mockFileNamePattern;

    @Mock
    FileNamePattern mockZipEntryPattern;

    private TestableFixedWindowRollingPolicy policy;

    // temporary directory for real File objects when needed
    @TempDir
    Path tempDir;

    /* --------------------------------------------------------------------- *
     *  Test‑specific subclass that allows injection of mocks and stubs.
     * --------------------------------------------------------------------- */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {

        private String activeFileName;

        /* ----------------------------------------------------------------- *
         *  The base class (RollingPolicyBase) stores the patterns in protected
         *  fields of type FileNamePattern.  We expose setters that assign those
         *  fields directly – we do **not** override the original String‑based
         *  setters because doing so would clash with the superclass method and
         *  cause an ambiguous call when a null literal is used.
         * ----------------------------------------------------------------- */
        void setActiveFileName(String name) {
            this.activeFileName = name;
        }

        @Override
        public String getActiveFileName() {
            return activeFileName;
        }

        void setFileNamePattern(FileNamePattern p) {
            this.fileNamePattern = p;
        }

        void setZipEntryFileNamePattern(FileNamePattern p) {
            this.zipEntryFileNamePattern = p;
        }

        void setCompressionMode(CompressionMode mode) {
            this.compressionMode = mode;
        }

        @Override
        public CompressionMode getCompressionMode() {
            return this.compressionMode;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the policy instance and inject the mocked collaborators.
        policy = new TestableFixedWindowRollingPolicy();
        // The fields `util` and `compressor` have package‑private visibility,
        // therefore we can assign the mocks directly.
        policy.util = mockRenameUtil;
        policy.compressor = mockCompressor;
        // Stub the file‑name conversion – e.g. index 0 → "log-0.log"
        when(mockFileNamePattern.convertInt(anyInt())).thenAnswer(invocation -> "log-" + invocation.getArgument(0) + ".log");
        // Stub the zip‑entry pattern – return a deterministic string based on the date.
        when(mockZipEntryPattern.convert(any(Date.class))).thenAnswer(invocation -> "zip-" + ((Date) invocation.getArgument(0)).getTime());
        // Wire the patterns into the policy.
        policy.setFileNamePattern(mockFileNamePattern);
        policy.setZipEntryFileNamePattern(mockZipEntryPattern);
        // Common active file name used by all tests.
        policy.setActiveFileName("active.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockRenameUtil, mockCompressor, mockFileNamePattern, mockZipEntryPattern);
    }

    @Test
    void rollover_WithNoCompression_RenamesActiveFile() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(0);
        policy.setMinIndex(1);
        policy.rollover();
        verify(mockRenameUtil, times(1)).rename("active.log", "log-1.log");
        verifyNoInteractions(mockCompressor);
    }

    @Test
    void rollover_WithGzCompression_CompressesActiveFile() throws Exception {
        policy.setCompressionMode(CompressionMode.GZ);
        policy.setMaxIndex(0);
        policy.setMinIndex(1);
        policy.rollover();
        verify(mockCompressor, times(1)).compress("active.log", "log-1.log", null);
        verifyNoInteractions(mockRenameUtil);
    }

    @Test
    void rollover_WithZipCompression_CompressesActiveFileWithDatePattern() throws Exception {
        policy.setCompressionMode(CompressionMode.ZIP);
        policy.setMaxIndex(0);
        policy.setMinIndex(1);
        policy.rollover();
        verify(mockCompressor, times(1)).compress(eq("active.log"), eq("log-1.log"), anyString());
        verifyNoInteractions(mockRenameUtil);
    }

    @Test
    void rollover_WhenMaxIndexNegative_NoRenamesOrCompression() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(-1);
        policy.setMinIndex(1);
        policy.rollover();
        verifyNoInteractions(mockRenameUtil, mockCompressor);
    }

    @Test
    void deleteOldestFileWhenItExists() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(3);
        policy.setMinIndex(1);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            if (ctx.arguments().get(0).equals("log-3.log")) {
                when(mock.exists()).thenReturn(true);
                when(mock.delete()).thenReturn(true);
            }
        })) {
            policy.rollover();
            File createdFile = mocked.constructed().get(0);
            verify(createdFile).delete();
        }
        verify(mockRenameUtil).rename("active.log", "log-1.log");
    }

    @Test
    void skipDeleteWhenOldestFileDoesNotExist() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(2);
        policy.setMinIndex(0);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            if (ctx.arguments().get(0).equals("log-2.log")) {
                when(mock.exists()).thenReturn(false);
            }
        })) {
            policy.rollover();
            File createdFile = mocked.constructed().get(0);
            verify(createdFile, never()).delete();
        }
        verify(mockRenameUtil).rename("active.log", "log-0.log");
    }

    @Test
    void renameExistingFilesInWindow() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(4);
        policy.setMinIndex(2);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            String path = (String) ctx.arguments().get(0);
            if (path.equals("log-3.log") || path.equals("log-2.log")) {
                when(mock.exists()).thenReturn(true);
            } else {
                when(mock.exists()).thenReturn(false);
            }
        })) {
            policy.rollover();
            verify(mockRenameUtil).rename("log-3.log", "log-4.log");
            verify(mockRenameUtil).rename("log-2.log", "log-3.log");
        }
        verify(mockRenameUtil).rename("active.log", "log-2.log");
    }

    @Test
    void skipRenameForNonExistentIntermediateFiles() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(3);
        policy.setMinIndex(1);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            String path = (String) ctx.arguments().get(0);
            if (path.equals("log-2.log")) {
                when(mock.exists()).thenReturn(true);
            } else {
                when(mock.exists()).thenReturn(false);
            }
        })) {
            policy.rollover();
            verify(mockRenameUtil).rename("log-2.log", "log-3.log");
            verify(mockRenameUtil, never()).rename(eq("log-1.log"), anyString());
        }
        verify(mockRenameUtil).rename("active.log", "log-1.log");
    }

    @Test
    void fullRolloverScenario_NoCompression() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(3);
        policy.setMinIndex(0);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            String path = (String) ctx.arguments().get(0);
            switch(path) {
                case "log-3.log":
                    when(mock.exists()).thenReturn(true);
                    when(mock.delete()).thenReturn(true);
                    break;
                case "log-2.log":
                    when(mock.exists()).thenReturn(true);
                    break;
                case "log-1.log":
                    when(mock.exists()).thenReturn(false);
                    break;
                default:
                    when(mock.exists()).thenReturn(false);
            }
        })) {
            policy.rollover();
            File oldest = mocked.constructed().stream().filter(f -> f.toString().endsWith("log-3.log")).findFirst().orElseThrow();
            verify(oldest).delete();
            verify(mockRenameUtil).rename("log-2.log", "log-3.log");
            verify(mockRenameUtil, never()).rename("log-1.log", "log-2.log");
            verify(mockRenameUtil).rename("active.log", "log-0.log");
        }
    }

    @Test
    void edgeCase_MaxIndexEqualsMinIndex_CompressionNone() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(0);
        policy.setMinIndex(0);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            if (ctx.arguments().get(0).equals("log-0.log")) {
                when(mock.exists()).thenReturn(true);
                when(mock.delete()).thenReturn(true);
            }
        })) {
            policy.rollover();
            File file0 = mocked.constructed().get(0);
            verify(file0).delete();
            verifyNoInteractions(mockRenameUtil);
            verify(mockRenameUtil).rename("active.log", "log-0.log");
        }
    }

    @Test
    void edgeCase_MinIndexGreaterThanMaxIndex_NoWindowRename() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(1);
        policy.setMinIndex(3);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            if (ctx.arguments().get(0).equals("log-1.log")) {
                when(mock.exists()).thenReturn(true);
                when(mock.delete()).thenReturn(true);
            }
        })) {
            policy.rollover();
            File file1 = mocked.constructed().get(0);
            verify(file1).delete();
            verifyNoInteractions(mockRenameUtil);
            verify(mockRenameUtil).rename("active.log", "log-3.log");
        }
    }

    @Test
    void exceptionPropagation_FromCompressorCompress_GzMode() {
        policy.setCompressionMode(CompressionMode.GZ);
        policy.setMaxIndex(2);
        policy.setMinIndex(0);
        doThrow(new RolloverFailure("compress failure")).when(mockCompressor).compress(anyString(), anyString(), isNull());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policy.rollover());
        assertEquals("compress failure", ex.getMessage());
        verifyNoInteractions(mockRenameUtil);
    }

    @Test
    void exceptionPropagation_FromRenameUtilDuringIntermediateRename() {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(4);
        policy.setMinIndex(1);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            String path = (String) ctx.arguments().get(0);
            if (path.equals("log-3.log")) {
                when(mock.exists()).thenReturn(true);
            }
        })) {
            doThrow(new RuntimeException("rename failure")).when(mockRenameUtil).rename("log-3.log", "log-4.log");
            RuntimeException ex = assertThrows(RuntimeException.class, () -> policy.rollover());
            assertEquals("rename failure", ex.getMessage());
            verify(mockRenameUtil, never()).rename("log-2.log", "log-3.log");
            verify(mockRenameUtil, never()).rename("active.log", "log-1.log");
        }
    }

    @Test
    void deleteFailsButMethodContinues() throws Exception {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(2);
        policy.setMinIndex(0);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            if (ctx.arguments().get(0).equals("log-2.log")) {
                when(mock.exists()).thenReturn(true);
                when(mock.delete()).thenReturn(false);
            }
        })) {
            policy.rollover();
            File file2 = mocked.constructed().get(0);
            verify(file2).delete();
            verify(mockRenameUtil).rename("active.log", "log-0.log");
        }
    }

    @Test
    void noExistingFiles_AllCompressionGz() throws Exception {
        policy.setCompressionMode(CompressionMode.GZ);
        policy.setMaxIndex(3);
        policy.setMinIndex(0);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> when(mock.exists()).thenReturn(false))) {
            policy.rollover();
            mocked.constructed().forEach(f -> verify(f, never()).delete());
            verifyNoInteractions(mockRenameUtil);
            verify(mockCompressor).compress("active.log", "log-0.log", null);
        }
    }

    @Test
    void compressionZipWithNullZipEntryPattern_NullPointerException() {
        policy.setCompressionMode(CompressionMode.ZIP);
        policy.setMaxIndex(2);
        policy.setMinIndex(0);
        policy.setZipEntryFileNamePattern(null);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void nullFileNamePattern_NullPointerException() {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(2);
        policy.setMinIndex(0);
        // disambiguate the null literal to the FileNamePattern overload
        policy.setFileNamePattern((FileNamePattern) null);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void nullCompressorInGzMode_NullPointerException() {
        policy.setCompressionMode(CompressionMode.GZ);
        policy.setMaxIndex(1);
        policy.setMinIndex(0);
        policy.compressor = null;
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void nullCompressorInZipMode_NullPointerException() {
        policy.setCompressionMode(CompressionMode.ZIP);
        policy.setMaxIndex(1);
        policy.setMinIndex(0);
        policy.compressor = null;
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void fileDeleteThrowsSecurityException_Propagates() {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(1);
        policy.setMinIndex(0);
        try (MockedConstruction<File> mocked = mockConstruction(File.class, (mock, ctx) -> {
            if (ctx.arguments().get(0).equals("log-1.log")) {
                when(mock.exists()).thenReturn(true);
                when(mock.delete()).thenThrow(new SecurityException("no permission"));
            }
        })) {
            SecurityException ex = assertThrows(SecurityException.class, () -> policy.rollover());
            assertEquals("no permission", ex.getMessage());
            verifyNoInteractions(mockRenameUtil, mockCompressor);
        }
    }

    @Test
    void fileNamePatternConvertIntReturnsNull_NullPointerException() {
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(2);
        policy.setMinIndex(0);
        when(mockFileNamePattern.convertInt(anyInt())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void zipEntryPatternConvertThrowsRuntimeException() {
        policy.setCompressionMode(CompressionMode.ZIP);
        policy.setMaxIndex(1);
        policy.setMinIndex(0);
        when(mockZipEntryPattern.convert(any(Date.class))).thenThrow(new IllegalStateException("zip pattern broken"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.rollover());
        assertEquals("zip pattern broken", ex.getMessage());
    }

    @Test
    void nullCompressionMode_NullPointerExceptionInSwitch() {
        policy.setCompressionMode(null);
        policy.setMaxIndex(1);
        policy.setMinIndex(0);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }

    @Test
    void nullActiveFileName_NullPointerExceptionDuringRenameOrCompress() {
        policy.setActiveFileName(null);
        policy.setCompressionMode(CompressionMode.NONE);
        policy.setMaxIndex(1);
        policy.setMinIndex(0);
        assertThrows(NullPointerException.class, () -> policy.rollover());
    }
}
