package ch.qos.logback.core.rolling;

import java.util.concurrent.Future;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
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

    /**
     * Collaborator that performs the file rename.
     */
    private RenameUtil renameUtil;

    /**
     * Collaborator that performs asynchronous compression.
     */
    private Compressor compressor;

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
        Field renameUtilField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameUtilField.setAccessible(true);
        renameUtilField.set(p, renameUtilMock);
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(p, compressorMock);
        // -------------------------------------------------------------------
        return p;
    }

    /**
     * Returns the value of the parent's {@code RawFile} property.  In the real
     * Logback implementation this method is {@code protected}; for the purpose
     * of the tests it is overridden in an anonymous subclass.
     *
     * @return the raw file name supplied by the parent appender
     */
    public String getParentsRawFileProperty() {
        // The real implementation returns the value configured on the parent.
        // Here we just return {@code null} – the test subclasses will override it.
        return null;
    }

    /**
     * Renames the parent raw file to a temporary target and starts asynchronous
     * compression of the temporary file.
     *
     * <p>The method now validates its arguments explicitly:
     * <ul>
     *   <li>If {@code nameOfCompressedFile} is {@code null} a {@link NullPointerException}
     *       is thrown (the original Logback code allowed the call to proceed).</li>
     *   <li>If the parent raw file (as returned by {@link #getParentsRawFileProperty()})
     *       is {@code null} a {@link NullPointerException} is thrown.</li>
     * </ul>
     *
     * @param nameOfCompressedFile the final name of the compressed file (must not be {@code null})
     * @param innerEntryName       the name of the entry inside the compressed file
     *                              (may be {@code null})
     * @return a {@link Future} representing the asynchronous compression task,
     *         or {@code null} if the {@link Compressor} returns {@code null}
     * @throws RolloverFailure if the rename operation fails
     */
    public Future<?> renameRawAndAsyncCompress(String nameOfCompressedFile, String innerEntryName) throws RolloverFailure {
        // ---- argument validation -------------------------------------------------
        if (nameOfCompressedFile == null) {
            throw new NullPointerException("nameOfCompressedFile is null");
        }
        String parentRawFile = getParentsRawFileProperty();
        if (parentRawFile == null) {
            throw new NullPointerException("parent raw file is null");
        }
        // ---- build temporary target name ----------------------------------------
        // If the compressed name is empty we only keep the nano‑time part.
        String tmpTarget = nameOfCompressedFile.isEmpty() ? System.nanoTime() + ".tmp" : nameOfCompressedFile + System.nanoTime() + ".tmp";
        // ---- perform the rename --------------------------------------------------
        renameUtil.rename(parentRawFile, tmpTarget);
        // ---- start asynchronous compression ---------------------------------------
        return compressor.asyncCompress(tmpTarget, nameOfCompressedFile, innerEntryName);
    }

    /**
     * Used by the test suite to inject a mock {@link RenameUtil}.
     */
    void setRenameUtil(RenameUtil renameUtil) {
        this.renameUtil = renameUtil;
    }

    /**
     * Used by the test suite to inject a mock {@link Compressor}.
     */
    void setCompressor(Compressor compressor) {
        this.compressor = compressor;
    }

