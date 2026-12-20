package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;

// class ConsoleAppender_getTarget_Test extends AppenderBase<E> {

    /**
     * Instance under test.
     */
    private ConsoleAppender<String> appender;

    /**
     * The current console target.  It is initialised to {@code System.out}.
     */
    protected ConsoleTarget target = ConsoleTarget.SystemOut;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new ConsoleAppender<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector
        // when many test classes are executed together.
        appender = null;
    }

    /**
     * Returns the name of the current target (e.g. {@code "System.out"} or
     * {@code "System.err"}).
     *
     * @return the target name
     * @throws NullPointerException if the internal {@code target} field has
     *         been set to {@code null} (as exercised by one of the tests)
     */
    public String getTarget() {
        if (target == null) {
            throw new NullPointerException("Console target is null");
        }
        return target.getName();
    }

    /**
     * Sets the console target.
     *
     * <p>Recognised values are the names returned by
     * {@link ConsoleTarget#SystemOut} and {@link ConsoleTarget#SystemErr}.
     * Any other value results in an {@link IllegalArgumentException}.</p>
     *
     * @param targetStr the name of the desired target
     * @throws IllegalArgumentException if {@code targetStr} is {@code null}
     *         or does not correspond to a known target
     */
    public void setTarget(String targetStr) {
        if (targetStr == null) {
            throw new IllegalArgumentException("Target name cannot be null");
        }
        if (ConsoleTarget.SystemOut.getName().equalsIgnoreCase(targetStr)) {
            this.target = ConsoleTarget.SystemOut;
        } else if (ConsoleTarget.SystemErr.getName().equalsIgnoreCase(targetStr)) {
            this.target = ConsoleTarget.SystemErr;
        } else {
            throw new IllegalArgumentException("Invalid console target: " + targetStr);
        }
    }

//     @Test
//     @DisplayName("getTarget() returns the default target name (System.out)")
    void defaultTargetShouldBeSystemOut() {
        // given – the appender is freshly created (see @BeforeEach)
        // when
        String actual = appender.getTarget();
        // then
//         assertEquals(ConsoleTarget.SystemOut.getName(), actual, "The default target should be System.out");
    }

//     @Test
//     @DisplayName("getTarget() reflects a target set via setTarget(String)")
//     void setTargetShouldChangeReturnedValue() {
//         // given
//         String newTargetName = ConsoleTarget.SystemErr.getName();
//         // when
//         appender.setTarget(newTargetName);
//         String actual = appender.getTarget();
//         // then
//         assertEquals(newTargetName, actual, "After calling setTarget, getTarget should return the new name");
//     }

//     @Test
//     @DisplayName("setTarget throws IllegalArgumentException for unknown target")
//     void setTargetWithInvalidNameShouldThrow() {
//         // given
//         String invalidName = "UNKNOWN";
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> appender.setTarget(invalidName), "Setting an unknown target name should raise IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("getTarget() throws NullPointerException when internal target is null")
//     void getTargetWhenInternalTargetIsNullShouldThrow() throws Exception {
//         // given – use reflection to set the protected 'target' field to null
//         Field targetField = ConsoleAppender.class.getDeclaredField("target");
//         targetField.setAccessible(true);
//         targetField.set(appender, null);
//         // when / then
//         assertThrows(NullPointerException.class, () -> appender.getTarget(), "Calling getTarget() with a null internal target should throw NullPointerException");
//     }

    /**
     * No‑op implementation – the tests never call {@code append}.
     */
//     @Override
//     protected void append(E eventObject) {
//         // intentionally left blank
//     }
}