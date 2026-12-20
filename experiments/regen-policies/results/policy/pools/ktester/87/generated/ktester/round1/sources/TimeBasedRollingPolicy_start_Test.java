package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Instant;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.*;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_start_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Context mockContext;

    @Mock
    TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    ArchiveRemover mockArchiveRemover;

    @Mock
    Future<?> mockFuture;

    // --------------------------------------------------------------------- //
    TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test.
        policy = new TimeBasedRollingPolicy<>();
        // The parent class (RollingPolicyBase) expects a Context.
        policy.setContext(mockContext);
        // policy does not abort early. Individual tests can override this.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        // The default triggering policy is replaced by the mock.
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        // Re‑initialise to ensure a clean state (the previous lines are kept for clarity).
        policy = new TimeBasedRollingPolicy<>();
        policy.setContext(mockContext);
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        policy.stop();
        // Ensure a clean state for the next test.
        policy.stop();
    }

    @Test
    void startFailsWhenFileNamePatternIsNotSet() {
        // Arrange – remove the pattern that was set in @BeforeEach.
        policy.setFileNamePattern(null);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start, "Expected start() to throw when fileNamePattern is not configured");
        assertTrue(ex.getMessage().contains(TimeBasedRollingPolicy.FNP_NOT_SET));
    }

    @Test
    void startConfiguresArchiveRemoverWhenMaxHistoryIsSet() {
        // Arrange
        int maxHistory = 7;
        policy.setMaxHistory(maxHistory);
        // we only verify configuration, not async clean
        policy.setCleanHistoryOnStart(false);
        // Mock the triggering policy to behave like a started component and to
        // provide the ArchiveRemover mock.
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        // Act
        policy.start();
        // Assert – the policy should be marked as started.
        assertTrue(policy.isStarted(), "Policy should be started after successful start()");
        // Verify that the ArchiveRemover received the correct configuration.
        verify(mockArchiveRemover).setMaxHistory(maxHistory);
        verify(mockArchiveRemover).setTotalSizeCap(policy.totalSizeCap.getSize());
        // Since cleanHistoryOnStart is false, cleanAsynchronously must NOT be called.
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
    }

