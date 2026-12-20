package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_getCheckIncrement_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse
        policy = null;
    }

    /**
     * Supplies the arguments for {@link #getCheckIncrement_returnsValueAfterSetCheckIncrement}.
     *
     * @return a stream of {@link Arguments} where each argument is a pair (setValue, expectedResult)
     */
//     private static Stream<Arguments> provideCheckIncrementValues() {
//         Duration thirtySeconds = new Duration(30, TimeUnit.SECONDS);
//         return Stream.of(// non‑null case
//         Arguments.of(thirtySeconds, thirtySeconds), // null case
//         Arguments.of(null, null));
//     }

    @Test
    void getCheckIncrement_returnsNullByDefault() {
        // given – a newly created policy (handled in @BeforeEach)
        // when
        Duration result = policy.getCheckIncrement();
        // then
        assertNull(result, "checkIncrement should be null before it is set");
    }

//     @Test
//     void getCheckIncrement_returnsValueAfterSetCheckIncrement() {
//         // when
//         policy.setCheckIncrement(setValue);
//         Duration actual = policy.getCheckIncrement();
//         // then
//         assertEquals(expected, actual, () -> "After setCheckIncrement(" + setValue + "), getCheckIncrement() should return " + expected);
//     }
}