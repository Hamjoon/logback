package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Proxy;
import java.time.DayOfWeek;
import java.util.Collections;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BlackCompositeConverter_getForegroundColorCode_Test {

    /**
     * Supplies a stream of arguments representing the different event objects
     * described in the JSON test case specification.
     *
     * @return a stream of {@link Arguments} where each argument consists of
     *         the event instance and a textual description.
     */
    static Stream<Arguments> provideEventObjects() {
        // regular non‑null object
        Object regularObject = new Object();
        // mock of a typical Logback event type
        ch.qos.logback.core.spi.DeferredProcessingAware deferredMock = mock(ch.qos.logback.core.spi.DeferredProcessingAware.class);
        // mock of a generic interface (Serializable)
        java.io.Serializable serializableMock = mock(java.io.Serializable.class);
        // dynamic proxy implementing Runnable
        Runnable proxyRunnable = (Runnable) Proxy.newProxyInstance(BlackCompositeConverter_getForegroundColorCode_Test.class.getClassLoader(), new Class[] { Runnable.class }, (proxy, method, args) -> null);
        return Stream.of(// 1. regular non‑null event object
        Arguments.of(regularObject, "regular non‑null Object"), // 2. null event
        Arguments.of(null, "null event"), // 3. mock of DeferredProcessingAware
        Arguments.of(deferredMock, "mock DeferredProcessingAware"), // 4. plain String instance
        Arguments.of("sample string", "plain String"), // 5. Integer (autoboxed) value
        Arguments.of(Integer.valueOf(123), "Integer value"), // 6. int array
        Arguments.of(new int[] { 1, 2, 3 }, "int array"), // 7. empty List
        Arguments.of(Collections.emptyList(), "empty List"), // 8. enum constant
        Arguments.of(DayOfWeek.MONDAY, "DayOfWeek enum constant"), // 9. mock of Serializable
        Arguments.of(serializableMock, "mock Serializable"), //10. dynamic proxy implementing Runnable
        Arguments.of(proxyRunnable, "dynamic proxy Runnable"));
    }

    @Test
    void getForegroundColorCode_returnsBlackAnsiCode() {
        // given: a BlackCompositeConverter instance and any event object
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        Object dummyEvent = new Object();
        // when: the protected method is invoked (accessible because the test is in the same package)
        String colorCode = converter.getForegroundColorCode(dummyEvent);
        // then: the returned code must be the black foreground ANSI constant
        assertEquals(ANSIConstants.BLACK_FG, colorCode, "The foreground color code should be the ANSI black code");
    }
}
