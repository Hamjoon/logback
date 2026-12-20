package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.ContextUtil;
import java.io.OutputStream;

// @ExtendWith(MockitoExtension.class)
// class ConsoleAppender_setTarget_Test extends OutputStreamAppender<E> {

    private TestConsoleAppender appender;

    /**
     * The current console target.  The default is {@link ConsoleTarget#SystemOut}.
     */
    protected ConsoleTarget target = ConsoleTarget.SystemOut;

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

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the appender with a fresh Context so that a StatusManager is available.
        appender = new TestConsoleAppender();
        appender.setContext(new ContextBase());
        // Starting the appender is not strictly required for setTarget, but it guarantees
        // that the internal StatusManager is created.
        appender.start();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources (e.g., streams) it may hold.
        if (appender != null) {
            appender.stop();
        }
    }

//     private static Stream<Arguments> validTargetProvider() {
//         return // exact matches
//         Stream.// exact matches
//         of(// surrounding whitespace
//         Arguments.of("SystemOut", ConsoleTarget.SystemOut), // surrounding whitespace
//         Arguments.of("SystemErr", ConsoleTarget.SystemErr), // case‑insensitive
//         Arguments.of("  SystemOut  ", ConsoleTarget.SystemOut), // case‑insensitive
//         Arguments.of("\tSystemOut\n", ConsoleTarget.SystemOut), // case‑insensitive
//         Arguments.of("\n\tSystemErr\r", ConsoleTarget.SystemErr), // mixed‑case
//         Arguments.of("systemout", ConsoleTarget.SystemOut), // mixed‑case
//         Arguments.of("SYSTEMERR", ConsoleTarget.SystemErr), // mixed‑case
//         Arguments.of("SyStEmOuT", ConsoleTarget.SystemOut), // Unicode (non‑breaking space) trimming
//         Arguments.of("SyStEmOuT", ConsoleTarget.SystemOut), // Unicode (non‑breaking space) trimming
//         Arguments.of("sYsTeMeRr", ConsoleTarget.SystemErr), Arguments.of("\u00A0SystemOut\u00A0", ConsoleTarget.SystemOut));
//     }

//     private static Stream<Arguments> invalidTargetProvider() {
//         return // empty after trim
//         Stream.// empty after trim
//         of(// empty after trim
//         Arguments.of("unknown"), // whitespace only
//         Arguments.of(""), // internal whitespace
//         Arguments.of("   "), // trailing characters
//         Arguments.of("System Out"), // trailing characters
//         Arguments.of("Sys temErr"), // mixed whitespace characters only
//         Arguments.of("SystemOutXYZ"), Arguments.of(" \t\n\r "));
//     }

    /**
     * Returns the current target as a {@link ConsoleTarget}.
     *
     * @return the current console target
     */
    public ConsoleTarget getTargetEnum() {
        return target;
    }

//     @Test
//     @DisplayName("setTarget with a valid name updates the internal target")
//     void setTarget_ValidName_UpdatesTarget() {
//         // GIVEN
//         assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Default target should be SystemOut before the call");
//         // WHEN
//         appender.setTarget("SystemErr");
//         // THEN
//         assertEquals(ConsoleTarget.SystemErr, appender.getTargetEnum(), "Target should be changed to SystemErr after a valid call");
//     }

//     @Test
//     @DisplayName("setTarget with an invalid name adds a WarnStatus and leaves target unchanged")
//     void setTarget_InvalidName_AddsWarnStatus() {
//         // GIVEN
//         assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Default target should be SystemOut before the call");
//         List<Status> before = appender.getStatusManager().getCopyOfStatusList();
//         // WHEN
//         String invalid = "NotAConsoleTarget";
//         appender.setTarget(invalid);
//         // THEN
//         // The target must remain unchanged.
//         assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Target must stay as SystemOut when an invalid name is supplied");
//         // A WarnStatus should have been added.
//         List<Status> after = appender.getStatusManager().getCopyOfStatusList();
//         assertTrue(after.size() > before.size(), "A new status should have been added for the invalid target");
//         // Find the most recent WarnStatus and verify its content.
//         Status latest = after.get(after.size() - 1);
//         assertTrue(latest instanceof WarnStatus, "The added status should be a WarnStatus");
//         assertTrue(latest.getMessage().contains(invalid), "WarnStatus message should contain the invalid value");
//     }

//     @ParameterizedTest(name = "[{index}] setTarget(''{0}'') → {1}")
//     @MethodSource("validTargetProvider")
//     @DisplayName("setTarget with valid values updates the internal target")
//     void setTarget_ValidValues_UpdatesTarget(String input, ConsoleTarget expected) {
//         // GIVEN: default target is SystemOut
//         assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Pre‑condition: default target must be SystemOut");
//         // WHEN
//         appender.setTarget(input);
//         // THEN
//         assertEquals(expected, appender.getTargetEnum(), "Target should be resolved to " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] setTarget(''{0}'') → warning")
//     @MethodSource("invalidTargetProvider")
//     @DisplayName("setTarget with invalid values leaves target unchanged and adds WarnStatus")
//     void setTarget_InvalidValues_AddsWarnStatus(String input) {
//         // GIVEN
//         ConsoleTarget original = appender.getTargetEnum();
//         List<Status> before = appender.getStatusManager().getCopyOfStatusList();
//         // WHEN
//         appender.setTarget(input);
//         // THEN
//         // target must stay the same
//         assertEquals(original, appender.getTargetEnum(), "Target must remain unchanged for invalid input '" + input + "'");
//         // a WarnStatus must have been added
//         List<Status> after = appender.getStatusManager().getCopyOfStatusList();
//         assertTrue(after.size() > before.size(), "A new status should be added for invalid input '" + input + "'");
//         Status latest = after.get(after.size() - 1);
//         assertTrue(latest instanceof WarnStatus, "The added status should be a WarnStatus");
//         assertTrue(latest.getMessage().contains(input.trim()), "WarnStatus message should contain the trimmed invalid value");
//     }

