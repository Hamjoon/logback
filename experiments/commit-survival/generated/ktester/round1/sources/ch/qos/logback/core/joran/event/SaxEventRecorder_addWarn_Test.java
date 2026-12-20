package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SaxEventRecorder_addWarn_Test {

    private Context context;

    private SaxEventRecorder recorder;

    private StatusChecker statusChecker;

    /**
     * Mock of the internal delegate used for interaction‑verification tests.
     */
//     private ContextAwareImpl mockDelegate;

    /**
     * Minimal replacement for the missing {@code ch.qos.logback.core.status.testUtil.StatusChecker}.
     * It inspects the {@link ch.qos.logback.core.status.StatusManager} attached to the
     * provided {@link Context}.
     */
    private static class StatusChecker {

        private final Context context;

        StatusChecker(Context context) {
            this.context = context;
        }

        /**
         * Returns the highest status level among all recorded statuses.
         */
        int getHighestLevel(int ignored) {
            List<Status> list = context.getStatusManager().getCopyOfStatusList();
            return list.stream().mapToInt(Status::getLevel).max().orElse(Status.INFO);
        }

        /**
         * Returns the list of recorded {@link Status} objects.
         */
        List<Status> getStatusList() {
            return context.getStatusManager().getCopyOfStatusList();
        }

        /**
         * Checks whether any recorded status contains the given message substring.
         */
        boolean containsMessage(String msg) {
            return context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> {
                String m = s.getMessage();
                return m != null && m.contains(msg);
            });
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh ContextBase for the status‑manager based tests.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        statusChecker = new StatusChecker(context);
        // No mock injection – we keep the real ContextAwareImpl so that
        // addWarn records a status in the context's StatusManager.
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the context to avoid side‑effects between tests.
        if (context instanceof ContextBase) {
            ((ContextBase) context).reset();
        }
    }

    /**
     * Provides a wide range of message strings taken from the JSON test
     * description.  Each entry is a {@code String[]} where the first element
     * is the message to pass to {@code addWarn} and the second element is a
     * short description (used only for readability in the test output).
     */
    private static Stream<Arguments> normalMessageProvider() {
        return Stream.of(Arguments.of("Simple warning message", "normal non‑empty string"), Arguments.of("", "empty string"), Arguments.of(" ", "single space"), Arguments.of("\t\t\t", "three tab characters"), Arguments.of("\n\r\n", "newline‑carriage‑return‑newline sequence"), Arguments.of("\uD83D\uDE00", "emoji (grinning face)"), Arguments.of("%s %d %f", "literal format specifiers"), Arguments.of("a", "single‑character string"), Arguments.of("\u2603\u00A9\u20AC", "mixed Unicode symbols"), Arguments.of("\0nullChar", "string starting with a null character"), Arguments.of("b".repeat(4095), "4,095‑character string"), Arguments.of("汉".repeat(2000), "2,000 Chinese characters"), Arguments.of("x".repeat(65535), "65,535‑character string"), Arguments.of("   leading and trailing spaces   ", "preserved whitespace"));
    }

    @Test
    void addWarnAddsSingleWarnStatus() {
        // GIVEN
        String warningMessage = "test warning";
        // WHEN
        recorder.addWarn(warningMessage);
        // THEN
        // The highest level recorded should be WARN.
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "The highest status level should be WARN after addWarn");
        // Verify that the recorded message matches the one we passed.
        assertTrue(statusChecker.containsMessage(warningMessage), "The status manager should contain the warning message we added");
    }

    @Test
    void addWarnMultipleCallsAccumulateStatuses() {
        // GIVEN
        String first = "first warning";
        String second = "second warning";
        // WHEN
        recorder.addWarn(first);
        recorder.addWarn(second);
        // THEN
        // Two WARN statuses should be present.
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "The highest status level should still be WARN");
        assertEquals(2, statusChecker.getStatusList().size(), "Two warning statuses should have been recorded");
        assertTrue(statusChecker.containsMessage(first), "First warning should be recorded");
        assertTrue(statusChecker.containsMessage(second), "Second warning should be recorded");
    }

    @Test
    void addWarnWithEmptyMessageCreatesWarnStatus() {
        // GIVEN
        String emptyMessage = "";
        // WHEN
        recorder.addWarn(emptyMessage);
        // THEN
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "Empty string should still result in a WARN status");
        assertTrue(statusChecker.containsMessage(emptyMessage), "The empty warning message should be present in the status list");
    }
}