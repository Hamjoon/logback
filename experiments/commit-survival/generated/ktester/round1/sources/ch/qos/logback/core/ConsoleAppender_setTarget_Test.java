package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.util.ContextUtil;
// <-- added
// import ch.qos.logback.core.status.StatusManagerImpl;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_setTarget_Test {

    /**
     * Creates a fresh {@link ConsoleAppender} with a real {@link StatusManager}.
     */
//     private ConsoleAppender<Object> createAppenderWithStatusManager() {
//         ConsoleAppender<Object> appender = new ConsoleAppender<>();
//         StatusManager sm = new StatusManagerImpl();
//         ContextBase ctx = new ContextBase();
//         ctx.setStatusManager(sm);
//         appender.setContext(ctx);
//         return appender;
//     }

    /**
     * Returns true if the supplied {@link StatusManager} contains a {@link WarnStatus}
     *  whose message includes the given text.
     */
    private boolean containsWarnWithText(StatusManager sm, String text) {
        List<Status> list = sm.getCopyOfStatusList();
        return list.stream().anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains(text));
    }

    private static Stream<Arguments> validTargetProvider() {
        return Stream.of(// exact enum name (case as defined in ConsoleTarget)
        Arguments.of("SystemOut", ConsoleTarget.SystemOut), // leading / trailing whitespace is trimmed
        Arguments.of("  SystemErr  ", ConsoleTarget.SystemErr));
    }

    private static Stream<Arguments> invalidTargetProvider() {
        return Stream.of(Arguments.of("unknownTarget"), // empty string
        Arguments.of(""), // whitespace‑only
        Arguments.of("   \t\n  "), // wrong case (lower‑case)
        Arguments.of("systemout"), // lower‑case
        Arguments.of("systemerr"), // mixed case
        Arguments.of("SyStEmErR"));
    }

    /**
     * Verify that a valid target name updates the appender's target.
     */
    @Test
    void setTarget_withValidValue_updatesTarget() {
        // given
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        // when
        appender.setTarget("System.err");
        // then
        // getTarget() returns the string representation of the enum (e.g. "System.err")
        assertEquals(ConsoleTarget.SystemErr.name().toLowerCase(), appender.getTarget().toLowerCase(), "Appender target should be updated to System.err");
    }

    /**
     * Verify that an invalid target name does not change the current target
     * and that a WarnStatus is recorded in the appender's StatusManager.
     */
//     @Test
//     void setTarget_withInvalidValue_emitsWarnStatusAndKeepsPreviousTarget() {
//         // given
//         ConsoleAppender<Object> appender = new ConsoleAppender<>();
//         StatusManager statusManager = new StatusManagerImpl();
//         ContextBase ctx = new ContextBase();
//         ctx.setStatusManager(statusManager);
//         appender.setContext(ctx);
//         // should be the default (System.out)
//         String originalTarget = appender.getTarget();
//         // when
//         appender.setTarget("invalid-target-name");
//         // then
//         // target must stay unchanged
//         assertEquals(originalTarget, appender.getTarget(), "Appender target must remain unchanged when an invalid value is supplied");
//         // a WarnStatus containing the invalid value must have been added
//         List<Status> statusList = statusManager.getCopyOfStatusList();
//         boolean warnFound = statusList.stream().anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains("invalid-target-name"));
//         assertTrue(warnFound, "A WarnStatus containing the invalid target value should be recorded");
//     }

    @ParameterizedTest(name = "[{index}] setTarget(''{0}'') → expected target: {1}")
    @MethodSource("validTargetProvider")
    void setTarget_withValidValues_updatesTarget(String input, ConsoleTarget expected) {
        // given
        ConsoleAppender<Object> appender = createAppenderWithStatusManager();
        // when
        appender.setTarget(input);
        // then
        assertEquals(expected.name().toLowerCase(), appender.getTarget().toLowerCase(), "Appender target should be updated to " + expected);
        // no warning should have been recorded
        assertFalse(containsWarnWithText(appender.getStatusManager(), input.trim()), "No WarnStatus should be added for a valid value");
    }

    @ParameterizedTest(name = "[{index}] setTarget(''{0}'') → expect warning, unchanged target")
    @MethodSource("invalidTargetProvider")
    void setTarget_withInvalidValues_keepsTargetAndEmitsWarn(String input) {
        // given
        ConsoleAppender<Object> appender = createAppenderWithStatusManager();
        // default System.out
        String originalTarget = appender.getTarget();
        // when
        appender.setTarget(input);
        // then
        assertEquals(originalTarget, appender.getTarget(), "Target must remain unchanged for invalid input");
        assertTrue(containsWarnWithText(appender.getStatusManager(), input == null ? "null" : input.trim()), "A WarnStatus containing the offending value should be recorded");
    }

    @Test
    @DisplayName("setTarget(null) should throw NullPointerException")
    void setTarget_nullArgument_throwsNPE() {
        // given
        ConsoleAppender<Object> appender = createAppenderWithStatusManager();
        // when / then
        assertThrows(NullPointerException.class, () -> appender.setTarget(null), "Calling setTarget with null must raise NPE");
    }

    @Test
    @DisplayName("Valid target followed by invalid target keeps the valid state")
    void sequentialValidThenInvalid_targetPersists() {
        // given
        ConsoleAppender<Object> appender = createAppenderWithStatusManager();
        // first, a valid change
        appender.setTarget("SystemErr");
        assertEquals(ConsoleTarget.SystemErr.name().toLowerCase(), appender.getTarget().toLowerCase(), "First call should set target to SystemErr");
        // when – second call with an invalid value
        appender.setTarget("unknownTarget");
        // then – target stays as SystemErr and a warning is added
        assertEquals(ConsoleTarget.SystemErr.name().toLowerCase(), appender.getTarget().toLowerCase(), "Target must stay SystemErr after an invalid subsequent call");
        assertTrue(containsWarnWithText(appender.getStatusManager(), "unknownTarget"), "A WarnStatus for the invalid value must be recorded");
    }

    @Test
    @DisplayName("Multiple sequential valid changes update target each time without warnings")
    void multipleSequentialValidChanges_updateTargetEachTime() {
        // given
        ConsoleAppender<Object> appender = createAppenderWithStatusManager();
        // first valid change
        appender.setTarget("SystemErr");
        assertEquals(ConsoleTarget.SystemErr.name().toLowerCase(), appender.getTarget().toLowerCase(), "Target should become SystemErr after first valid call");
        assertFalse(containsWarnWithText(appender.getStatusManager(), "SystemErr"), "No warning should be emitted for a valid value");
        // second valid change – revert to SystemOut
        appender.setTarget("SystemOut");
        assertEquals(ConsoleTarget.SystemOut.name().toLowerCase(), appender.getTarget().toLowerCase(), "Target should revert to SystemOut after second valid call");
        assertFalse(containsWarnWithText(appender.getStatusManager(), "SystemOut"), "No warning should be emitted for the second valid value");
    }
}