package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BLUE_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

class BoldBlueCompositeConverter_getForegroundColorCode_Test {

    /**
     * Instance under test – created once per test method.
     */
    private BoldBlueCompositeConverter<Object> converter;

    /**
     * Simple user‑defined event class used in one of the test cases.
     */
    static class CustomEvent {

        private final String payload;

        CustomEvent(String payload) {
            this.payload = payload;
        }

        public String getPayload() {
            return payload;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The converter does not require any constructor arguments.
        converter = new BoldBlueCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure a clean state for the next test.
        converter = null;
    }

    /**
     * Supplies a stream of arguments covering all test cases described in the JSON spec.
     *
     * @return stream of {@link Arguments}
     */
    static Stream<Arguments> eventProvider() {
        // 1. null event
        Arguments caseNull = arguments("null event – method should ignore the argument", null, BOLD + BLUE_FG);
        // 2. plain Object instance
        Arguments caseObject = arguments("non‑null Object instance – should be ignored", new Object(), BOLD + BLUE_FG);
        // 3. empty Object array
        Arguments caseEmptyArray = arguments("empty Object array – should be ignored", new Object[0], BOLD + BLUE_FG);
        // 4. String instance
        Arguments caseString = arguments("String instance – should be ignored", "sample string", BOLD + BLUE_FG);
        // 5. Integer instance
        Arguments caseInteger = arguments("Integer instance – should be ignored", Integer.valueOf(42), BOLD + BLUE_FG);
        // 6. Mockito mock that throws on any method call
        Object throwingMock = mock(Object.class, invocation -> {
            throw new RuntimeException("unexpected call");
        });
        Arguments caseThrowingMock = arguments("Mockito mock that throws on any method – method must not invoke the mock", throwingMock, BOLD + BLUE_FG);
        // 7. Dynamic proxy that throws on any method call
        Object throwingProxy = Proxy.newProxyInstance(BoldBlueCompositeConverter_getForegroundColorCode_Test.class.getClassLoader(), new Class[] { Runnable.class }, (proxy, method, args) -> {
            throw new IllegalStateException("should not be called");
        });
        Arguments caseThrowingProxy = arguments("Dynamic proxy that throws on any method – should not be invoked", throwingProxy, BOLD + BLUE_FG);
        // 8. Custom user‑defined event object
        Arguments caseCustomEvent = arguments("CustomEvent instance – content must be ignored", new CustomEvent("payload"), BOLD + BLUE_FG);
        // 9. Repeated null to verify idempotence
        Arguments caseRepeatedNull = arguments("Repeated null – method must consistently return the same sequence", null, BOLD + BLUE_FG);
        return Stream.of(caseNull, caseObject, caseEmptyArray, caseString, caseInteger, caseThrowingMock, caseThrowingProxy, caseCustomEvent, caseRepeatedNull);
    }

    @Test
    void getForegroundColorCode_returnsBoldBlueEscapeSequence() {
        // GIVEN – an event (the implementation ignores it, so we can pass null)
        Object event = null;
        // WHEN – the method under test is invoked
        String result = converter.getForegroundColorCode(event);
        // THEN – the result must be the concatenation of BOLD and BLUE_FG constants
        String expected = BOLD + BLUE_FG;
        assertEquals(expected, result, "The foreground color code should be the ANSI sequence for bold blue.");
    }

    /**
     * Parameterized test that verifies the method returns the constant bold‑blue ANSI
     * sequence for a variety of {@code event} arguments.
     *
     * @param description textual description of the test case (used only for readability)
     * @param event       the event object passed to {@code getForegroundColorCode}
     * @param expected   the expected ANSI escape sequence (should equal {@code BOLD + BLUE_FG})
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsBoldBlueForVariousEvents(String description, Object event, String expected) {
        // WHEN – invoke the method under test
        String result = converter.getForegroundColorCode(event);
        // THEN – the result must be the concatenation of BOLD and BLUE_FG constants
        assertEquals(expected, result, () -> "Failed for case: " + description + ". Expected the bold‑blue ANSI sequence.");
    }
}
