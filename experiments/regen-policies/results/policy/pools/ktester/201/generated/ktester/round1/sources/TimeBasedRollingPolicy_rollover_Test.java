package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_rollover_Test {

    /**
     * System under test
     */
    private TimeBasedRollingPolicy<Object> policy;

    /**
     * Collaborators
     */
    @Mock
    private Compressor mockCompressor;

    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    private ArchiveRemover mockArchiveRemover;

    // used for both compression & cleanup futures
    @Mock
    private Future<?> mockFuture;

    // we will inject this mock
    @Mock
    private RenameUtil mockRenameUtil;

    /**
     * Constants used in the tests
     */
    private static final String ELAPSED_FILE = "/var/log/app.2023-01-01.log";

    private static final String ELAPSED_STEM = "app.2023-01-01.log";

    // a mock CompressionMode that is *not* CompressionMode.NONE
    @Mock
    private CompressionMode mockCompressionMode;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a fresh policy instance for every test
        policy = new TimeBasedRollingPolicy<>();
        // inject the mocks into the private fields of the policy
        setField(policy, "compressor", mockCompressor);
        setField(policy, "timeBasedFileNamingAndTriggeringPolicy", mockTriggeringPolicy);
        setField(policy, "archiveRemover", mockArchiveRemover);
        setField(policy, "renameUtil", mockRenameUtil);
        // default – overridden per test
        setField(policy, "compressionMode", CompressionMode.NONE);
        // default behaviour for the triggering policy
        when(mockTriggeringPolicy.getElapsedPeriodsFileName()).thenReturn(ELAPSED_FILE);
        // a deterministic “current time” for the archive remover path
        when(mockTriggeringPolicy.getCurrentTime()).thenReturn(Instant.now().toEpochMilli());
        // archive remover returns a future when asked to clean asynchronously
        Mockito.<Future<?>>when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn(mockFuture);
        // compressor returns a future when asked to compress asynchronously
        Mockito.<Future<?>>when(mockCompressor.asyncCompress(anyString(), anyString(), anyString())).thenReturn(mockFuture);
    }

    /**
     * Helper that uses reflection to set a (possibly private) field.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Test the branch where compression is disabled (CompressionMode.NONE) and a
     * parents‑raw‑file property is present. The policy must delegate to RenameUtil.
     */
    @Test
    void rollover_whenCompressionNoneAndParentsRawFilePresent_renamesFile() throws Exception {
        // ---- given ---------------------------------------------------------
        setField(policy, "compressionMode", CompressionMode.NONE);
        // simulate a non‑null parentsRawFileProperty
        File parentsRaw = new File("/var/log/app.log");
        setField(policy, "parentsRawFileProperty", parentsRaw);
        // make sure archive remover is null so the clean‑up part is skipped
        setField(policy, "archiveRemover", null);
        // ---- when ----------------------------------------------------------
        policy.rollover();
        // ---- then ----------------------------------------------------------
        // renameUtil.rename should have been called with the two file arguments (as strings)
        verify(mockRenameUtil, times(1)).rename(eq(parentsRaw.getPath()), eq(ELAPSED_FILE));
        // no compression should have been triggered
        verifyNoInteractions(mockCompressor);
        // no clean‑up future should have been stored
        assertNull(getField(policy, "cleanUpFuture"));
    }

    /**
     * Test the branch where compression is enabled, there is **no** parents‑raw‑file
     * property and the policy should call Compressor.asyncCompress directly.
     */
    @Test
    void rollover_whenCompressionEnabledAndNoParentsRawFile_asyncCompresses() throws Exception {
        // ---- given ---------------------------------------------------------
        // non‑NONE
        setField(policy, "compressionMode", mockCompressionMode);
        setField(policy, "parentsRawFileProperty", null);
        // archive remover is null – we are only interested in compression behaviour
        setField(policy, "archiveRemover", null);
        // ---- when ----------------------------------------------------------
        policy.rollover();
        // ---- then ----------------------------------------------------------
        verify(mockCompressor, times(1)).asyncCompress(eq(ELAPSED_FILE), eq(ELAPSED_FILE), eq(ELAPSED_STEM));
        verifyNoInteractions(mockRenameUtil);
        // compressionFuture should have been stored
        assertEquals(mockFuture, getField(policy, "compressionFuture"));
    }

    /**
     * Test the branch where compression is enabled **and** a parents‑raw‑file
     * property exists. The policy must first rename the raw file and then start
     * asynchronous compression via the private helper {@code renameRawAndAsyncCompress}.
     * We verify that the helper is invoked by spying on the policy.
     */
    @Test
    void rollover_whenCompressionEnabledAndParentsRawFile_renamesAndCompresses() throws Exception {
        // ---- given ---------------------------------------------------------
        // spy on the policy so we can verify the protected helper call
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        setField(spyPolicy, "compressionMode", mockCompressionMode);
        File parentsRaw = new File("/var/log/app.log");
        setField(spyPolicy, "parentsRawFileProperty", parentsRaw);
        // archive remover stays null for this test
        setField(spyPolicy, "archiveRemover", null);
        // make the helper return a future (the real implementation would do the same)
        doReturn(mockFuture).when(spyPolicy).renameRawAndAsyncCompress(anyString(), anyString());
        // ---- when ----------------------------------------------------------
        spyPolicy.rollover();
        // ---- then ----------------------------------------------------------
        // verify that the helper was called with the expected arguments
        verify(spyPolicy, times(1)).renameRawAndAsyncCompress(eq(ELAPSED_FILE), eq(ELAPSED_STEM));
        // ensure no direct compression call was made
        verifyNoInteractions(mockCompressor);
        // ensure renameUtil was not used (renaming is performed inside the helper)
        verifyNoInteractions(mockRenameUtil);
        // compressionFuture should have been stored
        assertEquals(mockFuture, getField(spyPolicy, "compressionFuture"));
    }

    /**
     * Test that when an {@link ArchiveRemover} is present the policy triggers an
     * asynchronous clean‑up after the rollover.
     */
    @Test
    void rollover_whenArchiveRemoverPresent_triggersCleanUp() throws Exception {
        // ---- given ---------------------------------------------------------
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        // archiveRemover is already injected in @BeforeEach
        // ---- when ----------------------------------------------------------
        policy.rollover();
        // ---- then ----------------------------------------------------------
        verify(mockArchiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
        assertEquals(mockFuture, getField(policy, "cleanUpFuture"));
    }

    /**
     * Utility to read a private field value via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    @Test
    void rollover_CompressionNone_WithParentsRawFile_AndArchiveRemover() throws Exception {
        // GIVEN
        setField(policy, "compressionMode", CompressionMode.NONE);
        File parentsRaw = new File("/var/log/app.log");
        setField(policy, "parentsRawFileProperty", parentsRaw);
        // archiveRemover already injected
        // WHEN
        policy.rollover();
        // THEN
        verify(mockRenameUtil, times(1)).rename(eq(parentsRaw.getPath()), eq(ELAPSED_FILE));
        verify(mockArchiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
        assertNull(getField(policy, "compressionFuture"));
        assertEquals(mockFuture, getField(policy, "cleanUpFuture"));
    }

    @Test
    void rollover_CompressionNone_NoParentsRawFile_AndArchiveRemover() throws Exception {
        // GIVEN
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        // archiveRemover already injected
        // WHEN
        policy.rollover();
        // THEN
        verifyNoInteractions(mockRenameUtil);
        verify(mockArchiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
        assertNull(getField(policy, "compressionFuture"));
        assertEquals(mockFuture, getField(policy, "cleanUpFuture"));
    }

    @Test
    void rollover_CompressionEnabled_NoParentsRawFile_AndArchiveRemover() throws Exception {
        // GIVEN
        setField(policy, "compressionMode", mockCompressionMode);
        setField(policy, "parentsRawFileProperty", null);
        // archiveRemover already injected
        // WHEN
        policy.rollover();
        // THEN
        verify(mockCompressor, times(1)).asyncCompress(eq(ELAPSED_FILE), eq(ELAPSED_FILE), eq(ELAPSED_STEM));
        verify(mockArchiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
        verifyNoInteractions(mockRenameUtil);
        assertEquals(mockFuture, getField(policy, "compressionFuture"));
        assertEquals(mockFuture, getField(policy, "cleanUpFuture"));
    }

    @Test
    void rollover_CompressionEnabled_WithParentsRawFile_AndArchiveRemover() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        setField(spyPolicy, "compressionMode", mockCompressionMode);
        File parentsRaw = new File("/var/log/app.log");
        setField(spyPolicy, "parentsRawFileProperty", parentsRaw);
        // archiveRemover already injected
        doReturn(mockFuture).when(spyPolicy).renameRawAndAsyncCompress(anyString(), anyString());
        // WHEN
        spyPolicy.rollover();
        // THEN
        verify(spyPolicy, times(1)).renameRawAndAsyncCompress(eq(ELAPSED_FILE), eq(ELAPSED_STEM));
        verify(mockArchiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
        verifyNoInteractions(mockCompressor);
        verifyNoInteractions(mockRenameUtil);
        assertEquals(mockFuture, getField(spyPolicy, "compressionFuture"));
        assertEquals(mockFuture, getField(spyPolicy, "cleanUpFuture"));
    }

    @Test
    void rollover_whenRenameRawAndAsyncCompressThrows_RolloverFailurePropagates() throws Exception {
        // GIVEN
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        setField(spyPolicy, "compressionMode", mockCompressionMode);
        File parentsRaw = new File("/var/log/app.log");
        setField(spyPolicy, "parentsRawFileProperty", parentsRaw);
        // cleanup not relevant here
        setField(spyPolicy, "archiveRemover", null);
        doThrow(new RolloverFailure("simulated failure")).when(spyPolicy).renameRawAndAsyncCompress(anyString(), anyString());
        // WHEN / THEN
        RolloverFailure ex = assertThrows(RolloverFailure.class, spyPolicy::rollover);
        assertEquals("simulated failure", ex.getMessage());
        // ensure no cleanup was attempted
        verifyNoInteractions(mockArchiveRemover);
        // compressionFuture must stay null because the helper failed before assignment
        assertNull(getField(spyPolicy, "compressionFuture"));
    }

    @Test
    void rollover_whenCompressorAsyncCompressThrows_RuntimeExceptionPropagates() throws Exception {
        // GIVEN
        setField(policy, "compressionMode", mockCompressionMode);
        setField(policy, "parentsRawFileProperty", null);
        setField(policy, "archiveRemover", null);
        when(mockCompressor.asyncCompress(anyString(), anyString(), anyString())).thenThrow(new RuntimeException("compressor failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, policy::rollover);
        assertEquals("compressor failure", ex.getMessage());
        // no cleanup future should be set
        assertNull(getField(policy, "cleanUpFuture"));
        // compressionFuture should remain null because exception occurred before assignment
        assertNull(getField(policy, "compressionFuture"));
    }

    @Test
    void rollover_whenArchiveRemoverThrows_RuntimeExceptionPropagates() throws Exception {
        // GIVEN
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenThrow(new RuntimeException("cleanup failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, policy::rollover);
        assertEquals("cleanup failure", ex.getMessage());
        // compressionFuture must still be null (no compression in this branch)
        assertNull(getField(policy, "compressionFuture"));
        // cleanUpFuture must not be set because the exception happened before assignment
        assertNull(getField(policy, "cleanUpFuture"));
    }

    @Test
    void rollover_whenElapsedPeriodsFileNameIsNull_throws_NullPointerException() throws Exception {
        // GIVEN
        when(mockTriggeringPolicy.getElapsedPeriodsFileName()).thenReturn(null);
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        setField(policy, "archiveRemover", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, policy::rollover);
    }

    @Test
    void rollover_whenTimeBasedFileNamingAndTriggeringPolicyIsNull_throws_NullPointerException() throws Exception {
        // GIVEN
        setField(policy, "timeBasedFileNamingAndTriggeringPolicy", null);
        setField(policy, "compressionMode", CompressionMode.NONE);
        setField(policy, "parentsRawFileProperty", null);
        setField(policy, "archiveRemover", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, policy::rollover);
    }
}
