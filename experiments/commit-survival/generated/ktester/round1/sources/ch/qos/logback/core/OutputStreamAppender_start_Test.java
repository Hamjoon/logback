package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_start_Test {

    private OutputStreamAppender<Object> appender;

    private ByteArrayOutputStream outputStream;

    @Mock
    private Encoder<Object> // Mockito mock – no real encoding needed
    mockEncoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid cross‑test contamination
        appender = new OutputStreamAppender<>();
        // required by the base class
        appender.setContext(new ContextBase());
        outputStream = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean internal state
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Asserts that the appender's {@link StatusManager} contains at least one
     * {@link ErrorStatus} whose message includes the supplied text.
     */
    private static void assertErrorStatusContains(OutputStreamAppender<?> appender, String expectedFragment) {
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        boolean found = statuses.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage() != null && s.getMessage().contains(expectedFragment));
        assertTrue(found, () -> "Expected an ErrorStatus containing \"" + expectedFragment + "\" but none was found. " + "Actual statuses: " + statuses);
    }

    /**
     * Asserts that the appender's {@link StatusManager} does not contain any {@link ErrorStatus}.
     */
    private static void assertNoErrorStatus(OutputStreamAppender<?> appender) {
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        boolean anyError = statuses.stream().anyMatch(s -> s instanceof ErrorStatus);
        assertFalse(anyError, () -> "No ErrorStatus expected, but found: " + statuses);
    }

    /**
     * Supplies the arguments for {@link #start_parameterised(boolean, boolean, int, boolean, int, String[])}.
     *
     * The data mirrors the JSON test cases provided in the task description.
     */
    private static Stream<Arguments> provideStartScenarios() {
        return Stream.of(// Encoder is null, OutputStream is set
        Arguments.of(false, true, 1, false, 1, new String[] { "No encoder set for the appender named" }), // OutputStream is null, Encoder is set
        Arguments.of(true, false, 1, false, 1, new String[] { "No output stream set for the appender named" }), // Both null (single start)
        Arguments.of(false, false, 1, false, 2, new String[] { "No encoder set for the appender named", "No output stream set for the appender named" }), // Both set (happy path, single start)
        Arguments.of(true, true, 1, true, 0, null), // Repeated start – both missing, called twice → 4 error statuses
        Arguments.of(false, false, 2, false, 4, new String[] { "No encoder set for the appender named", "No output stream set for the appender named" }), // Repeated start – both present, called twice → still started, no errors
        Arguments.of(true, true, 2, true, 0, null));
    }

    /**
     * The happy‑path: both encoder and output stream are present.
     */
    @Test
    void start_whenEncoderAndOutputStreamPresent_shouldStartAppender() {
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(outputStream);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started when all required components are set");
        // No error status should have been recorded
        assertNoErrorStatus(appender);
    }

    /**
     * Encoder is missing – appender must not start and an error status should be recorded.
     */
    @Test
    void start_whenEncoderMissing_shouldNotStartAndAddErrorStatus() {
        // encoder left as null
        appender.setOutputStream(outputStream);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when encoder is missing");
        assertErrorStatusContains(appender, "No encoder set");
    }

    /**
     * OutputStream is missing – appender must not start and an error status should be recorded.
     */
    @Test
    void start_whenOutputStreamMissing_shouldNotStartAndAddErrorStatus() {
        // outputStream left as null
        appender.setEncoder(mockEncoder);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when output stream is missing");
        assertErrorStatusContains(appender, "No output stream set");
    }

    /**
     * Both dependencies are missing – two error statuses should be added.
     */
    @Test
    void start_whenBothMissing_shouldNotStartAndAddTwoErrorStatuses() {
        // Neither encoder nor output stream is set
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when both dependencies are missing");
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        long errorCount = statuses.stream().filter(s -> s instanceof ErrorStatus).count();
        assertEquals(2, errorCount, "Exactly two ErrorStatus entries should be present");
        assertErrorStatusContains(appender, "No encoder set");
        assertErrorStatusContains(appender, "No output stream set");
    }

    /**
     * Executes a matrix of start‑up scenarios defined in the JSON spec.
     *
     * Each {@link Arguments} instance encodes:
     * <ul>
     *   <li>whether the encoder is set</li>
     *   <li>whether the output stream is set</li>
     *   <li>how many times {@code start()} should be invoked</li>
     *   <li>expected {@code isStarted()} flag after the last call</li>
     *   <li>expected total number of {@link ErrorStatus} objects</li>
     *   <li>expected fragments that must appear in the error messages (optional)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: encoder={0}, output={1}, calls={2}")
    @MethodSource("provideStartScenarios")
    void start_parameterised(boolean encoderSet, boolean outputStreamSet, int startCalls, boolean expectedStarted, int expectedErrorCount, String[] expectedMessageFragments) {
        // -------------------------------------------------
        // Arrange – configure the appender according to the parameters
        // -------------------------------------------------
        if (encoderSet) {
            appender.setEncoder(mockEncoder);
        }
        if (outputStreamSet) {
            appender.setOutputStream(outputStream);
        }
        // -------------------------------------------------
        // Act – invoke start() the required number of times
        // -------------------------------------------------
        for (int i = 0; i < startCalls; i++) {
            appender.start();
        }
        // -------------------------------------------------
        // Assert – started flag
        // -------------------------------------------------
        assertEquals(expectedStarted, appender.isStarted(), "Unexpected started flag after " + startCalls + " start() call(s)");
        // -------------------------------------------------
        // Assert – error status count
        // -------------------------------------------------
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        long actualErrorCount = statuses.stream().filter(s -> s instanceof ErrorStatus).count();
        assertEquals(expectedErrorCount, actualErrorCount, "Unexpected number of ErrorStatus entries");
        // -------------------------------------------------
        // Assert – message fragments (if any)
        // -------------------------------------------------
        if (expectedMessageFragments != null) {
            for (String fragment : expectedMessageFragments) {
                assertErrorStatusContains(appender, fragment);
            }
        } else {
            // When no error messages are expected, ensure none exist
            assertNoErrorStatus(appender);
        }
    }
}
