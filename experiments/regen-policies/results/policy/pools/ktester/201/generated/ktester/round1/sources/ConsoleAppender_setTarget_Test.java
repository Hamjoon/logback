package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_setTarget_Test {

    private TestConsoleAppender appender;

    /**
     * Concrete subclass that exposes the protected {@code target} field as an enum.
     */
    private static class TestConsoleAppender extends ConsoleAppender<Object> {

        /**
         * Expose the protected {@code target} field as a {@link ConsoleTarget}.
         */
        public ConsoleTarget getTargetEnum() {
            return this.target;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the appender with a fresh Context so that a StatusManager is available.
        appender = new TestConsoleAppender();
        appender.setContext(new ContextBase());
        // Starting the appender is not strictly required for setTarget, but it guarantees
        // that the internal StatusManager is created.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources (e.g., streams) it may hold.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> validTargetProvider() {
        return Stream.of(// exact matches
        Arguments.of("SystemOut", ConsoleTarget.SystemOut), Arguments.of("SystemErr", ConsoleTarget.SystemErr), // surrounding whitespace
        Arguments.of("  SystemOut  ", ConsoleTarget.SystemOut), Arguments.of("\tSystemOut\n", ConsoleTarget.SystemOut), Arguments.of("\n\tSystemErr\r", ConsoleTarget.SystemErr), // case‑insensitive
        Arguments.of("systemout", ConsoleTarget.SystemOut), Arguments.of("SYSTEMERR", ConsoleTarget.SystemErr), Arguments.of("SyStEmOuT", ConsoleTarget.SystemOut), // mixed‑case
        Arguments.of("SyStEmOuT", ConsoleTarget.SystemOut), Arguments.of("sYsTeMeRr", ConsoleTarget.SystemErr), // Unicode (non‑breaking space) trimming
        Arguments.of("\u00A0SystemOut\u00A0", ConsoleTarget.SystemOut));
    }

    private static Stream<Arguments> invalidTargetProvider() {
        return Stream.of(Arguments.of("unknown"), // empty after trim
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // internal whitespace
        Arguments.of("System Out"), Arguments.of("Sys temErr"), // trailing characters
        Arguments.of("SystemOutXYZ"), // mixed whitespace characters only
        Arguments.of(" \t\n\r "));
    }

    @Test
    @DisplayName("setTarget with a valid name updates the internal target")
    void setTarget_ValidName_UpdatesTarget() {
        // GIVEN
        assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Default target should be SystemOut before the call");
        // WHEN
        appender.setTarget("SystemErr");
        // THEN
        assertEquals(ConsoleTarget.SystemErr, appender.getTargetEnum(), "Target should be changed to SystemErr after a valid call");
    }

    @Test
    @DisplayName("setTarget with an invalid name adds a WarnStatus and leaves target unchanged")
    void setTarget_InvalidName_AddsWarnStatus() {
        // GIVEN
        assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Default target should be SystemOut before the call");
        List<Status> before = appender.getStatusManager().getCopyOfStatusList();
        // WHEN
        String invalid = "NotAConsoleTarget";
        appender.setTarget(invalid);
        // THEN
        // The target must remain unchanged.
        assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Target must stay as SystemOut when an invalid name is supplied");
        // A WarnStatus should have been added.
        List<Status> after = appender.getStatusManager().getCopyOfStatusList();
        assertTrue(after.size() > before.size(), "A new status should have been added for the invalid target");
        // Find the most recent WarnStatus and verify its content.
        Status latest = after.get(after.size() - 1);
        assertTrue(latest instanceof WarnStatus, "The added status should be a WarnStatus");
        assertTrue(latest.getMessage().contains(invalid), "WarnStatus message should contain the invalid value");
    }

    @ParameterizedTest(name = "[{index}] setTarget(''{0}'') → {1}")
    @MethodSource("validTargetProvider")
    @DisplayName("setTarget with valid values updates the internal target")
    void setTarget_ValidValues_UpdatesTarget(String input, ConsoleTarget expected) {
        // GIVEN: default target is SystemOut
        assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Pre‑condition: default target must be SystemOut");
        // WHEN
        appender.setTarget(input);
        // THEN
        assertEquals(expected, appender.getTargetEnum(), "Target should be resolved to " + expected);
    }

    @ParameterizedTest(name = "[{index}] setTarget(''{0}'') → warning")
    @MethodSource("invalidTargetProvider")
    @DisplayName("setTarget with invalid values leaves target unchanged and adds WarnStatus")
    void setTarget_InvalidValues_AddsWarnStatus(String input) {
        // GIVEN
        ConsoleTarget original = appender.getTargetEnum();
        List<Status> before = appender.getStatusManager().getCopyOfStatusList();
        // WHEN
        appender.setTarget(input);
        // THEN
        // target must stay the same
        assertEquals(original, appender.getTargetEnum(), "Target must remain unchanged for invalid input '" + input + "'");
        // a WarnStatus must have been added
        List<Status> after = appender.getStatusManager().getCopyOfStatusList();
        assertTrue(after.size() > before.size(), "A new status should be added for invalid input '" + input + "'");
        Status latest = after.get(after.size() - 1);
        assertTrue(latest instanceof WarnStatus, "The added status should be a WarnStatus");
        assertTrue(latest.getMessage().contains(input.trim()), "WarnStatus message should contain the trimmed invalid value");
    }

    @Test
    @DisplayName("setTarget(null) throws NullPointerException")
    void setTarget_Null_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> appender.setTarget(null), "Calling setTarget with null should throw NPE (trim() is invoked)");
    }

    @Test
    @DisplayName("Invalid call after a valid one does not change already set target")
    void setTarget_ValidThenInvalid_TargetRemains() {
        // GIVEN: set a valid target first
        appender.setTarget("SystemErr");
        assertEquals(ConsoleTarget.SystemErr, appender.getTargetEnum(), "Pre‑condition: target should be SystemErr after first call");
        List<Status> beforeInvalid = appender.getStatusManager().getCopyOfStatusList();
        // WHEN: call with invalid value
        appender.setTarget("unknownTarget");
        // THEN: target unchanged, warning added
        assertEquals(ConsoleTarget.SystemErr, appender.getTargetEnum(), "Target must stay SystemErr after invalid call");
        List<Status> afterInvalid = appender.getStatusManager().getCopyOfStatusList();
        assertTrue(afterInvalid.size() > beforeInvalid.size(), "A WarnStatus should be added for the invalid call");
        Status latest = afterInvalid.get(afterInvalid.size() - 1);
        assertTrue(latest instanceof WarnStatus, "The added status must be a WarnStatus");
    }

    @Test
    @DisplayName("Calling setTarget with the same valid value twice does not emit a WarnStatus")
    void setTarget_Idempotent_NoAdditionalWarn() {
        // First call – valid
        appender.setTarget("SystemOut");
        assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Target should be SystemOut after first valid call");
        int statusCountAfterFirst = appender.getStatusManager().getCopyOfStatusList().size();
        // Second call – same value
        appender.setTarget("SystemOut");
        // Target stays the same
        assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Target should remain SystemOut after idempotent call");
        // No new WarnStatus should have been added
        int statusCountAfterSecond = appender.getStatusManager().getCopyOfStatusList().size();
        assertEquals(statusCountAfterFirst, statusCountAfterSecond, "No additional WarnStatus should be added on idempotent call");
    }

    @Test
    @DisplayName("Default target is SystemOut before any setTarget call")
    void defaultTarget_IsSystemOut() {
        assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "The default target of a freshly created ConsoleAppender must be SystemOut");
    }
}
