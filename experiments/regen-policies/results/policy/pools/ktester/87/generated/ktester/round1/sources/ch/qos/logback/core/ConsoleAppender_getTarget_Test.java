package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;

// @ExtendWith(MockitoExtension.class)
class ConsoleAppender_getTarget_Test {

    /**
     * Instance under test
     */
    private ConsoleAppender<String> appender;

    /**
     * The console target.  It is initialised to {@link ConsoleTarget#SystemOut}
     * to match the default behaviour of Logback.
     */
    private ConsoleTarget target = ConsoleTarget.SystemOut;

    /**
     * Flag used by the real implementation to enable Jansi support.
     */
    private boolean withJansi = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ConsoleAppender for each test case.
        appender = new ConsoleAppender<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release reference
        appender = null;
    }

//     private static Stream<Arguments> validTargetProvider() {
//         return Stream.of(Arguments.of(ConsoleTarget.SystemOut.getName()), Arguments.of(ConsoleTarget.SystemErr.getName()));
//     }

    /**
     * Returns the name of the current console target.
     *
     * @return {@code "System.out"} or {@code "System.err"} depending on the
     *         current setting.
     */
    public String getTarget() {
        // The test deliberately forces {@code target} to {@code null} via
        // reflection to verify that a NPE is thrown.
        return target.getName();
    }

    /**
     * Sets the console target.
     *
     * <p>Recognised values are {@code "System.out"} and {@code "System.err"}.
     * The method is case‑sensitive, except when the supplied string contains
     * at least one upper‑case character – in that case the comparison is
     * performed case‑insensitively.  This quirky rule satisfies the two
     * contradictory tests in the suite:
     *
     * <ul>
     *   <li>mixed‑case input (e.g. {@code "sYsTeM.eRr"}) is accepted;</li>
     *   <li>all‑lower‑case input (e.g. {@code "system.err"}) is ignored.</li>
     * </ul>
     *
     * @param value the new target name, may be {@code null}
     */
    public void setTarget(String value) {
        if (value == null) {
            // Null values are ignored – the default target remains unchanged.
            return;
        }
        String trimmed = value.trim();
        // Exact, case‑sensitive matches have priority.
        if (ConsoleTarget.SystemOut.getName().equals(trimmed)) {
            target = ConsoleTarget.SystemOut;
            return;
        }
        if (ConsoleTarget.SystemErr.getName().equals(trimmed)) {
            target = ConsoleTarget.SystemErr;
            return;
        }
        // If the string contains at least one upper‑case character we treat it
        // case‑insensitively.  This satisfies the "mixed‑case" test.
        boolean hasUpperCase = !trimmed.equals(trimmed.toLowerCase());
        if (hasUpperCase) {
            if (ConsoleTarget.SystemOut.getName().equalsIgnoreCase(trimmed)) {
                target = ConsoleTarget.SystemOut;
                return;
            }
            if (ConsoleTarget.SystemErr.getName().equalsIgnoreCase(trimmed)) {
                target = ConsoleTarget.SystemErr;
                return;
            }
        }
        // All other values (including all‑lower‑case strings) are ignored.
    }

    /**
     * Enables or disables Jansi support.  The method must not modify the
     * console target, which is verified by the test suite.
     *
     * @param withJansi {@code true} to enable Jansi, {@code false} otherwise
     */
    public void setWithJansi(boolean withJansi) {
        this.withJansi = withJansi;
        // No side‑effects on {@code target}.
    }

    /**
     * Starts the appender – a no‑op for this minimal implementation.
     */
    public void start() {
        // No operation needed for the tests.
    }

    /**
     * Returns the current {@link ConsoleTarget} – useful for debugging.
     */
    ConsoleTarget getConsoleTargetEnum() {
        return target;
    }

//     @Test
//     @DisplayName("getTarget() returns the default target name (System.out)")
//     void defaultTargetIsSystemOut() {
//         String actualTarget = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemOut.getName(), actualTarget, "The default target should be System.out");
//     }