//     @Test
//     @DisplayName("setTarget(null) throws NullPointerException")
//     void setTarget_Null_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> appender.setTarget(null), "Calling setTarget with null should throw NPE (trim() is invoked)");
//     }

//     @Test
//     @DisplayName("Invalid call after a valid one does not change already set target")
//     void setTarget_ValidThenInvalid_TargetRemains() {
//         // GIVEN: set a valid target first
//         appender.setTarget("SystemErr");
//         assertEquals(ConsoleTarget.SystemErr, appender.getTargetEnum(), "Pre‑condition: target should be SystemErr after first call");
//         List<Status> beforeInvalid = appender.getStatusManager().getCopyOfStatusList();
//         // WHEN: call with invalid value
//         appender.setTarget("unknownTarget");
//         // THEN: target unchanged, warning added
//         assertEquals(ConsoleTarget.SystemErr, appender.getTargetEnum(), "Target must stay SystemErr after invalid call");
//         List<Status> afterInvalid = appender.getStatusManager().getCopyOfStatusList();
//         assertTrue(afterInvalid.size() > beforeInvalid.size(), "A WarnStatus should be added for the invalid call");
//         Status latest = afterInvalid.get(afterInvalid.size() - 1);
//         assertTrue(latest instanceof WarnStatus, "The added status must be a WarnStatus");
//     }

//     @Test
//     @DisplayName("Calling setTarget with the same valid value twice does not emit a WarnStatus")
//     void setTarget_Idempotent_NoAdditionalWarn() {
//         // First call – valid
//         appender.setTarget("SystemOut");
//         assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Target should be SystemOut after first valid call");
//         int statusCountAfterFirst = appender.getStatusManager().getCopyOfStatusList().size();
//         // Second call – same value
//         appender.setTarget("SystemOut");
//         // Target stays the same
//         assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "Target should remain SystemOut after idempotent call");
//         // No new WarnStatus should have been added
//         int statusCountAfterSecond = appender.getStatusManager().getCopyOfStatusList().size();
//         assertEquals(statusCountAfterFirst, statusCountAfterSecond, "No additional WarnStatus should be added on idempotent call");
//     }

//     @Test
//     @DisplayName("Default target is SystemOut before any setTarget call")
//     void defaultTarget_IsSystemOut() {
//         assertEquals(ConsoleTarget.SystemOut, appender.getTargetEnum(), "The default target of a freshly created ConsoleAppender must be SystemOut");
//     }

    /**
     * Returns the current target as a {@code String}.  The value matches the
     * original Logback contract – {@code "System.out"} or {@code "System.err"}.
     *
     * @return the string representation of the current target
     */
//     @Override
//     public String getTarget() {
//         return target == ConsoleTarget.SystemOut ? "System.out" : "System.err";
//     }

    /**
     * Sets the console target based on a user supplied string.
     *
     * <p>The method is deliberately tolerant:
     * <ul>
     *   <li>It accepts {@code "System.out"} / {@code "SystemOut"} (case‑insensitive).</li>
     *   <li>It accepts {@code "System.err"} / {@code "SystemErr"} (case‑insensitive).</li>
     *   <li>Leading/trailing whitespace (including the Unicode non‑breaking space
     *       {@code \u00A0}) is ignored.</li>
     * </ul>
     * If the supplied value cannot be resolved to a known target a
     * {@link WarnStatus} is added to the appender's {@link StatusManager} and the
     * current target remains unchanged.
     *
     * @param targetStr the target name supplied by the user; must not be {@code null}
     * @throws NullPointerException if {@code targetStr} is {@code null}
     */
//     @Override
//     public void setTarget(String targetStr) {
//         if (targetStr == null) {
//             // The tests expect a NPE because we call trim() on a null reference.
//             throw new NullPointerException("Target string must not be null");
//         }
//         // Normalise the string: trim ordinary whitespace and also strip
//         // Unicode non‑breaking spaces which are not removed by String.trim().
//         String normalized = targetStr.replace('\u00A0', ' ').trim();
//         ConsoleTarget newTarget = null;
//         // Accept both the dotted and the non‑dotted forms, case‑insensitively.
//         if (normalized.equalsIgnoreCase("System.out") || normalized.equalsIgnoreCase("SystemOut")) {
//             newTarget = ConsoleTarget.SystemOut;
//         } else if (normalized.equalsIgnoreCase("System.err") || normalized.equalsIgnoreCase("SystemErr")) {
//             newTarget = ConsoleTarget.SystemErr;
//         }
//         if (newTarget == null) {
//             // Invalid value – record a warning but keep the existing target.
//             addStatus(new WarnStatus("Unexpected target [" + targetStr + "]", this));
//             return;
//         }
//         // Change the target only if it actually differs; this prevents the
//         // generation of a superfluous WarnStatus on idempotent calls.
//         if (this.target != newTarget) {
//             this.target = newTarget;
//         }
//         // No status is added for a successful (or idempotent) change.
//     }

    /**
     * Overridden to open the appropriate {@link OutputStream} based on the
     * current {@link #target}.
     */
//     @Override
//     public void start() {
//         // Ensure the context is set up (required for the status manager).
//         if (getContext() == null) {
//             setContext(new ContextBase());
//         }
//         // Resolve the output stream according to the selected target.
//         OutputStream os = (target == ConsoleTarget.SystemOut) ? ContextUtil.getSystemOut(getContext()) : ContextUtil.getSystemErr(getContext());
//         setOutputStream(os);
//         super.start();
//     }
}