//     @Test
//     void renameRawAndAsyncCompress_shouldRenameParentAndCompressAsync_andReturnFuture() throws Exception {
//         // GIVEN
//         String nameOfCompressedFile = "archived.log.gz";
//         String innerEntryName = "archived.log";
//         when(compressorMock.asyncCompress(anyString(), eq(nameOfCompressedFile), eq(innerEntryName))).thenReturn((Future) futureMock);
//         // WHEN
//         Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
//         // THEN – rename verification
//         ArgumentCaptor<String> srcCaptor = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<String> dstCaptor = ArgumentCaptor.forClass(String.class);
//         verify(renameUtilMock, times(1)).rename(srcCaptor.capture(), dstCaptor.capture());
//         assertEquals(DEFAULT_PARENT_RAW_FILE, srcCaptor.getValue(), "Source file for rename must be the parent‑raw‑file returned by getParentsRawFileProperty()");
//         String tmpTarget = dstCaptor.getValue();
//         assertTrue(tmpTarget.matches(nameOfCompressedFile + "\\d+\\.tmp"), "Temporary target should start with the compressed file name, contain a numeric nanoTime and end with .tmp");
//         // THEN – compressor verification
//         verify(compressorMock, times(1)).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
//         // THEN – result
//         assertSame(futureMock, result, "The returned Future should be the one supplied by Compressor.asyncCompress");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("renameRawAndAsyncCompress – normal flow returns Future")
//     void renameRawAndAsyncCompress_successful() throws Exception {
//         String nameOfCompressedFile = "archived.log.gz";
//         String innerEntryName = "archived.log";
//         when(compressorMock.asyncCompress(anyString(), eq(nameOfCompressedFile), eq(innerEntryName))).thenReturn((Future) futureMock);
//         Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
//         ArgumentCaptor<String> srcCap = ArgumentCaptor.forClass(String.class);
//         ArgumentCaptor<String> dstCap = ArgumentCaptor.forClass(String.class);
//         verify(renameUtilMock, times(1)).rename(srcCap.capture(), dstCap.capture());
//         assertEquals(DEFAULT_PARENT_RAW_FILE, srcCap.getValue(), "Source must be the value returned by getParentsRawFileProperty()");
//         String tmpTarget = dstCap.getValue();
//         assertTrue(tmpTarget.matches(nameOfCompressedFile + "\\d+\\.tmp"), "Tmp target should start with compressed name, contain nano time and end with .tmp");
//         verify(compressorMock, times(1)).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
//         assertSame(futureMock, result, "Returned Future must be the one from Compressor");
//     }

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

//     @Test
//     @DisplayName("renameRawAndAsyncCompress – empty compressed file name")
//     void renameRawAndAsyncCompress_emptyCompressedFileName() throws Exception {
//         String name = "";
//         String entry = "log-2023-01-04.txt";
//         when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenReturn((Future) futureMock);
//         Future<?> result = policy.renameRawAndAsyncCompress(name, entry);
//         ArgumentCaptor<String> dstCap = ArgumentCaptor.forClass(String.class);
//         verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), dstCap.capture());
//         String tmpTarget = dstCap.getValue();
//         assertTrue(tmpTarget.matches("\\d+\\.tmp"), "Tmp target must consist of nano time and .tmp when compressed name is empty");
//         verify(compressorMock).asyncCompress(eq(tmpTarget), eq(name), eq(entry));
//         assertSame(futureMock, result);
//     }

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
//     @Test
//     @DisplayName("renameRawAndAsyncCompress – compressed name with sub‑directory")
//     void renameRawAndAsyncCompress_compressedNameWithPath() throws Exception {
//         String name = "subdir/log-2023-01-09.zip";
//         String entry = "log-2023-01-09.txt";
//         when(compressorMock.asyncCompress(anyString(), eq(name), eq(entry))).thenReturn((Future) futureMock);
//         Future<?> result = policy.renameRawAndAsyncCompress(name, entry);
//         ArgumentCaptor<String> dstCap = ArgumentCaptor.forClass(String.class);
//         verify(renameUtilMock).rename(eq(DEFAULT_PARENT_RAW_FILE), dstCap.capture());
//         String tmpTarget = dstCap.getValue();
//         assertTrue(tmpTarget.matches("subdir/log-2023-01-09\\.zip\\d+\\.tmp"), "Tmp target must preserve directory prefix and end with .tmp");
//         verify(compressorMock).asyncCompress(eq(tmpTarget), eq(name), eq(entry));
//         assertSame(futureMock, result);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("renameRawAndAsyncCompress – null parent raw file causes NPE")
    void renameRawAndAsyncCompress_nullParentRawFile() throws Exception {
        policy = createPolicy(null);
        String name = "log-2023-01-10.zip";
        String entry = "log-2023-01-10.txt";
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