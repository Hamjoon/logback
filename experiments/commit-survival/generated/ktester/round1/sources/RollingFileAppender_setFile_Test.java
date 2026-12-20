package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setFile_Test {

    // -----------------------------------------------------------------------
    private RollingFileAppender<Object> rfa;

    private Context context;

    private String tempFilePath;

    @Mock
    private RollingPolicy mockRollingPolicy;

    @Mock
    private TriggeringPolicy<Object> mockTriggeringPolicy;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
        rfa.setName("testAppender");
        // a dummy encoder is required by FileAppender; it does not touch the file system
        Encoder<Object> encoder = new DummyEncoder<>();
        rfa.setEncoder(encoder);
        // create a temporary file name (the file itself does NOT need to exist)
        tempFilePath = "target/tmp-" + System.nanoTime() + ".log";
    }

    @AfterEach
    void teardownAfterEach() {
        // clean up the temporary file if it was created by the appender
        File f = new File(tempFilePath);
        if (f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    private static Stream<Arguments> provideConditionalBranchCases() {
        // file value, triggeringPolicySet, rollingPolicySet, expectedErrorCount
        return Stream.of(// No policies, non‑null file → no error
        Arguments.of("app.log", false, false, 0), // TriggeringPolicy set, non‑null file → two errors
        Arguments.of("app.log", true, false, 2), // RollingPolicy set, non‑null file → two errors
        Arguments.of("app.log", false, true, 2), // Both policies set, non‑null file → two errors
        Arguments.of("app.log", true, true, 2), // Any policy configuration with null file → no error
        Arguments.of(null, false, false, 0), Arguments.of(null, true, false, 0), Arguments.of(null, false, true, 0), Arguments.of(null, true, true, 0));
    }

    private static Stream<Arguments> provideFileAssignmentCases() {
        // file value, triggeringPolicySet, rollingPolicySet
        return Stream.of(Arguments.of("app.log", false, false), Arguments.of(null, false, false), Arguments.of("app.log", true, false), Arguments.of("app.log", false, true));
    }

    /**
     * When no {@link RollingPolicy} or {@link TriggeringPolicy} is configured,
     * {@code setFile} must simply delegate to {@link FileAppender#setFile(String)}
     * without adding any error status.
     */
//     @Test
//     void setFile_withoutPolicies_addsNoError() {
//         // Act
//         rfa.setFile(tempFilePath);
//         // Assert – the status list must not contain an ERROR entry about late file setting
//         StatusChecker checker = new StatusChecker(context);
//         assertEquals(Status.INFO, checker.getHighestLevel(0), "No error should be recorded when no policies are set");
//         assertFalse(checker.containsMatch(Status.ERROR, "File property must be set before any triggeringPolicy or rollingPolicy properties"));
//     }

    /**
     * If a {@link RollingPolicy} is already set, a subsequent non‑null call to
     * {@code setFile} must record an error.
     */
//     @Test
//     void setFile_withRollingPolicy_recordsError() {
//         // Arrange
//         rfa.setRollingPolicy(mockRollingPolicy);
//         // Act
//         rfa.setFile(tempFilePath);
//         // Assert – an error about setting the file too late must be present
//         StatusChecker checker = new StatusChecker(context);
//         assertEquals(Status.ERROR, checker.getHighestLevel(0), "An error should be recorded when a rolling policy is already set");
//         checker.assertContainsMatch(Status.ERROR, "File property must be set before any triggeringPolicy or rollingPolicy properties");
//     }

    /**
     * If a {@link TriggeringPolicy} is already set, a subsequent non‑null call to
     * {@code setFile} must also record an error.
     */
//     @Test
//     void setFile_withTriggeringPolicy_recordsError() {
//         // Arrange
//         when(mockTriggeringPolicy.isStarted()).thenReturn(true);
//         rfa.setTriggeringPolicy(mockTriggeringPolicy);
//         // Act
//         rfa.setFile(tempFilePath);
//         // Assert – the same error condition must be reported
//         StatusChecker checker = new StatusChecker(context);
//         assertEquals(Status.ERROR, checker.getHighestLevel(0), "An error should be recorded when a triggering policy is already set");
//         checker.assertContainsMatch(Status.ERROR, "File property must be set before any triggeringPolicy or rollingPolicy properties");
//     }

    /**
     * Passing {@code null} as the file name must never trigger the error,
     * even when policies are already configured.
     */
//     @Test
//     void setFile_withNullFileNeverErrors() {
//         // Arrange
//         rfa.setRollingPolicy(mockRollingPolicy);
//         rfa.setTriggeringPolicy(mockTriggeringPolicy);
//         // Act
//         // legal in prudent mode
//         rfa.setFile(null);
//         // Assert – no error should be added
//         StatusChecker checker = new StatusChecker(context);
//         assertEquals(Status.INFO, checker.getHighestLevel(0), "No error should be recorded when the file argument is null");
//     }

    /**
     * Verifies that the correct number of error statuses are added depending on
     * whether a {@link RollingPolicy} or {@link TriggeringPolicy} has already been
     * configured when {@code setFile} is invoked.
     */
    @ParameterizedTest(name = "{index} ⇒ file={0}, trigger={1}, rolling={2}, expectedErrors={3}")
    @MethodSource("provideConditionalBranchCases")
    void setFile_conditionalBranches(String file, boolean triggeringPolicySet, boolean rollingPolicySet, int expectedErrorCount) {
        // Arrange – configure policies according to the parameters
        if (triggeringPolicySet) {
            rfa.setTriggeringPolicy(mockTriggeringPolicy);
        }
        if (rollingPolicySet) {
            rfa.setRollingPolicy(mockRollingPolicy);
        }
        // Act
        rfa.setFile(file);
        // Assert – retrieve the status list from the context
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        // Count only ERROR level entries
        long errorCount = statuses.stream().filter(s -> s.getLevel() == Status.ERROR).count();
        assertEquals(expectedErrorCount, errorCount, "Unexpected number of ERROR statuses for file=" + file + ", triggeringPolicySet=" + triggeringPolicySet + ", rollingPolicySet=" + rollingPolicySet);
        // When errors are expected, verify the exact messages are present
        if (expectedErrorCount > 0) {
            boolean containsCoreMessage = statuses.stream().anyMatch(s -> s.getMessage().contains("File property must be set before any triggeringPolicy or rollingPolicy properties"));
            assertTrue(containsCoreMessage, "Core error message should be present when policies are already set");
            boolean containsMoreInfo = statuses.stream().anyMatch(s -> s.getMessage().contains(ch.qos.logback.core.CoreConstants.MORE_INFO_PREFIX));
            assertTrue(containsMoreInfo, "More‑info URL should be present in the error messages");
        }
    }

    /**
     * Ensures that {@code setFile} always forwards the supplied file name to the
     * superclass, regardless of whether errors are logged.
     */
    @ParameterizedTest(name = "{index} ⇒ file={0}, trigger={1}, rolling={2}")
    @MethodSource("provideFileAssignmentCases")
    void setFile_fileAssignmentVerification(String file, boolean triggeringPolicySet, boolean rollingPolicySet) {
        // Arrange
        if (triggeringPolicySet) {
            rfa.setTriggeringPolicy(mockTriggeringPolicy);
        }
        if (rollingPolicySet) {
            rfa.setRollingPolicy(mockRollingPolicy);
        }
        // Act
        rfa.setFile(file);
        // Assert – the file name stored in the appender must match the argument
        assertEquals(file, rfa.getFile(), "RollingFileAppender.getFile() should return the value passed to setFile");
        // Additionally, verify that the status list contains errors only when expected
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        long errorCount = statuses.stream().filter(s -> s.getLevel() == Status.ERROR).count();
        if (file != null && (triggeringPolicySet || rollingPolicySet)) {
            assertEquals(2, errorCount, "Two error statuses are expected when a non‑null file is set after policies");
        } else {
            assertEquals(0, errorCount, "No error statuses should be recorded for this combination");
        }
    }
}