package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_Test {

    // ----- shared fixtures -------------------------------------------------
    Context context;

    RollingFileAppender<Object> rfa;

    TimeBasedRollingPolicy<Object> tbrp;

    DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> timeBasedFNATP;

    @BeforeEach
    void setupBeforeEach() {
        // initialise core Logback objects
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        tbrp = new TimeBasedRollingPolicy<>();
        timeBasedFNATP = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // set the same Context for everything
        rfa.setContext(context);
        tbrp.setContext(context);
        timeBasedFNATP.setContext(context);
        // wire the components together (exactly as Logback does)
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(timeBasedFNATP);
        timeBasedFNATP.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the components to release any resources they may hold
        timeBasedFNATP.stop();
        tbrp.stop();
        rfa.stop();
    }

    static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of("log-%d{yyyy-MM-dd}.txt", ZonedDateTime.of(2023, 9, 1, 0, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli(), "log-2023-09-01.txt"));
    }

    /**
     * Utility to set a private/protected field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    // ----- tests -----------------------------------------------------------
    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_returnsExpectedFileName() {
        // Given – a file name pattern that contains a compression suffix
        String pattern = "logs/app-%d{yyyy-MM-dd}.log.zip";
        tbrp.setFileNamePattern(pattern);
        // prepares the pattern converters (including the one without compression)
        tbrp.start();
        // And – a deterministic instant (2023‑03‑01 12:00:00 UTC)
        long timestamp = ZonedDateTime.of(2023, 3, 1, 12, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli();
        // When – we manually set the internal date for the current period
        timeBasedFNATP.setDateInCurrentPeriod(timestamp);
        // Then – the method should return the file name without the compression suffix
        String actual = timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("logs/app-2023-03-01.log", actual);
    }

    @Test
    void getCurrentPeriodsFileNameWithoutCompressionSuffix_whenPatternHasNoCompressionSuffix() {
        // Given – a pattern without any compression suffix
        String pattern = "logs/app-%d{yyyyMMdd}.log";
        tbrp.setFileNamePattern(pattern);
        tbrp.start();
        long timestamp = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC")).toInstant().toEpochMilli();
        timeBasedFNATP.setDateInCurrentPeriod(timestamp);
        // When – the method is invoked
        String actual = timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        // Then – the result should be identical to the full pattern conversion
        assertEquals("logs/app-20221231.log", actual);
    }

//     @Test
//     void getCurrentPeriodsFileNameWithoutCompressionSuffix_reportsErrorIfPolicyNotStarted() {
//         // Given – a pattern but the rolling policy has NOT been started
//         String pattern = "logs/app-%d{yyyy-MM-dd}.log.gz";
//         tbrp.setFileNamePattern(pattern);
//         // The internal FileNamePattern must be non‑null so that start() does not NPE.
//         // We create it manually (the policy is still considered “not started”).
//         Field fpField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
//         fpField.setAccessible(true);
//         fpField.set(tbrp, new FileNamePattern(pattern, context));
//         // When – we start the FNATP (which will notice that tbrp is not started)
//         timeBasedFNATP.setTimeBasedRollingPolicy(tbrp);
//         timeBasedFNATP.start();
//         // Then – an error should have been recorded and the policy is not error‑free.
//         assertFalse(timeBasedFNATP.isErrorFree());
//         boolean found = context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("not started"));
//         assertTrue(found, "Expected an error status indicating the policy was not started");
//     }

    /**
     * Normal operation – already covered, but kept for completeness with a parameterised source.
     */
    @ParameterizedTest(name = "{index} => pattern={0}, instant={1}, expected={2}")
    @MethodSource("normalOperationProvider")
    void normalOperation(String pattern, long instantMillis, String expected) {
        tbrp.setFileNamePattern(pattern);
        tbrp.start();
        timeBasedFNATP.setDateInCurrentPeriod(instantMillis);
        String actual = timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Error handling – missing TimeBasedRollingPolicy (tbrp == null)")
    void missingTimeBasedRollingPolicy_throwsNPE() throws Exception {
        // Create a fresh policy instance and force its tbrp field to null via reflection.
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(context);
        policy.setDateInCurrentPeriod(System.currentTimeMillis());
        // Use reflection to set the protected field `tbrp` to null.
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(policy, null);
        // The method should throw NPE when it tries to dereference tbrp.
        assertThrows(NullPointerException.class, policy::getCurrentPeriodsFileNameWithoutCompressionSuffix, "Expected NPE when tbrp is null");
    }

    @Test
    @DisplayName("Error handling – missing dateInCurrentPeriod (null)")
    void missingDateInCurrentPeriod_throwsNPE() throws Exception {
        // Normal policy with a valid pattern
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        tbrp.start();
        // Ensure dateInCurrentPeriod stays null (do NOT call setDateInCurrentPeriod)
        // Expect NPE because the underlying FileNamePattern will receive a null Instant.
        assertThrows(NullPointerException.class, () -> timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Expected NPE when dateInCurrentPeriod is null");
    }

    @Test
    @DisplayName("Error handling – missing fileNamePatternWithoutCompSuffix")
    void missingFileNamePatternWithoutCompSuffix_throwsNPE() throws Exception {
        // Mock a TimeBasedRollingPolicy where the internal FileNamePattern is null.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockPolicy = mock(TimeBasedRollingPolicy.class);
        // Use reflection to set the field `fileNamePatternWithoutCompSuffix` to null.
        Field fnField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fnField.setAccessible(true);
        fnField.set(mockPolicy, null);
        // Wire the mock into the FNATP instance.
        timeBasedFNATP.setTimeBasedRollingPolicy(mockPolicy);
        // Set a valid date so that the only failure point is the missing pattern.
        timeBasedFNATP.setDateInCurrentPeriod(System.currentTimeMillis());
        assertThrows(NullPointerException.class, () -> timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Expected NPE when fileNamePatternWithoutCompSuffix is null");
    }

    @Test
    @DisplayName("Boundary dates – epoch start (1970‑01‑01)")
    void epochStart_boundaryDate() {
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        tbrp.setFileNamePattern(pattern);
        tbrp.start();
        long epochMillis = 0L;
        timeBasedFNATP.setDateInCurrentPeriod(epochMillis);
        String actual = timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("log-1970-01-01.txt", actual);
    }

    @Test
    @DisplayName("Boundary dates – leap day (2020‑02‑29)")
    void leapDay_boundaryDate() {
        String pattern = "log-%d{yyyy-MM-dd}.txt";
        tbrp.setFileNamePattern(pattern);
        tbrp.start();
        long leapDayMillis = ZonedDateTime.of(2020, 2, 29, 12, 0, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli();
        timeBasedFNATP.setDateInCurrentPeriod(leapDayMillis);
        String actual = timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("log-2020-02-29.txt", actual);
    }

    @Test
    @DisplayName("Pattern returns null – method should propagate null")
    void patternReturnsNull_propagatesNull() throws Exception {
        // Mock a FileNamePattern that returns null.
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convert(any())).thenReturn(null);
        // Mock the rolling policy and inject the mock pattern via reflection.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockPolicy = mock(TimeBasedRollingPolicy.class);
        Field fnField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fnField.setAccessible(true);
        fnField.set(mockPolicy, mockPattern);
        timeBasedFNATP.setTimeBasedRollingPolicy(mockPolicy);
        timeBasedFNATP.setDateInCurrentPeriod(System.currentTimeMillis());
        // The method should simply return null.
        assertNull(timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Expected null when the pattern's convert() returns null");
    }

    @Test
    @DisplayName("Pattern throws unchecked exception – exception should propagate")
    void patternThrowsUncheckedException_propagates() throws Exception {
        // Mock a FileNamePattern that throws IllegalStateException.
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convert(any())).thenThrow(new IllegalStateException("boom"));
        // Inject the mock into a mocked policy.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockPolicy = mock(TimeBasedRollingPolicy.class);
        Field fnField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fnField.setAccessible(true);
        fnField.set(mockPolicy, mockPattern);
        timeBasedFNATP.setTimeBasedRollingPolicy(mockPolicy);
        timeBasedFNATP.setDateInCurrentPeriod(System.currentTimeMillis());
        // Verify that the IllegalStateException bubbles up.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Expected IllegalStateException to propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("Policy present but not started – still returns correct file name")
    void policyPresentButNotStarted_returnsFileName() throws Exception {
        // Mock a FileNamePattern that returns a deterministic string.
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.convert(any())).thenReturn("log-2023-09-01.txt");
        // Mock a TimeBasedRollingPolicy but do NOT start it.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockPolicy = mock(TimeBasedRollingPolicy.class);
        // Inject the mock pattern via reflection.
        Field fnField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fnField.setAccessible(true);
        fnField.set(mockPolicy, mockPattern);
        // Wire the mock policy into the FNATP.
        timeBasedFNATP.setTimeBasedRollingPolicy(mockPolicy);
        // Set a valid date (value does not affect the mock's return).
        timeBasedFNATP.setDateInCurrentPeriod(System.currentTimeMillis());
        String actual = timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix();
        assertEquals("log-2023-09-01.txt", actual);
    }

    @Test
    @DisplayName("Error handling – missing dateInCurrentPeriod (null)")
    void missingDateInCurrentPeriod_returnsNull() {
        // Normal policy with a valid pattern
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
        tbrp.start();
        // Do NOT set dateInCurrentPeriod – it stays null.
        // The underlying FileNamePattern will receive a null Instant and return null.
        assertNull(timeBasedFNATP.getCurrentPeriodsFileNameWithoutCompressionSuffix(), "Expected null when dateInCurrentPeriod is null");
    }
}