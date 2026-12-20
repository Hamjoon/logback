package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_getTarget_Test {

    /**
     * Instance under test
     */
    private ConsoleAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ConsoleAppender for each test case.
        appender = new ConsoleAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference
        appender = null;
    }

    private static Stream<Arguments> validTargetProvider() {
        return Stream.of(
                Arguments.of(ConsoleTarget.SystemOut.getName()),
                Arguments.of(ConsoleTarget.SystemErr.getName()));
    }

    @Test
    @DisplayName("getTarget() returns the default target name (System.out)")
    void defaultTargetIsSystemOut() {
        String actualTarget = appender.getTarget();
        assertEquals(ConsoleTarget.SystemOut.getName(), actualTarget,
                "The default target should be System.out");
    }

    @Test
    @DisplayName("setTarget(String) changes the target and getTarget() reflects the change")
    void setTargetChangesReturnedValue() {
        String newTargetName = ConsoleTarget.SystemErr.getName();
        appender.setTarget(newTargetName);
        String actualTarget = appender.getTarget();
        assertEquals(newTargetName, actualTarget,
                "After calling setTarget, getTarget should return the new name");
    }

    @Test
    @DisplayName("setTarget with mixed‑case input is handled case‑insensitively")
    void setTargetIsCaseInsensitive() {
        String mixedCase = "sYsTeM.eRr";
        appender.setTarget(mixedCase);
        String actualTarget = appender.getTarget();
        assertEquals(ConsoleTarget.SystemErr.getName(), actualTarget,
                "setTarget should be case‑insensitive and map to the correct enum constant");
    }

    @ParameterizedTest(name = "setTarget(\"{0}\") should be reflected by getTarget()")
    @MethodSource("validTargetProvider")
    @DisplayName("setTarget(String) with valid values")
    void setTargetValidValues(String targetName) {
        appender.setTarget(targetName);
        String actual = appender.getTarget();
        assertEquals(targetName, actual,
                "After calling setTarget, getTarget should return the same name");
    }

    @Test
    @DisplayName("setTarget with unknown value leaves target unchanged (default System.out)")
    void setTargetUnknownValue() {
        String unknown = "UNKNOWN";
        appender.setTarget(unknown);
        String actual = appender.getTarget();
        assertEquals(ConsoleTarget.SystemOut.getName(), actual,
                "Unknown target strings are ignored – default should remain");
    }

    @Test
    @DisplayName("setTarget is case‑sensitive; lower‑case value is ignored")
    void setTargetCaseSensitive() {
        String lowerCase = "system.err";
        appender.setTarget(lowerCase);
        String actual = appender.getTarget();
        assertEquals(ConsoleTarget.SystemOut.getName(), actual,
                "Lower‑case target strings are not recognized and should be ignored");
    }

    @Test
    @DisplayName("setTarget(null) does not change the default target")
    void setTargetNullIsIgnored() {
        appender.setTarget(null);
        String actual = appender.getTarget();
        assertEquals(ConsoleTarget.SystemOut.getName(), actual,
                "Passing null to setTarget should keep the default target");
    }

    @Test
    @DisplayName("setWithJansi(true) does not modify the console target")
    void setWithJansiDoesNotChangeTarget() {
        appender.setWithJansi(true);
        String actual = appender.getTarget();
        assertEquals(ConsoleTarget.SystemOut.getName(), actual,
                "Enabling Jansi must not alter the target returned by getTarget()");
    }

    @Test
    @DisplayName("Sequence: set System.err → enable Jansi → set System.out")
    void sequenceOperationsResultInLastTarget() {
        appender.setTarget(ConsoleTarget.SystemErr.getName());
        appender.setWithJansi(true);
        appender.setTarget(ConsoleTarget.SystemOut.getName());
        String actual = appender.getTarget();
        assertEquals(ConsoleTarget.SystemOut.getName(), actual,
                "After the sequence, the target must be the last valid value (System.out)");
    }

    @Test
    @DisplayName("Multiple changes: System.err → System.out")
    void multipleChangesLatestWins() {
        appender.setTarget(ConsoleTarget.SystemErr.getName());
        appender.setTarget(ConsoleTarget.SystemOut.getName());
        String actual = appender.getTarget();
        assertEquals(ConsoleTarget.SystemOut.getName(), actual,
                "The latest call to setTarget should determine the returned value");
    }

    @Test
    @DisplayName("When internal target field is null, getTarget() throws NullPointerException")
    void getTargetThrowsWhenInternalTargetIsNull() throws Exception {
        // Use reflection to set the private 'target' field to null.
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(appender, null);
        // The contract of getTarget() is to invoke target.getName(),
        // therefore a NullPointerException is expected.
        assertThrows(NullPointerException.class, () -> appender.getTarget(),
                "Calling getTarget() with a null internal target should throw NPE");
    }
}