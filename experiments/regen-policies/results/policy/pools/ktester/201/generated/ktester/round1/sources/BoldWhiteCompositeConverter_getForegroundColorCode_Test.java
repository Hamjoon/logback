package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.WHITE_FG;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BoldWhiteCompositeConverter_getForegroundColorCode_Test {

    private BoldWhiteCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        converter = new BoldWhiteCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /**
     * Supplies a stream of arguments covering all test cases described in the JSON
     * specification. Each argument consists of:
     * <ul>
     *   <li>the event object to pass to the method</li>
     *   <li>a human‑readable description used in the test name and assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> provideEvents() {
        return Stream.of(arguments("sample string event", "typical non‑null String event"), arguments(null, "null event"), arguments(new Date(), "Date event"), arguments(123, "Integer (wrapper) event"), arguments(new Object(), "generic Object event"), arguments(new int[] { 1, 2, 3 }, "primitive int array event"), arguments((Runnable) () -> {
            // no‑op lambda
        }, "Runnable lambda event"), arguments(Collections.emptyList(), "empty List event"), arguments(new AtomicInteger(5), "AtomicInteger event"), arguments(LocalDate.now(), "LocalDate event"), arguments(new StringBuilder("test"), "StringBuilder (mutable CharSequence) event"));
    }

    @Test
    void getForegroundColorCode_returnsBoldWhiteConstant() {
        // GIVEN
        // the event is irrelevant for this converter
        Object dummyEvent = new Object();
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        assertEquals(BOLD + WHITE_FG, result, "BoldWhiteCompositeConverter should return the concatenation of BOLD and WHITE_FG");
    }

    /**
     * Parameterized test that feeds a variety of event objects (including {@code null})
     * to {@link BoldWhiteCompositeConverter#getForegroundColorCode(Object)} and verifies
     * that the returned value is always the concatenation of {@link ANSIConstants#BOLD}
     * and {@link ANSIConstants#WHITE_FG}.
     *
     * The different event types demonstrate that the generic type parameter is
     * irrelevant for this converter.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideEvents")
    void getForegroundColorCode_returnsBoldWhiteConstant_forVariousEvents(Object event, String description) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(BOLD + WHITE_FG, result, "BoldWhiteCompositeConverter should return the constant for " + description);
    }
}
