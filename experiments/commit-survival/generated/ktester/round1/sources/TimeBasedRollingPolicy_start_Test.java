package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Instant;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.util.FileSize;
import java.lang.reflect.Field;
import ch.qos.logback.core.util.FileSize;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_start_Test {

    /**
     * The policy under test – we use a raw type to avoid dealing with generics.
     */
    private TimeBasedRollingPolicy<Object> policy;

    @Mock
    private Context mockContext;

    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy;

    @Mock
    private ArchiveRemover mockArchiveRemover;

    @Mock
    private Future<?> mockFuture;

    @BeforeEach
    void setupBeforeEach() {
        policy = new TimeBasedRollingPolicy<>();
        policy.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * When the mandatory {@code fileNamePatternStr} is not supplied,
     * {@code start()} must throw an {@link IllegalStateException}
     * containing the constant {@code FNP_NOT_SET}.
     */
    @Test
    void start_withoutFileNamePattern_throwsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected start() to fail when fileNamePatternStr is not set");
        assertTrue(ex.getMessage().contains(TimeBasedRollingPolicy.FNP_NOT_SET), "Exception message should contain the FNP_NOT_SET constant");
    }

    /**
     * Verify that when a valid file name pattern is supplied together with
     * a bounded {@code maxHistory} and {@code cleanHistoryOnStart=true},
     * the {@link ArchiveRemover} receives the correct configuration and the
     * asynchronous clean‑up is triggered.
     */
    @Test
    void start_withFileNamePatternAndMaxHistory_configuresArchiveRemover() {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        when(mockNamingPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        when(mockNamingPolicy.getCurrentTime()).thenReturn(Instant.EPOCH.toEpochMilli());
        Mockito.<Future<?>>when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn(mockFuture);
        policy.start();
        verify(mockArchiveRemover).setMaxHistory(3);
        verify(mockArchiveRemover).setTotalSizeCap(10L * 1024L * 1024L);
        verify(mockArchiveRemover).cleanAsynchronously(eq(Instant.EPOCH));
        assertTrue(policy.isStarted(), "Policy should be started after successful start()");
    }

    /**
     * CompressionMode ZIP with cleanHistoryOnStart = true.
     * Verifies zipEntryFileNamePattern creation, ArchiveRemover configuration
     * and asynchronous cleanup scheduling.
     */
    @Test
    void start_zipCompression_cleanHistoryTrue_configuresAll() throws Exception {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.zip";
        policy.setFileNamePattern(pattern);
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(true);
        policy.setTotalSizeCap(FileSize.valueOf("15MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        when(mockNamingPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        when(mockNamingPolicy.getCurrentTime()).thenReturn(Instant.EPOCH.toEpochMilli());
        Mockito.<Future<?>>when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn(mockFuture);
        policy.start();
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFileNamePattern");
        zipField.setAccessible(true);
        assertNotNull(zipField.get(policy), "zipEntryFileNamePattern should be created for ZIP mode");
        Field cleanFutureField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanFutureField.setAccessible(true);
        Future<?> storedFuture = (Future<?>) cleanFutureField.get(policy);
        assertSame(mockFuture, storedFuture, "cleanUpFuture should hold the Future returned by ArchiveRemover");
        verify(mockArchiveRemover).setMaxHistory(3);
        verify(mockArchiveRemover).setTotalSizeCap(15L * 1024L * 1024L);
        verify(mockArchiveRemover).cleanAsynchronously(eq(Instant.EPOCH));
    }

    /**
     * CompressionMode NONE with cleanHistoryOnStart = false.
     * Ensures no zipEntryFileNamePattern, no async cleanup and proper ArchiveRemover config.
     */
    @Test
    void start_noneCompression_cleanHistoryFalse_configuresArchiveRemoverOnly() throws Exception {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        policy.setMaxHistory(5);
        policy.setCleanHistoryOnStart(false);
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        // The naming policy must still start successfully.
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        // No need to stub getArchiveRemover() – it should never be called.
        when(mockNamingPolicy.getCurrentTime()).thenReturn(Instant.now().toEpochMilli());
        policy.start();
        // ZIP specific field must stay null.
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFileNamePattern");
        zipField.setAccessible(true);
        assertNull(zipField.get(policy), "zipEntryFileNamePattern must NOT be created for NONE compression");
        // cleanUpFuture must stay null.
        Field cleanFutureField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanFutureField.setAccessible(true);
        assertNull(cleanFutureField.get(policy), "cleanUpFuture must be null when cleanHistoryOnStart is false");
        // Verify that ArchiveRemover was never obtained.
        verify(mockNamingPolicy, never()).getArchiveRemover();
    }

    /**
     * Subcomponent (TimeBasedFileNamingAndTriggeringPolicy) fails to start.
     * The method should return early without configuring ArchiveRemover.
     */
    @Test
    void start_subcomponentFailsToStart_returnsEarly() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(10);
        policy.setCleanHistoryOnStart(false);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(false);
        policy.start();
        assertFalse(policy.isStarted(), "Policy should not be started when sub‑component fails");
        verify(mockNamingPolicy, never()).getArchiveRemover();
    }

    /**
     * Unbounded maxHistory with a bounded totalSizeCap – the totalSizeCap
     * must be ignored and a warning logged.
     */
    @Test
    void start_unboundedMaxHistory_boundedTotalSizeCap_ignoresCap() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        policy.start();
        verify(mockNamingPolicy, never()).getArchiveRemover();
        assertTrue(policy.isStarted(), "Policy should start even when totalSizeCap is ignored");
    }

    /**
     * Unbounded maxHistory with unbounded totalSizeCap – no warning should be emitted.
     */
    @Test
    void start_unboundedMaxHistory_unboundedTotalSizeCap_noWarning() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        policy.setTotalSizeCap(FileSize.valueOf(Long.toString(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP)));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        policy.start();
        verify(mockNamingPolicy, never()).getArchiveRemover();
        assertTrue(policy.isStarted());
    }

    /**
     * CompressionMode GZIP with bounded maxHistory and cleanHistoryOnStart = false.
     * Checks that a compressor is created with GZIP mode, zipEntryFileNamePattern
     * is NOT created, and ArchiveRemover is configured correctly.
     */
    @Test
    void start_gzipCompression_boundedMaxHistory_cleanHistoryFalse() throws Exception {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
        policy.setFileNamePattern(pattern);
        policy.setMaxHistory(4);
        policy.setCleanHistoryOnStart(false);
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        when(mockNamingPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        when(mockNamingPolicy.getCurrentTime()).thenReturn(Instant.now().toEpochMilli());
        policy.start();
        // Verify compression mode via the private compressor field.
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        Object compressor = compressorField.get(policy);
        assertNotNull(compressor, "Compressor should be instantiated");
        // The Compressor class has a compressionMode field; check its name.
        Field modeField = compressor.getClass().getDeclaredField("compressionMode");
        modeField.setAccessible(true);
        CompressionMode mode = (CompressionMode) modeField.get(compressor);
        // Logback's enum uses GZ for the gzip mode.
        assertEquals(CompressionMode.GZ, mode, "Compressor must be configured for GZIP (GZ enum constant)");
        // ZIP specific pattern must stay null.
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFileNamePattern");
        zipField.setAccessible(true);
        assertNull(zipField.get(policy), "zipEntryFileNamePattern must NOT be created for GZIP");
        // No archive remover interaction because clean‑up is disabled.
        verify(mockNamingPolicy, never()).getArchiveRemover();
    }

    /**
     * CompressionMode NONE with cleanHistoryOnStart = true and bounded maxHistory.
     * Ensures asynchronous cleanup is scheduled even without compression.
     */
    @Test
    void start_noneCompression_cleanHistoryTrue_schedulesCleanup() throws Exception {
        String pattern = "logs/app-%d{yyyy-MM-dd}.log";
        policy.setFileNamePattern(pattern);
        policy.setMaxHistory(2);
        policy.setCleanHistoryOnStart(true);
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        when(mockNamingPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        when(mockNamingPolicy.getCurrentTime()).thenReturn(Instant.EPOCH.toEpochMilli());
        Mockito.<Future<?>>when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn(mockFuture);
        policy.start();
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFileNamePattern");
        zipField.setAccessible(true);
        assertNull(zipField.get(policy));
        verify(mockArchiveRemover).cleanAsynchronously(eq(Instant.EPOCH));
        Field cleanFutureField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanFutureField.setAccessible(true);
        Future<?> stored = (Future<?>) cleanFutureField.get(policy);
        assertSame(mockFuture, stored);
    }

    /**
     * cleanHistoryOnStart = true but maxHistory is UNBOUNDED – no cleanup should be scheduled.
     */
    @Test
    void start_cleanHistoryTrue_unboundedMaxHistory_noCleanup() throws Exception {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        policy.setCleanHistoryOnStart(true);
        policy.setTotalSizeCap(FileSize.valueOf("15MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        policy.start();
        verify(mockNamingPolicy, never()).getArchiveRemover();
        Field cleanFutureField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanFutureField.setAccessible(true);
        assertNull(cleanFutureField.get(policy));
    }

    /**
     * Custom TimeBasedFileNamingAndTriggeringPolicy throws RuntimeException from start().
     * The exception must propagate out of TimeBasedRollingPolicy.start().
     */
    @Test
    void start_customNamingPolicyThrowsException_propagates() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        doThrow(new RuntimeException("boom")).when(mockNamingPolicy).start();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> policy.start(), "Exception from sub‑policy should propagate");
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Invalid file name pattern throws IllegalArgumentException from FileNamePattern constructor.
     */
    @Test
    void start_invalidFileNamePattern_throwsIllegalArgumentException() {
        policy.setFileNamePattern("logs/invalid-%%{yyyy-MM-dd}.log");
        assertThrows(IllegalArgumentException.class, () -> policy.start(), "Malformed pattern must cause IllegalArgumentException");
        // No further assertion on the message – the exact wording is implementation‑dependent.
    }

    /**
     * Negative maxHistory should cause IllegalArgumentException from ArchiveRemover.setMaxHistory().
     */
    @Test
    void start_negativeMaxHistory_throwsIllegalArgumentException() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        policy.setMaxHistory(-3);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        when(mockNamingPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        doThrow(new IllegalArgumentException("maxHistory must be >= 0")).when(mockArchiveRemover).setMaxHistory(-3);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> policy.start(), "Negative maxHistory must be rejected");
        assertEquals("maxHistory must be >= 0", ex.getMessage());
    }

    /**
     * Negative totalSizeCap causes FileSize constructor to throw IllegalArgumentException.
     */
    @Test
    void start_negativeTotalSizeCap_throwsIllegalArgumentException() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        assertThrows(IllegalArgumentException.class, () -> policy.setTotalSizeCap(FileSize.valueOf("-10MB")), "Negative totalSizeCap must be rejected by FileSize");
    }

    /**
     * Unrecognized compression suffix leads to NullPointerException when
     * Compressor.computeFileNameStrWithoutCompSuffix is called with a null compressionMode.
     */
    @Test
    void start_unrecognizedCompressionSuffix_throwsNullPointerException() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.unknown");
        NullPointerException ex = assertThrows(NullPointerException.class, () -> policy.start(), "Unknown suffix should cause NPE");
        // Message is not guaranteed; we only assert the type.
    }

    /**
     * ArchiveRemover.cleanAsynchronously throws RuntimeException – the exception must propagate.
     */
    @Test
    void start_archiveRemoverCleanAsyncThrowsRuntimeException_propagates() {
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        policy.setMaxHistory(2);
        policy.setCleanHistoryOnStart(true);
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        when(mockNamingPolicy.isStarted()).thenReturn(true);
        when(mockNamingPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        when(mockNamingPolicy.getCurrentTime()).thenReturn(Instant.EPOCH.toEpochMilli());
        Mockito.<Future<?>>when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenThrow(new RuntimeException("cleanup failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> policy.start(), "Exception from cleanAsynchronously must propagate");
        assertEquals("cleanup failed", ex.getMessage());
    }
}