//     @Test
//     void startTriggersAsynchronousCleanWhenCleanHistoryOnStartIsTrue() {
//         // Arrange
//         int maxHistory = 5;
//         policy.setMaxHistory(maxHistory);
//         policy.setCleanHistoryOnStart(true);
//         policy.setTotalSizeCap(FileSize.valueOf("10MB"));
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
//         when(mockArchiveRemover.cleanAsynchronously(any(Instant.class))).thenReturn(mockFuture);
//         // Act
//         policy.start();
//         // Assert – policy is started.
//         assertTrue(policy.isStarted(), "Policy should be started after successful start()");
//         // Verify configuration of the ArchiveRemover.
//         verify(mockArchiveRemover).setMaxHistory(maxHistory);
//         verify(mockArchiveRemover).setTotalSizeCap(policy.totalSizeCap.getSize());
//         // Verify that asynchronous clean‑up was requested.
//         verify(mockArchiveRemover).cleanAsynchronously(any(Instant.class));
//     }

    @Test
    void startDoesNotConfigureArchiveRemoverWhenMaxHistoryIsUnbounded() {
        // Arrange – keep the default UNBOUNDED_HISTORY.
        // should be ignored because maxHistory is unbounded
        policy.setCleanHistoryOnStart(true);
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        // No ArchiveRemover should be obtained in this scenario.
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        // Act
        policy.start();
        // Assert – policy is started.
        assertTrue(policy.isStarted(), "Policy should be started even when maxHistory is unbounded");
        // Verify that ArchiveRemover was never touched.
        verify(mockTriggeringPolicy, never()).getArchiveRemover();
        verify(mockArchiveRemover, never()).setMaxHistory(anyInt());
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
    }

    @Test
    void startCreatesZipEntryPatternWhenCompressionModeIsZIP() throws Exception {
        // ZIP compression is triggered by a ".zip" suffix.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.zip");
        // Mock the triggering policy to behave normally.
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        policy.start();
        // Access the protected field zipEntryFilePattern via reflection.
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFilePattern");
        zipField.setAccessible(true);
        FileNamePattern zipPattern = (FileNamePattern) zipField.get(policy);
        assertNotNull(zipPattern, "zipEntryFilePattern must be created for ZIP compression");
        // The exact transformation is internal; we only assert that the pattern
        // string differs from the original (it must be a ZIP‑compatible entry name).
        assertNotEquals("log-%d{yyyy-MM-dd}.zip", zipPattern.getPattern(), "zipEntryFilePattern should be transformed for ZIP entries");
    }

    @Test
    void startDoesNotCreateZipEntryPatternWhenCompressionModeIsNotZIP() throws Exception {
        // GZIP compression is triggered by a ".gz" suffix.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.gz");
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        policy.start();
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFilePattern");
        zipField.setAccessible(true);
        FileNamePattern zipPattern = (FileNamePattern) zipField.get(policy);
        assertNull(zipPattern, "zipEntryFilePattern must remain null when compression is not ZIP");
    }

    @Test
    void startInitialisesDefaultTriggeringPolicyWhenNoneProvided() throws Exception {
        // Remove the mock and let the policy create the default implementation.
        policy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        // No special mocking required – the default policy works with the mocks we have.
        policy.start();
        TimeBasedFileNamingAndTriggeringPolicy<?> tp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull(tp, "Triggering policy must be non‑null after start()");
        assertTrue(tp.getClass().getSimpleName().contains("DefaultTimeBasedFileNamingAndTriggeringPolicy"), "Default implementation should be used when none is supplied");
        // The default policy must have been started.
        assertTrue(tp.isStarted(), "Default triggering policy should be started");
    }

    @Test
    void startExitsEarlyWhenSubcomponentFailsToStart() throws Exception {
        // Simulate a sub‑component that reports not started.
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        // keep real start()
        doCallRealMethod().when(mockTriggeringPolicy).start();
        // after start() it reports false
        when(mockTriggeringPolicy.isStarted()).thenReturn(false);
        policy.start();
        // Because of the early return, the TimeBasedRollingPolicy itself must not be started.
        assertFalse(policy.isStarted(), "Policy should not be marked as started when sub‑component fails");
        // ArchiveRemover must never have been obtained.
        verify(mockTriggeringPolicy, never()).getArchiveRemover();
        // Using reflection we also verify that the internal archiveRemover field stays null.
        Field arField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        arField.setAccessible(true);
        assertNull(arField.get(policy), "archiveRemover field must remain null on early exit");
    }

    @Test
    void startIgnoresTotalSizeCapWhenMaxHistoryIsUnbounded_andLogsWarning() throws Exception {
        // Bounded totalSizeCap but default UNBOUNDED maxHistory.
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        // No ArchiveRemover will be requested.
        policy.start();
        // Verify that getArchiveRemover() was never called (hence totalSizeCap ignored).
        verify(mockTriggeringPolicy, never()).getArchiveRemover();
        // The policy should still be started.
        assertTrue(policy.isStarted(), "Policy should start even when totalSizeCap is ignored");
    }

    @Test
    void startDoesNotLogWarningWhenBothMaxHistoryAndTotalSizeCapAreUnbounded() throws Exception {
        // Both values are already the defaults (UNBOUNDED).
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        policy.start();
        // No interaction with ArchiveRemover expected.
        verify(mockTriggeringPolicy, never()).getArchiveRemover();
        assertTrue(policy.isStarted(), "Policy should start without warnings");
    }

    @Test
    void startUsesCustomTriggeringPolicyAndConfiguresArchiveRemover() throws Exception {
        // The mockTriggeringPolicy is already injected in @BeforeEach.
        policy.setMaxHistory(3);
        policy.setCleanHistoryOnStart(false);
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        policy.start();
        // Verify that the custom instance was used (i.e., no default was created).
        assertSame(mockTriggeringPolicy, policy.getTimeBasedFileNamingAndTriggeringPolicy(), "Custom triggering policy must be retained");
        // Verify that the mock's start() was invoked exactly once.
        verify(mockTriggeringPolicy, times(1)).start();
        // Verify ArchiveRemover configuration.
        verify(mockArchiveRemover).setMaxHistory(3);
        verify(mockArchiveRemover).setTotalSizeCap(policy.totalSizeCap.getSize());
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
    }

    @Test
    void startConfiguresArchiveRemoverWithBoundedTotalSizeCapWhenMaxHistoryIsFinite() throws Exception {
        policy.setMaxHistory(7);
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        policy.setCleanHistoryOnStart(false);
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        policy.start();
        verify(mockArchiveRemover).setMaxHistory(7);
        // 10 MB in bytes
        verify(mockArchiveRemover).setTotalSizeCap(10L * 1024 * 1024);
        // No warning about ignored totalSizeCap – we simply ensure cleanAsynchronously not called.
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
    }

    @Test
    void startDoesNotInvokeCleanAsynchronouslyWhenMaxHistoryIsUnboundedEvenIfCleanFlagIsTrue() throws Exception {
        // flag true but maxHistory unbounded
        policy.setCleanHistoryOnStart(true);
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        // ArchiveRemover must never be requested.
        policy.start();
        verify(mockTriggeringPolicy, never()).getArchiveRemover();
        // Also ensure internal cleanUpFuture stays null.
        Field cfField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cfField.setAccessible(true);
        assertNull(cfField.get(policy), "cleanUpFuture must remain null when maxHistory is unbounded");
    }

    @Test
    void startHandlesCompressionModeNoneCorrectly() throws Exception {
        // No compression suffix – should result in CompressionMode.NONE.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        policy.start();
        // Verify compression mode via reflection (protected field in parent).
        Field compField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        compField.setAccessible(true);
        CompressionMode mode = (CompressionMode) compField.get(policy);
        assertEquals(CompressionMode.NONE, mode, "Compression mode must be NONE when no suffix is present");
        // zipEntryFilePattern must stay null.
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFilePattern");
        zipField.setAccessible(true);
        assertNull(zipField.get(policy), "zipEntryFilePattern must be null for NONE compression");
        // fileNamePatternWithoutCompSuffix must be identical to the original pattern.
        Field wcsField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        wcsField.setAccessible(true);
        FileNamePattern wcs = (FileNamePattern) wcsField.get(policy);
        assertEquals("log-%d{yyyy-MM-dd}.log", wcs.getPattern(), "fileNamePatternWithoutCompSuffix should equal the original pattern when no compression");
    }

    @Test
    void startAssignsContextToRenameUtil() throws Exception {
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        policy.start();
        // Access the private renameUtil field.
        Field renameField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameField.setAccessible(true);
        RenameUtil renameUtil = (RenameUtil) renameField.get(policy);
        // RenameUtil exposes its context via the protected getter in ContextAwareBase.
        Field ctxField = RenameUtil.class.getSuperclass().getDeclaredField("context");
        ctxField.setAccessible(true);
        Context ctxInRenameUtil = (Context) ctxField.get(renameUtil);
        assertSame(mockContext, ctxInRenameUtil, "RenameUtil must receive the same Context as the policy");
    }

    @Test
    void archiveRemoverRemainsNullWhenMaxHistoryIsUnbounded() throws Exception {
        // Ensure maxHistory stays at its default UNBOUNDED value.
        policy.setCleanHistoryOnStart(false);
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        policy.start();
        // Verify internal field.
        Field arField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        arField.setAccessible(true);
        assertNull(arField.get(policy), "archiveRemover must stay null when maxHistory is UNBOUNDED");
    }
}