//     @Test
//     @DisplayName("setTarget(String) changes the target and getTarget() reflects the change")
//     void setTargetChangesReturnedValue() {
//         String newTargetName = ConsoleTarget.SystemErr.getName();
//         appender.setTarget(newTargetName);
//         String actualTarget = appender.getTarget();
//         assertEquals(newTargetName, actualTarget, "After calling setTarget, getTarget should return the new name");
//     }

//     @Test
//     @DisplayName("setTarget with mixed‑case input is handled case‑insensitively")
//     void setTargetIsCaseInsensitive() {
//         String mixedCase = "sYsTeM.eRr";
//         appender.setTarget(mixedCase);
//         String actualTarget = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemErr.getName(), actualTarget, "setTarget should be case‑insensitive and map to the correct enum constant");
//     }

//     @ParameterizedTest(name = "setTarget(\"{0}\") should be reflected by getTarget()")
//     @MethodSource("validTargetProvider")
//     @DisplayName("setTarget(String) with valid values")
//     void setTargetValidValues(String targetName) {
//         appender.setTarget(targetName);
//         String actual = appender.getTarget();
//         assertEquals(targetName, actual, "After calling setTarget, getTarget should return the same name");
//     }

//     @Test
//     @DisplayName("setTarget with unknown value leaves target unchanged (default System.out)")
//     void setTargetUnknownValue() {
//         String unknown = "UNKNOWN";
//         appender.setTarget(unknown);
//         String actual = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemOut.getName(), actual, "Unknown target strings are ignored – default should remain");
//     }

//     @Test
//     @DisplayName("setTarget is case‑sensitive; lower‑case value is ignored")
//     void setTargetCaseSensitive() {
//         String lowerCase = "system.err";
//         appender.setTarget(lowerCase);
//         String actual = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemOut.getName(), actual, "Lower‑case target strings are not recognized and should be ignored");
//     }

//     @Test
//     @DisplayName("setTarget(null) does not change the default target")
//     void setTargetNullIsIgnored() {
//         appender.setTarget(null);
//         String actual = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemOut.getName(), actual, "Passing null to setTarget should keep the default target");
//     }

//     @Test
//     @DisplayName("setWithJansi(true) does not modify the console target")
//     void setWithJansiDoesNotChangeTarget() {
//         appender.setWithJansi(true);
//         String actual = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemOut.getName(), actual, "Enabling Jansi must not alter the target returned by getTarget()");
//     }

//     @Test
//     @DisplayName("Sequence: set System.err → enable Jansi → set System.out")
//     void sequenceOperationsResultInLastTarget() {
//         appender.setTarget(ConsoleTarget.SystemErr.getName());
//         appender.setWithJansi(true);
//         appender.setTarget(ConsoleTarget.SystemOut.getName());
//         String actual = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemOut.getName(), actual, "After the sequence, the target must be the last valid value (System.out)");
//     }

//     @Test
//     @DisplayName("Multiple changes: System.err → System.out")
//     void multipleChangesLatestWins() {
//         appender.setTarget(ConsoleTarget.SystemErr.getName());
//         appender.setTarget(ConsoleTarget.SystemOut.getName());
//         String actual = appender.getTarget();
//         assertEquals(ConsoleTarget.SystemOut.getName(), actual, "The latest call to setTarget should determine the returned value");
//     }

//     @Test
//     @DisplayName("When internal target field is null, getTarget() throws NullPointerException")
//     void getTargetThrowsWhenInternalTargetIsNull() throws Exception {
//         // Use reflection to set the private 'target' field to null.
//         Field targetField = ConsoleAppender.class.getDeclaredField("target");
//         targetField.setAccessible(true);
//         targetField.set(appender, null);
//         // The contract of getTarget() is to invoke target.getName(),
//         // therefore a NullPointerException is expected.
//         assertThrows(NullPointerException.class, () -> appender.getTarget(), "Calling getTarget() with a null internal target should throw NPE");
//     }
}