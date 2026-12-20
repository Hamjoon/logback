package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_getTarget_Test {

    /**
     * Supplies the valid target names recognised by {@code ConsoleAppender#setTarget}.
     */
    private static Stream<String> validTargetProvider() {
        return Stream.of(ConsoleTarget.SystemOut.getName(), ConsoleTarget.SystemErr.getName());
    }

    @Test
    void defaultTargetShouldBeSystemOut() {
        // given
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        // when
        String actualTarget = appender.getTarget();
        // then
        assertEquals(ConsoleTarget.SystemOut.getName(), actualTarget, "The default target should be SystemOut");
    }

    @Test
    void setTargetShouldUpdateReturnedValue() {
        // given
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        String newTargetName = ConsoleTarget.SystemErr.getName();
        // when
        appender.setTarget(newTargetName);
        String actualTarget = appender.getTarget();
        // then
        assertEquals(newTargetName, actualTarget, "After calling setTarget, getTarget should return the new name");
    }

    @Test
    void getTargetShouldThrowNPEWhenInternalTargetIsNull() throws Exception {
        // given: a freshly created appender
        ConsoleAppender<String> appender = new ConsoleAppender<>();
        // forcibly set the protected 'target' field to null via reflection
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(appender, null);
        // when / then: invoking getTarget() must throw NullPointerException
        assertThrows(NullPointerException.class, appender::getTarget, "If the internal 'target' field is null, getTarget() should throw NPE");
    }
}