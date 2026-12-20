package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YellowCompositeConverter_getForegroundColorCode_Test {

    private YellowCompositeConverter<Object> converter;

    /**
     * Simple user‑defined class used to verify that an arbitrary custom type is
     * also ignored by the converter.
     */
    static class CustomEvent {

        private final String name;

        CustomEvent(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomEvent{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test.
        converter = new YellowCompositeConverter<>();
    }

    /**
     * Supplies the different event objects required by the test cases.
     */
    static Stream<Arguments> eventProvider() {
        // 1. null event
        Arguments caseNull = Arguments.of((Object) null);
        // 2. plain Object instance
        Arguments caseObject = Arguments.of(new Object());
        // 3. String instance
        Arguments caseString = Arguments.of("sample string");
        // 4. Integer (autoboxed)
        Arguments caseInteger = Arguments.of(Integer.valueOf(12345));
        // 5. Primitive array
        Arguments caseIntArray = Arguments.of(new int[] { 1, 2, 3 });
        // 6. User‑defined custom event
        Arguments caseCustom = Arguments.of(new CustomEvent("test"));
        // 7. Dynamic proxy implementing Runnable
        InvocationHandler handler = (proxy, method, args) -> null;
        Object proxyInstance = Proxy.newProxyInstance(YellowCompositeConverter_getForegroundColorCode_Test.class.getClassLoader(), new Class[] { Runnable.class }, handler);
        Arguments caseProxy = Arguments.of(proxyInstance);
        return Stream.of(caseNull, caseObject, caseString, caseInteger, caseIntArray, caseCustom, caseProxy);
    }

    @Test
    void getForegroundColorCode_returnsYellowAnsiCode() {
        // given: a mock event (type is irrelevant for this implementation)
        Object mockEvent = mock(Object.class);
        // when: the method under test is invoked
        String result = converter.getForegroundColorCode(mockEvent);
        // then: it should return the constant for yellow foreground
        assertEquals(ANSIConstants.YELLOW_FG, result, "YellowCompositeConverter should return the ANSI code for yellow foreground");
    }

    /**
     * Parameterized test that supplies a wide range of possible {@code event}
     * values (including {@code null}) and verifies that the method always
     * returns {@link ANSIConstants#YELLOW_FG}.
     */
    @ParameterizedTest(name = "{index}: event={0} -> YELLOW_FG")
    @MethodSource("eventProvider")
    void getForegroundColorCode_ignoresEventAndReturnsYellow(Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.YELLOW_FG, result, "Regardless of the event value, YellowCompositeConverter must return YELLOW_FG");
    }
}
