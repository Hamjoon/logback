package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import ch.qos.logback.core.rolling.RolloverFailure;
// <-- added
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_renameRawAndAsyncCompress_Test {

    @Mock
    private Compressor compressorMock;

    @Mock
    private RenameUtil renameUtilMock;

    // the object under test
    private TimeBasedRollingPolicy<Object> policy;

    private static final String PARENT_RAW_FILE = "parentRaw.log";

    private Future<?> mockFuture;

    private static final String DEFAULT_PARENTS_RAW = "/var/logs/parent.raw";

    /**
     * A concrete subclass that overrides {@code getParentsRawFileProperty()} so that the test can
     * dictate the value returned by that method.
     */
    private static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {

        private final String parentsRawFile;

        TestableTimeBasedRollingPolicy(String parentsRawFile) {
            this.parentsRawFile = parentsRawFile;
        }

        @Override
        public String getParentsRawFileProperty() {
            // The original method is public in the real class hierarchy.
            // Returning the value supplied by the test.
            return parentsRawFile;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create the testable policy instance with a non‑null parents‑raw file.
        policy = new TestableTimeBasedRollingPolicy(DEFAULT_PARENTS_RAW);
        // Inject the mocked Compressor and RenameUtil via reflection.
        setPrivateField(policy, "compressor", compressorMock);
        setPrivateField(policy, "renameUtil", renameUtilMock);
        // Prepare a dummy Future to be returned by the compressor mock.
        mockFuture = CompletableFuture.completedFuture(null);
        // Stub asyncCompress to return the prepared Future.
        // Use generic matchers (any()) so that null arguments are also accepted.
        when(compressorMock.asyncCompress(any(), any(), any())).thenAnswer(invocation -> mockFuture);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(compressorMock, renameUtilMock);
    }

    /**
     * Sets a private field on the given target object using reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field field = cls.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
    }

    /**
     * Same as {@link #setPrivateField(Object, String, Object)} but swallows any exception.
     * Used in tests where the field must be set after re‑creating the policy instance.
     */
    private static void setPrivateFieldQuietly(Object target, String fieldName, Object value) {
        try {
            setPrivateField(target, fieldName, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void renameRawAndAsyncCompress_shouldRenameAndAsyncCompress() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.gz";
        String innerEntryName = "logfile";
        // WHEN
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        // THEN
        ArgumentCaptor<String> targetCaptor = ArgumentCaptor.forClass(String.class);
        // The source file used by the policy is the value returned by
        // {@code getParentsRawFileProperty()}, i.e. {@link #DEFAULT_PARENTS_RAW}.
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENTS_RAW), targetCaptor.capture());
        String tmpTarget = targetCaptor.getValue();
        assertNotNull(tmpTarget, "Temporary target file name must not be null");
        assertTrue(tmpTarget.startsWith(nameOfCompressedFile), "Temporary file should start with the name of the compressed file");
        assertTrue(tmpTarget.endsWith(".tmp"), "Temporary file should have the .tmp suffix");
        verify(compressorMock, times(1)).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
        assertSame(mockFuture, result, "The returned Future should be the one from the compressor");
    }

    @Test
    void renameRawAndAsyncCompress_normalOperation_returnsFuture() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.2023-01-01.gz";
        String innerEntryName = "logfile";
        // WHEN
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        // THEN
        ArgumentCaptor<String> targetCaptor = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENTS_RAW), targetCaptor.capture());
        String tmpTarget = targetCaptor.getValue();
        assertNotNull(tmpTarget);
        assertTrue(tmpTarget.startsWith(nameOfCompressedFile), "temporary target should start with the compressed file name");
        assertTrue(tmpTarget.endsWith(".tmp"), "temporary target must end with .tmp");
        verify(compressorMock, times(1)).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
        assertSame(mockFuture, result, "method must return the Future from the compressor");
    }

    @Test
    void renameRawAndAsyncCompress_renameFails_propagatesRolloverFailure() {
        // GIVEN
        String nameOfCompressedFile = "logfile.2023-01-01.gz";
        String innerEntryName = "logfile";
        doThrow(new RolloverFailure("rename failed")).when(renameUtilMock).rename(anyString(), anyString());
        // WHEN / THEN
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName));
        assertEquals("rename failed", ex.getMessage());
        verifyNoInteractions(compressorMock);
    }

    @Test
    void renameRawAndAsyncCompress_compressFails_propagatesRolloverFailure() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.2023-01-01.gz";
        String innerEntryName = "logfile";
        when(compressorMock.asyncCompress(anyString(), anyString(), anyString())).thenThrow(new RolloverFailure("compress failed"));
        // WHEN / THEN
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName));
        assertEquals("compress failed", ex.getMessage());
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENTS_RAW), anyString());
    }

    @Test
    void renameRawAndAsyncCompress_renameThrowsUncheckedException_propagatesIt() {
        // GIVEN
        String nameOfCompressedFile = "logfile.2023-01-01.gz";
        String innerEntryName = "logfile";
        doThrow(new SecurityException("no permission")).when(renameUtilMock).rename(anyString(), anyString());
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName));
        assertEquals("no permission", ex.getMessage());
        verifyNoInteractions(compressorMock);
    }

    @Test
    void renameRawAndAsyncCompress_compressThrowsUncheckedException_propagatesIt() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.2023-01-01.gz";
        when(compressorMock.asyncCompress(anyString(), anyString(), isNull())).thenThrow(new NullPointerException("innerEntryName is null"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, null));
        assertEquals("innerEntryName is null", ex.getMessage());
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENTS_RAW), anyString());
    }

    @Test
    void renameRawAndAsyncCompress_nullCompressedFileName_throwsNPE() {
        // GIVEN
        String innerEntryName = "logfile";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(null, innerEntryName));
        verifyNoInteractions(renameUtilMock, compressorMock);
    }

    @Test
    void renameRawAndAsyncCompress_bothArgumentsNull_throwsNPE_beforeRename() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(null, null));
        verifyNoInteractions(renameUtilMock, compressorMock);
    }

    @Test
    void renameRawAndAsyncCompress_emptyInnerEntryName_isAllowed() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.2023-01-01.gz";
        // empty but not null
        String innerEntryName = "";
        // WHEN
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        // THEN
        ArgumentCaptor<String> targetCaptor = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock).rename(eq(DEFAULT_PARENTS_RAW), targetCaptor.capture());
        String tmpTarget = targetCaptor.getValue();
        assertNotNull(tmpTarget);
        assertTrue(tmpTarget.endsWith(".tmp"));
        verify(compressorMock).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
        assertSame(mockFuture, result);
    }

    @Test
    void renameRawAndAsyncCompress_emptyCompressedFileName_buildsTmpTargetCorrectly() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "";
        String innerEntryName = "logfile";
        // WHEN
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        // THEN
        ArgumentCaptor<String> targetCaptor = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock).rename(eq(DEFAULT_PARENTS_RAW), targetCaptor.capture());
        String tmpTarget = targetCaptor.getValue();
        assertNotNull(tmpTarget);
        assertTrue(tmpTarget.endsWith(".tmp"), "target must end with .tmp");
        String numericPart = tmpTarget.substring(0, tmpTarget.length() - 4);
        assertTrue(numericPart.matches("\\d+"), "when compressed name is empty, target should consist only of nanoTime digits");
        verify(compressorMock).asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));
        assertSame(mockFuture, result);
    }

    @Test
    void renameRawAndAsyncCompress_nullInnerEntryName_compressorThrowsNPE_propagates() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.2023-01-01.gz";
        when(compressorMock.asyncCompress(anyString(), anyString(), isNull())).thenThrow(new NullPointerException("innerEntryName is null"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress(nameOfCompressedFile, null));
        assertEquals("innerEntryName is null", ex.getMessage());
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENTS_RAW), anyString());
    }

    @Test
    void renameRawAndAsyncCompress_parentsRawFileIsNull_renameFails() {
        // GIVEN
        policy = new TestableTimeBasedRollingPolicy(null);
        setPrivateFieldQuietly(policy, "compressor", compressorMock);
        setPrivateFieldQuietly(policy, "renameUtil", renameUtilMock);
        doThrow(new RolloverFailure("source null")).when(renameUtilMock).rename(isNull(), anyString());
        // WHEN / THEN
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> policy.renameRawAndAsyncCompress("logfile.gz", "logfile"));
        assertEquals("source null", ex.getMessage());
        verifyNoInteractions(compressorMock);
    }

    @Test
    void renameRawAndAsyncCompress_compressorNotConfigured_nullCompressor_causesNPE() {
        // GIVEN
        setPrivateFieldQuietly(policy, "compressor", null);
        // rename succeeds (default mock does nothing)
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policy.renameRawAndAsyncCompress("logfile.gz", "logfile"));
        assertTrue(ex.getMessage().contains("compressor"));
        verify(renameUtilMock, times(1)).rename(eq(DEFAULT_PARENTS_RAW), anyString());
    }

    @Test
    void renameRawAndAsyncCompress_compressorReturnsNullFuture_returnsNull() throws Exception {
        // GIVEN
        when(compressorMock.asyncCompress(anyString(), anyString(), anyString())).thenReturn(null);
        // WHEN
        Future<?> result = policy.renameRawAndAsyncCompress("logfile.gz", "logfile");
        // THEN
        assertNull(result, "method should return null when compressor returns null");
        verify(renameUtilMock).rename(eq(DEFAULT_PARENTS_RAW), anyString());
    }

    @Test
    void renameRawAndAsyncCompress_multipleCalls_produceDistinctTmpTargets() throws Exception {
        // GIVEN
        String nameOfCompressedFile = "logfile.gz";
        String innerEntryName = "logfile";
        // WHEN
        Future<?> first = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        Future<?> second = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);
        // THEN
        ArgumentCaptor<String> targetCaptor = ArgumentCaptor.forClass(String.class);
        verify(renameUtilMock, times(2)).rename(eq(DEFAULT_PARENTS_RAW), targetCaptor.capture());
        List<String> capturedTargets = targetCaptor.getAllValues();
        assertEquals(2, capturedTargets.size());
        String firstTarget = capturedTargets.get(0);
        String secondTarget = capturedTargets.get(1);
        assertNotEquals(firstTarget, secondTarget, "each invocation must generate a different temporary target");
        assertSame(mockFuture, first);
        assertSame(mockFuture, second);
    }
}
