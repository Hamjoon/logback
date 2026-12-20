package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not strictly required but kept from template
@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addWarn_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ContextBase so we can inspect the generated Status objects
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any statuses that might have been added during the test
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
    }

    /**
     * Supplies the test data for {@link #addWarn_delegatesToContextAwareImpl(String, String)}.
     */
    private static Stream<Arguments> addWarnProvider() {
        String longMessage = "A very long warning message " + "x".repeat(1000);
        String specialChars = "Warning with special chars \n \t \r \u2603";
        return Stream.of(Arguments.of("Simple warning message", "Basic functionality: normal non‑empty warning string"), Arguments.of("", "Edge case: empty warning string"), Arguments.of(null, "Null input: method should handle null gracefully"), Arguments.of(longMessage, "Boundary condition: very long warning string (~1000 chars)"), Arguments.of(specialChars, "Special characters: newline, tab, carriage‑return, Unicode snowman"));
    }

    @Test
    void addWarnAddsSingleWarnStatus() {
        // GIVEN
        String warningMessage = "sample warning";
        // WHEN
        recorder.addWarn(warningMessage);
        // THEN
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been recorded");
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "The status level should be WARN");
        assertEquals(warningMessage, status.getMessage(), "The status message should match the one passed to addWarn");
    }

    @Test
    void addWarnMultipleCallsAccumulateStatuses() {
        // GIVEN
        String msg1 = "first warning";
        String msg2 = "second warning";
        // WHEN
        recorder.addWarn(msg1);
        recorder.addWarn(msg2);
        // THEN
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(2, statusList.size(), "Two statuses should have been recorded");
        assertEquals(msg1, statusList.get(0).getMessage(), "First recorded message must match the first call");
        assertEquals(msg2, statusList.get(1).getMessage(), "Second recorded message must match the second call");
        assertTrue(statusList.stream().allMatch(s -> s.getLevel() == Status.WARN), "All recorded statuses must be at WARN level");
    }

    /**
     * Parameterized test covering the five scenarios described in the JSON test case
     * definition:
     * <ul>
     *   <li>simple non‑empty message</li>
     *   <li>empty string</li>
     *   <li>{@code null} message</li>
     *   <li>very long message (≈1000 characters)</li>
     *   <li>message containing special characters (newline, tab, carriage‑return, Unicode)</li>
     * </ul>
     *
     * For each input we assert that:
     * <ol>
     *   <li>exactly one {@link Status} is recorded</li>
     *   <li>its level is {@link Status#WARN}</li>
     *   <li>its message equals the supplied argument (including {@code null})</li>
     *   <li>no exception is thrown by {@code addWarn}</li>
     * </ol>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("addWarnProvider")
    void addWarn_delegatesToContextAwareImpl(String msg, String description) {
        // WHEN: invoke the method under test
        recorder.addWarn(msg);
        // THEN: verify that a single WARN status has been created with the exact message
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been recorded for: " + description);
        Status status = statusList.get(0);
        assertEquals(Status.WARN, status.getLevel(), "The status level must be WARN for: " + description);
        assertEquals(msg, status.getMessage(), "The status message must match the argument for: " + description);
    }
}