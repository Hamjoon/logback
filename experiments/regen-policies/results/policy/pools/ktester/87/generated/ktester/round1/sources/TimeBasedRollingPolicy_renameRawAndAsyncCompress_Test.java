package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_renameRawAndAsyncCompress_Test {

    /**
     * The policy instance under test – a concrete subclass that overrides the protected
     *  {@code getParentsRawFileProperty()} method so we can control its return value.
     */
    private TimeBasedRollingPolicy<String> policy;

    /**
     * Mocked collaborators.
     */
    @Mock
    private RenameUtil renameUtilMock;

    @Mock
    private Compressor compressorMock;

    @Mock
    private Future<?> futureMock;

    /**
     * A constant parent‑raw‑file value used by the overridden {@code getParentsRawFileProperty}.
     */
    private static final String PARENT_RAW_FILE = "parentRaw.log";

    /**
     * Default parent‑raw‑file used by most tests.
     */
    private static final String DEFAULT_PARENT_RAW_FILE = "parentRaw.log";

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a policy that returns the default parent‑raw‑file.
        policy = createPolicy(DEFAULT_PARENT_RAW_FILE);
    }

    /* --------------------------------------------------------------------- */
    private TimeBasedRollingPolicy<String> createPolicy(String parentRawFile) throws Exception {
        TimeBasedRollingPolicy<String> p = new TimeBasedRollingPolicy<String>() {

            @Override
            public String getParentsRawFileProperty() {
                // must be public – same visibility as in the super‑class
                return parentRawFile;
            }
        };
        // ---- inject mocks via reflection ---------------------------------
        // renameUtil is private – set it reflectively
        Field renameUtilField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameUtilField.setAccessible(true);
        renameUtilField.set(p, renameUtilMock);
        // compressor is private – set it reflectively
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(p, compressorMock);
        // -------------------------------------------------------------------
        return p;
    }

    @Test
    void renameRawAndAsyncCompress_shouldRenameParentAndCompressAsync_andReturnFuture() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "archived.log.gz";
        String innerEntryName = "archived.log";
        when(compressorMock.asyncCompress(anyString(), eq(nameOfCompressedFile), eq(innerEntryName))).thenReturn(// cast to raw Future to satisfy generic signature
        (Future) futureMock);
        // WHEN
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        // THEN – rename verification
        ArgumentCaptor<String> srcCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> dstCaptor = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock, times(1)).rename(srcCaptor.capture(), dstCaptor.capture());
        assertEquals(DEFAULT_PARENT_RAW_FILE, srcCaptor.getValue(), "Source file for rename must be the parent‑raw‑file returned by getParentsRawFileProperty()");
        String tmpTarget = dstCaptor.getValue();
        assertTrue(tmpTarget.matches(nameOfCompressedFile + "\\d+\\.tmp"), "Temporary target should start with the compressed file name, contain a numeric nanoTime and end with .tmp");
        // THEN – compressor verification
        verify(compressorMock, times(1)).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
        // THEN – result
        assertSame(futureMock, result, "The returned Future should be the one supplied by Compressor.asyncCompress");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – normal flow returns Future")
    void renameRawAndAsyncCompress_successful() throws Exception {
        String nameOfCompressedFile = "archived.log.gz";
        String innerEntryName = "archived.log";
        when(compressorMock.asyncCompress(anyString(), eq(nameOfCompressedFile), eq(innerEntryName))).thenReturn((Future) futureMock);
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        ArgumentCaptor<String> srcCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> dstCap = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock, times(1)).rename(srcCap.capture(), dstCap.capture());
        assertEquals(DEFAULT_PARENT_RAW_FILE, srcCap.getValue(), "Source must be the value returned by getParentsRawFileProperty()");
        String tmpTarget = dstCap.getValue();
        assertTrue(tmpTarget.matches(nameOfCompressedFile + "\\d+\\.tmp"), "Tmp target should start with compressed name, contain nano time and end with .tmp");
        verify(compressorMock, times(1)).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
        assertSame(futureMock, result, "Returned Future must be the one from Compressor");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – RenameUtil throws RolloverFailure")
    void renameRawAndAsyncCompress_renameUtilThrowsRolloverFailure() throws Exception {
        String name = "log-2023-01-02.zip";
        String entry = "log-2023-01-02.txt";
        doThrow(new RolloverFailure("rename failed")).when(renameUtilMock).rename(anyString(), anyString());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policy.renameRawAndAsyncCompress(name, entry));
        assertEquals("rename failed", ex.getMessage());
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
        verifyNoInteractions(compressorMock);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – Compressor throws RolloverFailure")
    void renameRawAndAsyncCompress_compressorThrowsRolloverFailure() throws Exception {
        String name = "log-2023-01-03.zip";
        String entry = "log-2023-01-03.txt";
        when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenThrow(new RolloverFailure("compress failed"));
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policy.renameRawAndAsyncCompress(name, entry));
        assertEquals("compress failed", ex.getMessage());
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – null nameOfCompressedFile causes NPE")
    void renameRawAndAsyncCompress_nullCompressedFile() {
        String inner = "entry.txt";
        assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(null, inner));
    }

    @Test
    @DisplayName("renameRawAndAsyncCompress – null innerEntryName is allowed")
    void renameRawAndAsyncCompress_nullInnerEntryName() throws Exception {
        String name = "log.zip";
        when(compressorMock.asyncCompress(anyString(), eq(name), isNull())).thenReturn((Future) futureMock);
        Future<?> result = policy.renameRawAndAsyncCompress(name, null);
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
        verify(compressorMock).asyncCompress(anyString(), eq(name), isNull());
        assertSame(futureMock, result);
    }

    @Test
    @DisplayName("renameRawAndAsyncCompress – empty compressed file name")
    void renameRawAndAsyncCompress_emptyCompressedFileName() throws Exception {
        String name = "";
        String entry = "log-2023-01-04.txt";
        when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenReturn((Future) futureMock);
        Future<?> result = policy.renameRawAndAsyncCompress(name, entry);
        ArgumentCaptor<String> dstCap = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), dstCap.capture());
        String tmpTarget = dstCap.getValue();
        assertTrue(tmpTarget.matches("\\d+\\.tmp"), "Tmp target must consist of nano time and .tmp when compressed name is empty");
        verify(compressorMock).asyncCompress(eq(tmpTarget), eq(name), eq(entry));
        assertSame(futureMock, result);
    }

    @Test
    @DisplayName("renameRawAndAsyncCompress – empty inner entry name")
    void renameRawAndAsyncCompress_emptyInnerEntryName() throws Exception {
        String name = "log-2023-01-05.zip";
        String entry = "";
        when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenReturn((Future) futureMock);
        Future<?> result = policy.renameRawAndAsyncCompress(name, entry);
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
        verify(compressorMock).asyncCompress(anyString(), eq(name), eq(entry));
        assertSame(futureMock, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – empty parent raw file triggers exception")
    void renameRawAndAsyncCompress_emptyParentRawFile() throws Exception {
        // policy that returns empty string for parent raw file
        policy = createPolicy("");
        String name = "log-2023-01-06.zip";
        String entry = "log-2023-01-06.txt";
        doThrow(new RolloverFailure("source empty")).when(renameUtilMock).rename(eq(""), anyString());
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policy.renameRawAndAsyncCompress(name, entry));
        assertEquals("source empty", ex.getMessage());
        verify(renameUtilMock).rename(eq(""), anyString());
        verifyNoInteractions(compressorMock);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – compressor returns null Future")
    void renameRawAndAsyncCompress_compressorReturnsNull() throws Exception {
        String name = "log-2023-01-07.zip";
        String entry = "log-2023-01-07.txt";
        when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenReturn(null);
        Future<?> result = policy.renameRawAndAsyncCompress(name, entry);
        assertNull(result, "Method should return null when compressor returns null");
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – RenameUtil throws IllegalStateException")
    void renameRawAndAsyncCompress_renameUtilThrowsUnchecked() throws Exception {
        String name = "log-2023-01-08.zip";
        String entry = "log-2023-01-08.txt";
        doThrow(new IllegalStateException("illegal state")).when(renameUtilMock).rename(anyString(), anyString());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.renameRawAndAsyncCompress(name, entry));
        assertEquals("illegal state", ex.getMessage());
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
        verifyNoInteractions(compressorMock);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – compressed name with sub‑directory")
    void renameRawAndAsyncCompress_compressedNameWithPath() throws Exception {
        String name = "subdir/log-2023-01-09.zip";
        String entry = "log-2023-01-09.txt";
        when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenReturn((Future) futureMock);
        Future<?> result = policy.renameRawAndAsyncCompress(name, entry);
        ArgumentCaptor<String> dstCap = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), dstCap.capture());
        String tmpTarget = dstCap.getValue();
        assertTrue(tmpTarget.matches("subdir/log-2023-01-09\\.zip\\d+\\.tmp"), "Tmp target must preserve directory prefix and end with .tmp");
        verify(compressorMock).asyncCompress(eq(tmpTarget), eq(name), eq(entry));
        assertSame(futureMock, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – null parent raw file causes NPE")
    void renameRawAndAsyncCompress_nullParentRawFile() throws Exception {
        policy = createPolicy(null);
        String name = "log-2023-01-10.zip";
        String entry = "log-2023-01-10.txt";
        // The policy will call renameUtil.rename(null, …) which will throw NPE
        assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(name, entry));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – null compressor leads to NPE")
    void renameRawAndAsyncCompress_nullCompressor() throws Exception {
        // set compressor field to null via reflection
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(policy, null);
        String name = "log-2023-01-11.zip";
        String entry = "log-2023-01-11.txt";
        // rename succeeds – we let the mock do nothing
        doNothing().when(renameUtilMock).rename(anyString(), anyString());
        assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(name, entry));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – Compressor throws IllegalStateException")
    void renameRawAndAsyncCompress_compressorThrowsUnchecked() throws Exception {
        String name = "log-2023-01-12.zip";
        String entry = "log-2023-01-12.txt";
        when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenThrow(new IllegalStateException("compressor broken"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.renameRawAndAsyncCompress(name, entry));
        assertEquals("compressor broken", ex.getMessage());
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – RenameUtil throws IllegalArgumentException")
    void renameRawAndAsyncCompress_renameUtilThrowsIllegalArgument() throws Exception {
        String name = "log-2023-01-13.zip";
        String entry = "log-2023-01-13.txt";
        doThrow(new IllegalArgumentException("bad arg")).when(renameUtilMock).rename(anyString(), anyString());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> policy.renameRawAndAsyncCompress(name, entry));
        assertEquals("bad arg", ex.getMessage());
        verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), anyString());
        verifyNoInteractions(compressorMock);
    }
}
