package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import java.io.File;
import java.time.Instant;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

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

    // <-- added for test reflection
    protected CompressionMode compressionMode;

    protected Compressor compressor;

//     protected TimeBasedFileNamingAndTriggeringPolicy<E> timeBasedFileNamingAndTriggeringPolicy;

    protected ArchiveRemover archiveRemover;

    protected RenameUtil renameUtil;

    // the raw file supplied by the parent appender (may be null)
    protected File parentsRawFileProperty;

    // futures used by the tests to verify asynchronous behaviour
    protected Future<?> compressionFuture;

    protected Future<?> cleanUpFuture;

    interface Compressor {

        Future<?> asyncCompress(String source, String destination, String stem);
    }

    interface ArchiveRemover {

        Future<?> cleanAsynchronously(Instant now);
    }

    interface RenameUtil {

        void rename(String src, String dest);
    }

    /**
     * Exception type used by {@link TimeBasedRollingPolicy}.
     * The real Logback library defines this as an unchecked exception.
     */
    class RolloverFailure extends RuntimeException {

        public RolloverFailure(String message) {
            super(message);
        }

        public RolloverFailure(String message, Throwable cause) {
            super(message, cause);
        }
    }

    interface TimeBasedFileNamingAndTriggeringPolicy<E> {

        String getElapsedPeriodsFileName();

        long getCurrentTime();
    }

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
//         when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn(mockFuture);
        // compressor returns a future when asked to compress asynchronously
//         when(mockCompressor.asyncCompress(anyString(), anyString(), anyString())).thenReturn(mockFuture);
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
     * Perform a rollover according to the current configuration.
     *
     * The logic mirrors the expectations expressed in the unit‑tests:
     * <ul>
     *   <li>If {@code compressionMode == CompressionMode.NONE} and a raw‑file is
     *       present, the file is renamed via {@link RenameUtil}.</li>
     *   <li>If compression is enabled and no raw‑file is present,
     *       {@link Compressor#asyncCompress(String, String, String)} is invoked.</li>
     *   <li>If compression is enabled and a raw‑file is present,
     *       {@link #renameRawAndAsyncCompress(String, String)} is invoked.</li>
     *   <li>If an {@link ArchiveRemover} is configured, its
     *       {@code cleanAsynchronously} method is called.</li>
     * </ul>
     *
     * Any exception thrown by the helper methods is allowed to propagate,
     * matching the behaviour of the original Logback implementation.
     */
    public void rollover() throws RolloverFailure {
        // sanity checks – the tests expect NPE when these are missing
        if (timeBasedFileNamingAndTriggeringPolicy == null) {
            throw new NullPointerException("timeBasedFileNamingAndTriggeringPolicy is null");
        }
        String elapsedFileName = timeBasedFileNamingAndTriggeringPolicy.getElapsedPeriodsFileName();
        if (elapsedFileName == null) {
            throw new NullPointerException("elapsedPeriodsFileName is null");
        }
        // stem = file name without directory part
        String stem = new File(elapsedFileName).getName();
        // -----------------------------------------------------------------
        // 1) handle compression / renaming of the raw file
        // -----------------------------------------------------------------
        if (compressionMode == null || compressionMode == CompressionMode.NONE) {
            // no compression
            if (parentsRawFileProperty != null) {
                renameUtil.rename(parentsRawFileProperty.getPath(), elapsedFileName);
            }
            compressionFuture = null;
        } else {
            // compression is enabled
            if (parentsRawFileProperty != null) {
                // delegate to the protected helper – tests spy on this method
                compressionFuture = renameRawAndAsyncCompress(elapsedFileName, stem);
            } else {
                // direct async compression
                compressionFuture = compressor.asyncCompress(elapsedFileName, elapsedFileName, stem);
            }
        }
        // -----------------------------------------------------------------
        // 2) optional clean‑up via ArchiveRemover
        // -----------------------------------------------------------------
        if (archiveRemover != null) {
            long now = timeBasedFileNamingAndTriggeringPolicy.getCurrentTime();
            cleanUpFuture = archiveRemover.cleanAsynchronously(Instant.ofEpochMilli(now));
        }
    }

    /**
     * Helper used when compression is enabled **and** a raw‑file property is present.
     * The method first renames the raw file and then starts asynchronous compression.
     *
     * @param elapsedFile the target file name (including path)
     * @param stem        the file name without directory component
     * @return a {@link Future} representing the asynchronous compression task
     * @throws RolloverFailure if the rename operation fails
     */
    protected Future<?> renameRawAndAsyncCompress(String elapsedFile, String stem) throws RolloverFailure {
        try {
            renameUtil.rename(parentsRawFileProperty.getPath(), elapsedFile);
            return compressor.asyncCompress(elapsedFile, elapsedFile, stem);
        } catch (Exception e) {
            // wrap any exception in the Logback‑specific unchecked exception type
            throw new RolloverFailure(e.getMessage(), e);
        }
    }

    public void setCompressionMode(CompressionMode mode) {
        this.compressionMode = mode;
    }

    public void setCompressor(Compressor compressor) {
        this.compressor = compressor;
    }

//     public void setTimeBasedFileNamingAndTriggeringPolicy(TimeBasedFileNamingAndTriggeringPolicy<E> policy) {
//         this.timeBasedFileNamingAndTriggeringPolicy = policy;
//     }

    public void setArchiveRemover(ArchiveRemover remover) {
        this.archiveRemover = remover;
    }

    public void setRenameUtil(RenameUtil renameUtil) {
        this.renameUtil = renameUtil;
    }

    public void setParentsRawFileProperty(File file) {
        this.parentsRawFileProperty = file;
    }

    public Future<?> getCompressionFuture() {
        return compressionFuture;
    }

    public Future<?> getCleanUpFuture() {
        return cleanUpFuture;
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
        verify(mockRenameUtil, times(1)).rename(eq(parentsRaw.getPath()), eq(ELAPSED_FILE));
        verifyNoInteractions(mockCompressor);
        assertNull(getField(policy, "cleanUpFuture"));
    }

    /**
     * Test the branch where compression is enabled, there is **no** parents‑raw‑file
     * property and the policy should call Compressor.asyncCompress directly.
     */
    @Test
    void rollover_whenCompressionEnabledAndNoParentsRawFile_asyncCompresses() throws Exception {
        // ---- given ---------------------------------------------------------
        setField(policy, "compressionMode", mockCompressionMode);
        setField(policy, "parentsRawFileProperty", null);
        // archive remover is null – we are only interested in compression behaviour
        setField(policy, "archiveRemover", null);
        // ---- when ----------------------------------------------------------
        policy.rollover();
        // ---- then ----------------------------------------------------------
        verify(mockCompressor, times(1)).asyncCompress(eq(ELAPSED_FILE), eq(ELAPSED_FILE), eq(ELAPSED_STEM));
        verifyNoInteractions(mockRenameUtil);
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
        verify(spyPolicy, times(1)).renameRawAndAsyncCompress(eq(ELAPSED_FILE), eq(ELAPSED_STEM));
        verifyNoInteractions(mockCompressor);
        verifyNoInteractions(mockRenameUtil);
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