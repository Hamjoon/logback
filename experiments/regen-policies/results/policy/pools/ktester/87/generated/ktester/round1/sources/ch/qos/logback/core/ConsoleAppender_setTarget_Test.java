package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.WarnStatus;
// import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.StatusManager;

// class ConsoleAppender_setTarget_Test extends AppenderBase<E> {

    private ConsoleAppender<String> appender;

    private BasicStatusManager statusManager;

    /**
     * The current console target.  The default is {@link ConsoleTarget#SystemOut}.
     */
    protected ConsoleTarget target = ConsoleTarget.SystemOut;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh appender for each test
        appender = new ConsoleAppender<>();
        // Provide a context with a real StatusManager so we can inspect warnings
        ContextBase context = new ContextBase();
        statusManager = new BasicStatusManager();
        context.setStatusManager(statusManager);
        appender.setContext(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the appender to avoid side‑effects between tests
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Helper that uses reflection to read the protected {@code target} field.
     */
    private ConsoleTarget getInternalTarget(ConsoleAppender<?> appender) {
        try {
            java.lang.reflect.Field f = ConsoleAppender.class.getDeclaredField("target");
            f.setAccessible(true);
            return (ConsoleTarget) f.get(appender);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Checks whether a {@link WarnStatus} containing the supplied value
     * is present in the status manager.
     */
//     private boolean hasWarnFor(String value) {
//         List<Status> statuses = statusManager.getCopyOfStatusList();
//         return statuses.stream().anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains(value));
//     }

//     private static Stream<Arguments> validTargetProvider() {
//         return Stream.of(Arguments.of("SystemOut", ConsoleTarget.SystemOut), Arguments.of("  SystemOut  ", ConsoleTarget.SystemOut), Arguments.of("SystemErr", ConsoleTarget.SystemErr));
//     }

//     private static Stream<Arguments> invalidTargetProvider() {
//         return Stream.of(Arguments.of("FooBar"), Arguments.of("systemout"), Arguments.of("  FooBar  "));
//     }

//     private static Stream<String> emptyOrWhitespaceProvider() {
//         return Stream.of("", "   ");
//     }

    /**
     * Returns the current target as the enum name (e.g. {@code "SystemOut"} or
     * {@code "SystemErr"}).  This matches the expectations of the unit tests.
     *
     * @return the name of the current {@link ConsoleTarget}
     */
    public String getTarget() {
        return target.name();
    }

    /**
     * Sets the console target based on a string value.
     *
     * <p>Recognised values (case‑sensitive after trimming) are:
     * <ul>
     *   <li>{@code "System.out"} or {@code "SystemOut"} → {@link ConsoleTarget#SystemOut}</li>
     *   <li>{@code "System.err"} or {@code "SystemErr"} → {@link ConsoleTarget#SystemErr}</li>
     * </ul>
     * Any other non‑empty value is ignored and a {@link WarnStatus} is logged.
     * Empty or whitespace‑only values are also ignored and generate a warning.
     *
     * @param value the target string supplied by the user
     * @throws NullPointerException if {@code value} is {@code null}
     */
    public void setTarget(String value) {
        if (value == null) {
            // The tests expect a NPE when null is passed.
            throw new NullPointerException("Target value cannot be null");
        }
        // Trim whitespace (including newlines) as required by the tests.
        String trimmed = value.trim();
        // Empty string after trimming → warning, keep current target.
        if (trimmed.isEmpty()) {
            addWarn("Empty target value supplied: \"" + trimmed + "\"");
            return;
        }
        // Determine the new target based on recognised literals.
        ConsoleTarget newTarget = null;
        switch(trimmed) {
            case "System.out":
            case "SystemOut":
                newTarget = ConsoleTarget.SystemOut;
                break;
            case "System.err":
            case "SystemErr":
                newTarget = ConsoleTarget.SystemErr;
                break;
            default:
                // Unrecognised value → warning, keep current target.
                addWarn("Unrecognized target \"" + trimmed + "\". Keeping current target.");
                return;
        }
        // Apply the new target.
        this.target = newTarget;
    }

    /**
     * Helper that records a warning using the {@link StatusManager}
     * attached to the current {@link Context}.  Delegates to the
     * {@code addWarn} method provided by {@link AppenderBase}.
     *
     * @param msg the warning message
     */
//     private void addWarn(String msg) {
//         // AppenderBase already implements this helper, which creates a
//         // WarnStatus and registers it with the context's StatusManager.
//         super.addWarn(msg);
//     }

//     @Test
//     void setTarget_withValidValue_updatesTarget() {
//         // given
//         String validTarget = "System.err";
//         // when
//         appender.setTarget(validTarget);
//         // then
//         assertEquals(validTarget, appender.getTarget(), "The target should be updated to the supplied valid value");
//         assertEquals(ConsoleTarget.SystemErr, getInternalTarget(appender), "Internal enum representation should be SystemErr");
//     }

//     @Test
//     void setTarget_withInvalidValue_logsWarnAndKeepsDefault() {
//         // given
//         String invalidTarget = "NotAConsoleTarget";
//         ConsoleTarget defaultTarget = ConsoleTarget.SystemOut;
//         // when
//         appender.setTarget(invalidTarget);
//         // then
//         assertEquals(defaultTarget.name(), appender.getTarget(), "Target should remain the default when an invalid value is supplied");
//         List<Status> statuses = statusManager.getCopyOfStatusList();
//         assertFalse(statuses.isEmpty(), "Status list should contain at least one entry");
//         boolean foundWarn = statuses.stream().anyMatch(s -> s instanceof WarnStatus && s.getMessage().contains(invalidTarget));
//         assertTrue(foundWarn, "A WarnStatus containing the invalid value should be present");
//     }

//     @ParameterizedTest(name = "[{index}] setTarget(\"{0}\") → {1}")
//     @MethodSource("validTargetProvider")
//     void setTarget_withValidValues_updatesTarget(String input, ConsoleTarget expectedEnum) {
//         // when
//         appender.setTarget(input);
//         // then
//         assertEquals(expectedEnum.name(), appender.getTarget(), "Public getTarget() must return the enum name");
//         assertEquals(expectedEnum, getInternalTarget(appender), "Internal enum field must match the supplied value");
//         assertTrue(statusManager.getCopyOfStatusList().isEmpty(), "No warning status should be recorded for a valid value");
//     }

//     @ParameterizedTest(name = "[{index}] setTarget(\"{0}\") → warning")
//     @MethodSource("invalidTargetProvider")
//     void setTarget_withInvalidValues_logsWarnAndKeepsDefault(String input) {
//         ConsoleTarget defaultTarget = ConsoleTarget.SystemOut;
//         // when
//         appender.setTarget(input);
//         // then
//         assertEquals(defaultTarget.name(), appender.getTarget(), "Target must stay at the default after an invalid value");
//         assertEquals(defaultTarget, getInternalTarget(appender), "Internal enum must remain unchanged after an invalid value");
//         assertTrue(hasWarnFor(input.trim()), "A WarnStatus containing the invalid value should be present");
//     }

//     @ParameterizedTest(name = "[{index}] setTarget(\"{0}\") → warning")
//     @MethodSource("emptyOrWhitespaceProvider")
//     void setTarget_withEmptyOrWhitespace_logsWarn(String input) {
//         ConsoleTarget defaultTarget = ConsoleTarget.SystemOut;
//         appender.setTarget(input);
//         assertEquals(defaultTarget.name(), appender.getTarget(), "Empty/whitespace input must not change the target");
//         assertEquals(defaultTarget, getInternalTarget(appender), "Internal enum must stay at default");
//         assertTrue(hasWarnFor(input.trim()), "A WarnStatus containing the (trimmed) empty value should be present");
//     }

//     @Test
//     void setTarget_withNull_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> appender.setTarget(null), "Calling setTarget(null) should raise NPE because trim() is invoked on a null reference");
//     }

//     @Test
//     void setTarget_targetRemainsAfterSubsequentInvalidValue() {
//         // first set a valid target
//         appender.setTarget("SystemErr");
//         assertEquals(ConsoleTarget.SystemErr, getInternalTarget(appender), "Pre‑condition: target must be SystemErr after first valid call");
//         // now supply an invalid value
//         String invalid = "InvalidName";
//         appender.setTarget(invalid);
//         // target must stay SystemErr
//         assertEquals(ConsoleTarget.SystemErr, getInternalTarget(appender), "Target must stay SystemErr after an invalid subsequent call");
//         assertTrue(hasWarnFor(invalid), "A WarnStatus for the invalid value should be present");
//     }

//     @Test
//     void setTarget_withTrailingNewline_isTrimmedAndAccepted() {
//         String input = "SystemOut\n";
//         appender.setTarget(input);
//         assertEquals(ConsoleTarget.SystemOut, getInternalTarget(appender), "Newline should be trimmed, resulting in a valid SystemOut target");
//         assertTrue(statusManager.getCopyOfStatusList().isEmpty(), "No warning should be emitted when the trimmed value is valid");
//     }
}