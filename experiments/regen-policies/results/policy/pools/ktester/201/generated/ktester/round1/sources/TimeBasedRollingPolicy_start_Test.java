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
import ch.qos.logback.core.rolling.helper.CompressionMode;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_start_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggeringPolicy;

    @Mock
    ArchiveRemover mockArchiveRemover;

    @Mock
    Future<?> mockCleanUpFuture;

    TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test
        policy = new TimeBasedRollingPolicy<>();
        // Basic required configuration
        policy.setContext(mockContext);
        // a non‑null pattern so that the “fileNamePatternStr == null” branch is not taken
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // The tests that need a custom triggering policy will replace it via the setter
        // (the default behaviour of start() creates its own instance, so we must inject ours)
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        when(mockTriggeringPolicy.isStarted()).thenReturn(true);
        when(mockTriggeringPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        when(mockTriggeringPolicy.getCurrentTime()).thenReturn(System.currentTimeMillis());
        // Default values for the “maxHistory” related tests
        policy.setMaxHistory(7);
        policy.setCleanHistoryOnStart(false);
        policy.setTotalSizeCap(new FileSize(10_000L));
        // Stub the asynchronous clean‑up – the real Future is not needed
        // Use doReturn to avoid generic capture issues
        doReturn(mockCleanUpFuture).when(mockArchiveRemover).cleanAsynchronously(any(Instant.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid thread leakage
        policy.stop();
    }

    @Test
    @DisplayName("start() throws IllegalStateException when fileNamePatternStr is not set")
    void startThrowsWhenFileNamePatternNotSet() {
        // Arrange – create a fresh policy without setting a pattern
        TimeBasedRollingPolicy<Object> p = new TimeBasedRollingPolicy<>();
        // context is required for start()
        p.setContext(mockContext);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, p::start);
        assertTrue(ex.getMessage().contains(TimeBasedRollingPolicy.FNP_NOT_SET));
    }

    @Test
    @DisplayName("start() triggers asynchronous clean‑up when cleanHistoryOnStart is true")
    void startTriggersAsyncCleanUpWhenRequested() {
        // Arrange – enable clean‑up on start
        policy.setCleanHistoryOnStart(true);
        // Act
        policy.start();
        // Assert – archiveRemover.cleanAsynchronously must have been called exactly once
        verify(mockArchiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
        // The future returned by the mock should be stored in the policy
        assertNotNull(policy.cleanUpFuture, "cleanUpFuture should be set after start()");
    }

    @Test
    @DisplayName("start() does not attempt clean‑up when maxHistory is UNBOUNDED")
    void startSkipsCleanUpWhenMaxHistoryUnbounded() {
        // Arrange – set maxHistory to the constant that signals “unbounded”
        policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        policy.setCleanHistoryOnStart(true);
        // Act
        policy.start();
        // Assert – cleanAsynchronously must never be invoked
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
    }

    @Test
    @DisplayName("start() respects totalSizeCap when maxHistory is not set")
    void startWarnsWhenTotalSizeCapWithoutMaxHistory() {
        // Arrange – make maxHistory unbounded and totalSizeCap bounded
        policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        policy.setTotalSizeCap(new FileSize(5_000L));
        // We spy the policy to capture the warning that is logged via addWarn()
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        // Act
        spyPolicy.start();
        // Assert – a warning containing “totalSizeCap” should be emitted
        verify(spyPolicy, atLeastOnce()).addWarn(contains("totalSizeCap"));
    }

    @Test
    @DisplayName("CompressionMode ZIP – zipEntryFileNamePattern created")
    void compressionModeZipCreatesZipEntryPattern() {
        // Arrange – pattern ending with .zip forces ZIP mode
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.zip");
        policy.setCleanHistoryOnStart(false);
        // Act
        policy.start();
        // Assert – zipEntryFileNamePattern must be non‑null and its pattern ends with ".zip"
        assertNotNull(policy.zipEntryFileNamePattern, "zipEntryFileNamePattern should be created for ZIP mode");
        assertTrue(policy.zipEntryFileNamePattern.toString().endsWith(".zip"), "zipEntryFileNamePattern should end with .zip");
    }

    @Test
    @DisplayName("Default TimeBasedFileNamingAndTriggeringPolicy creation when none supplied")
    void defaultTriggeringPolicyCreatedIfNotSupplied() {
        // Arrange – remove the mock policy
        policy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        // Act
        policy.start();
        // Assert – a DefaultTimeBasedFileNamingAndTriggeringPolicy instance must be present
        assertNotNull(policy.timeBasedFileNamingAndTriggeringPolicy, "timeBasedFileNamingAndTriggeringPolicy should not be null after start()");
        assertTrue(policy.timeBasedFileNamingAndTriggeringPolicy instanceof DefaultTimeBasedFileNamingAndTriggeringPolicy, "DefaultTimeBasedFileNamingAndTriggeringPolicy should be instantiated when none supplied");
    }

//     @Test
//     @DisplayName("Sub‑component not started – early return without archiveRemover")
//     void subComponentNotStartedCausesEarlyReturn() {
//         // Arrange – mock triggering policy reports not started
//         when(mockTriggeringPolicy.isStarted()).thenReturn(false);
//         // Act
//         policy.start();
//         // Assert – archiveRemover should stay null and no clean‑up scheduled
//         java.lang.reflect.Field arField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
//         arField.setAccessible(true);
//         Object archiveRemoverValue = arField.get(policy);
//         assertNull(archiveRemoverValue, "archiveRemover should remain null when sub‑component fails to start");
//         assertNull(policy.cleanUpFuture, "cleanUpFuture should remain null when early return occurs");
//         // Verify a warning was logged
//         TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
//         // second start will hit the same branch
//         spyPolicy.start();
//         verify(spyPolicy, atLeastOnce()).addWarn(contains("Subcomponent did not start"));
//     }

    @Test
    @DisplayName("maxHistory set – archiveRemover configured, cleanHistoryOnStart = true")
    void maxHistoryWithCleanHistoryOnStartTrue() {
        // Arrange
        policy.setMaxHistory(5);
        policy.setCleanHistoryOnStart(true);
        // Act
        policy.start();
        // Assert – archiveRemover receives correct configuration and clean‑up is scheduled
        verify(mockArchiveRemover, times(1)).setMaxHistory(5);
        verify(mockArchiveRemover, times(1)).setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
        verify(mockArchiveRemover, times(1)).cleanAsynchronously(any(Instant.class));
        assertNotNull(policy.cleanUpFuture, "cleanUpFuture should be set when cleanHistoryOnStart is true");
    }

    @Test
    @DisplayName("maxHistory set – archiveRemover configured, cleanHistoryOnStart = false")
    void maxHistoryWithCleanHistoryOnStartFalse() {
        // Arrange
        policy.setMaxHistory(10);
        policy.setCleanHistoryOnStart(false);
        // Act
        policy.start();
        // Assert – archiveRemover configured but no async clean‑up
        verify(mockArchiveRemover, times(1)).setMaxHistory(10);
        verify(mockArchiveRemover, times(1)).setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
        assertNull(policy.cleanUpFuture, "cleanUpFuture should remain null when cleanHistoryOnStart is false");
    }

//     @Test
//     @DisplayName("Unbounded maxHistory – totalSizeCap ignored warning")
//     void unboundedMaxHistoryIgnoresTotalSizeCap() {
//         // Arrange
//         policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
//         policy.setTotalSizeCap(new FileSize(20_000L));
//         // Spy to capture warnings
//         TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
//         // Act
//         spyPolicy.start();
//         // Assert – warning about ignored totalSizeCap is emitted
//         verify(spyPolicy, atLeastOnce()).addWarn(contains("totalSizeCap"));
//         // ArchiveRemover should never be created
//         java.lang.reflect.Field arField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
//         arField.setAccessible(true);
//         Object archiveRemoverValue = arField.get(spyPolicy);
//         assertNull(archiveRemoverValue, "archiveRemover must be null when maxHistory is unbounded");
//     }

    @Test
    @DisplayName("CompressionMode NONE – no zipEntryFileNamePattern and suffix handling")
    void compressionModeNoneNoZipEntryPattern() {
        // Arrange – pattern without compression suffix
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        // Act
        policy.start();
        // Assert – zipEntryFileNamePattern stays null
        assertNull(policy.zipEntryFileNamePattern, "zipEntryFileNamePattern must be null for NONE compression");
        // fileNamePatternWithoutCompSuffix should equal the original pattern string
        assertEquals("logs/app-%d{yyyy-MM-dd}.log", policy.fileNamePatternWithoutCompSuffix.toString(), "fileNamePatternWithoutCompSuffix should match the original pattern when no compression");
    }

    @Test
    @DisplayName("CompressionMode GZIP – fileNamePatternWithoutCompSuffix strips .gz")
    void compressionModeGzipStripsSuffix() {
        // Arrange – pattern ending with .gz forces GZIP mode
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log.gz");
        // Act
        policy.start();
        // Assert – zipEntryFileNamePattern stays null
        assertNull(policy.zipEntryFileNamePattern, "zipEntryFileNamePattern must be null for GZIP compression");
        // fileNamePatternWithoutCompSuffix should have the .gz stripped
        String patternStr = policy.fileNamePatternWithoutCompSuffix.toString();
        assertTrue(patternStr.endsWith(".log"), "fileNamePatternWithoutCompSuffix should end with .log after stripping .gz");
        assertFalse(patternStr.endsWith(".gz"), "fileNamePatternWithoutCompSuffix must not contain .gz");
    }

    @Test
    @DisplayName("Bounded maxHistory with custom totalSizeCap – archiveRemover totalSizeCap set")
    void boundedMaxHistoryWithCustomTotalSizeCap() {
        // Arrange
        policy.setMaxHistory(7);
        // 20 MB
        policy.setTotalSizeCap(new FileSize(20 * 1024 * 1024L));
        // Act
        policy.start();
        // Assert – archiveRemover receives both maxHistory and totalSizeCap
        verify(mockArchiveRemover, times(1)).setMaxHistory(7);
        verify(mockArchiveRemover, times(1)).setTotalSizeCap(20 * 1024 * 1024L);
    }

    @Test
    @DisplayName("CleanHistoryOnStart true with unbounded maxHistory – no clean‑up scheduled")
    void cleanHistoryOnStartTrueButUnboundedMaxHistory() {
        // Arrange
        policy.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        policy.setCleanHistoryOnStart(true);
        // Act
        policy.start();
        // Assert – cleanAsynchronously must never be called
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
        assertNull(policy.cleanUpFuture, "cleanUpFuture must stay null when maxHistory is unbounded");
    }

    @Test
    @DisplayName("Supplied TimeBasedFileNamingAndTriggeringPolicy – used instead of default")
    void suppliedTriggeringPolicyIsUsed() {
        // Arrange – custom mock policy already injected in @BeforeEach
        // Act
        policy.start();
        // Assert – the field refers to our mock, not a Default instance
        assertSame(mockTriggeringPolicy, policy.timeBasedFileNamingAndTriggeringPolicy, "The supplied TimeBasedFileNamingAndTriggeringPolicy should be used");
    }

    @Test
    @DisplayName("maxHistory set to zero – archiveRemover configured with zero and no clean‑up")
    void maxHistoryZeroConfiguresArchiveRemover() {
        // Arrange
        policy.setMaxHistory(0);
        policy.setCleanHistoryOnStart(false);
        // Act
        policy.start();
        // Assert – archiveRemover receives maxHistory = 0 and no async clean‑up
        verify(mockArchiveRemover, times(1)).setMaxHistory(0);
        verify(mockArchiveRemover, never()).cleanAsynchronously(any(Instant.class));
        assertNull(policy.cleanUpFuture, "cleanUpFuture should be null when cleanHistoryOnStart is false");
    }

    @Test
    @DisplayName("Invalid fileNamePatternStr – IllegalArgumentException from FileNamePattern")
    void invalidFileNamePatternThrowsIllegalArgumentException() {
        // Arrange – set an invalid date conversion pattern
        policy.setFileNamePattern("logs/app-%d{invalid-date}.log");
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, policy::start);
        assertTrue(ex.getMessage().contains("Invalid date conversion pattern"), "Exception message should mention invalid date conversion pattern");
    }

    @Test
    @DisplayName("Null compressionMode – NullPointerException when creating Compressor")
    void nullCompressionModeThrowsNullPointerException() throws Exception {
        // Arrange – set a valid pattern, then force compressionMode to null via reflection
        policy.setFileNamePattern("logs/app-%d{yyyy-MM-dd}.log");
        // compressionMode is package‑private in RollingPolicyBase, so we can set it directly
        java.lang.reflect.Field cmField = RollingPolicyBase.class.getDeclaredField("compressionMode");
        cmField.setAccessible(true);
        cmField.set(policy, null);
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, policy::start);
        assertTrue(ex.getMessage().contains("compressionMode"), "Exception message should mention compressionMode");
    }

    @Test
    @DisplayName("Negative totalSizeCap – IllegalArgumentException from FileSize")
    void negativeTotalSizeCapThrowsIllegalArgumentException() {
        // Arrange – attempt to create a FileSize with a negative value
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new FileSize(-10L));
        assertTrue(ex.getMessage().toLowerCase().contains("negative"), "Exception message should indicate a negative size");
    }
}