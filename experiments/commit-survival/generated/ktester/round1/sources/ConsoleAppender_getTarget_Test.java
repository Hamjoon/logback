package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class ConsoleAppender_getTarget_Test {

    /**
     * Instance under test.
     */
    private ConsoleAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new ConsoleAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector
        // when many test classes are executed together.
        appender = null;
    }

    @Test
    @DisplayName("getTarget() returns the default target name (System.out)")
    void defaultTargetShouldBeSystemOut() {
        // given – the appender is freshly created (see @BeforeEach)
        // when
        String actual = appender.getTarget();
        // then
        assertEquals(ConsoleTarget.SystemOut.getName(), actual, "The default target should be System.out");
    }

    @Test
    @DisplayName("getTarget() reflects a target set via setTarget(String)")
    void setTargetShouldChangeReturnedValue() {
        // given
        String newTargetName = ConsoleTarget.SystemErr.getName();
        // when
        appender.setTarget(newTargetName);
        String actual = appender.getTarget();
        // then
        assertEquals(newTargetName, actual, "After calling setTarget, getTarget should return the new name");
    }

    @Test
    @DisplayName("setTarget throws IllegalArgumentException for unknown target")
    void setTargetWithInvalidNameShouldThrow() {
        // given
        String invalidName = "UNKNOWN";
        // when / then
        assertThrows(IllegalArgumentException.class, () -> appender.setTarget(invalidName), "Setting an unknown target name should raise IllegalArgumentException");
    }

    @Test
    @DisplayName("getTarget() throws NullPointerException when internal target is null")
    void getTargetWhenInternalTargetIsNullShouldThrow() throws Exception {
        // given – use reflection to set the protected 'target' field to null
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(appender, null);
        // when / then
        assertThrows(NullPointerException.class, () -> appender.getTarget(), "Calling getTarget() with a null internal target should throw NullPointerException");
    }
}
