package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Duration_getMilliseconds_Test {

    /**
     * A reusable Duration instance created in {@link #setupBeforeEach()}
     */
    private Duration durationFromConstructor;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a Duration with a known millisecond value.
        durationFromConstructor = new Duration(12345L);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        durationFromConstructor = null;
    }

    /**
     * Supplies the arguments for {@link #getMilliseconds_fromFactoryMethodsParameterized}.
     */
    private static Stream<Arguments> provideFactoryDurations() {
        return Stream.of(// 0 milliseconds (edge case)
        arguments(0L, (Supplier<Duration>) () -> Duration.buildByMilliseconds(0), "Duration.buildByMilliseconds(0) should yield 0 ms"), // 1.5 seconds → 1500 ms (fractional seconds)
        arguments(1500L, (Supplier<Duration>) () -> Duration.buildBySeconds(1.5), "Duration.buildBySeconds(1.5) should truncate to 1500 ms"), // 2 minutes → 120 000 ms
        arguments(120_000L, (Supplier<Duration>) () -> Duration.buildByMinutes(2), "Duration.buildByMinutes(2) should yield 120 000 ms"), // 2 hours → 7 200 000 ms
        arguments(7_200_000L, (Supplier<Duration>) () -> Duration.buildByHours(2), "Duration.buildByHours(2) should yield 7 200 000 ms"), // 2 days → 172 800 000 ms
        arguments(172_800_000L, (Supplier<Duration>) () -> Duration.buildByDays(2), "Duration.buildByDays(2) should yield 172 800 000 ms"), // Unbounded duration → Long.MAX_VALUE
        arguments(Long.MAX_VALUE, (Supplier<Duration>) Duration::buildUnbounded, "Duration.buildUnbounded() should yield Long.MAX_VALUE"), // Negative milliseconds (allowed by the API)
        arguments(-5_000L, (Supplier<Duration>) () -> Duration.buildByMilliseconds(-5_000), "Duration.buildByMilliseconds(-5000) should retain negative value"));
    }

    @Test
    @DisplayName("getMilliseconds() returns the value passed to the constructor")
    void getMilliseconds_fromConstructor() {
        assertEquals(12345L, durationFromConstructor.getMilliseconds(), "The milliseconds returned should match the constructor argument");
    }

    @Test
    @DisplayName("getMilliseconds() works with buildByMilliseconds(double)")
    void getMilliseconds_fromBuildByMilliseconds() {
        Duration d = Duration.buildByMilliseconds(2500.7);
        // The factory truncates fractional milliseconds.
        assertEquals(2500L, d.getMilliseconds(), "Fractional milliseconds should be truncated to the floor value");
    }

    @Test
    @DisplayName("getMilliseconds() works with buildBySeconds(double)")
    void getMilliseconds_fromBuildBySeconds() {
        Duration d = Duration.buildBySeconds(2.5);
        // 2.5 seconds → 2500 ms
        assertEquals(2500L, d.getMilliseconds(), "Seconds should be converted to milliseconds correctly");
    }

    @Test
    @DisplayName("getMilliseconds() works with buildByMinutes(double)")
    void getMilliseconds_fromBuildByMinutes() {
        Duration d = Duration.buildByMinutes(1.2);
        // 1.2 minutes → 1.2 * 60 * 1000 = 72000 ms
        assertEquals(72_000L, d.getMilliseconds(), "Minutes should be converted to milliseconds correctly");
    }

    @Test
    @DisplayName("getMilliseconds() works with buildByHours(double)")
    void getMilliseconds_fromBuildByHours() {
        Duration d = Duration.buildByHours(0.5);
        // 0.5 hour → 0.5 * 60 * 60 * 1000 = 1_800_000 ms
        assertEquals(1_800_000L, d.getMilliseconds(), "Hours should be converted to milliseconds correctly");
    }

    @Test
    @DisplayName("getMilliseconds() works with buildByDays(double)")
    void getMilliseconds_fromBuildByDays() {
        Duration d = Duration.buildByDays(1.0);
        // 1 day → 24 * 60 * 60 * 1000 = 86_400_000 ms
        assertEquals(86_400_000L, d.getMilliseconds(), "Days should be converted to milliseconds correctly");
    }

    @Test
    @DisplayName("getMilliseconds() works with buildUnbounded()")
    void getMilliseconds_fromBuildUnbounded() {
        Duration d = Duration.buildUnbounded();
        // By convention an unbounded duration is represented by Long.MAX_VALUE.
        assertEquals(Long.MAX_VALUE, d.getMilliseconds(), "Unbounded duration should be represented by Long.MAX_VALUE");
    }

    @Test
    @DisplayName("getMilliseconds() works with valueOf(String) for various inputs")
    void getMilliseconds_fromValueOf() {
        // Simple numeric string (milliseconds assumed)
        assertEquals(12L, Duration.valueOf("12").getMilliseconds());
        // Explicit millisecond unit (case‑insensitive, singular/plural)
        assertEquals(159L, Duration.valueOf("159 milli").getMilliseconds());
        assertEquals(15L, Duration.valueOf("15 millis").getMilliseconds());
        assertEquals(8L, Duration.valueOf("8 milliseconds").getMilliseconds());
        // Fractional milliseconds are truncated
        assertEquals(10L, Duration.valueOf("10.7 millisecond").getMilliseconds());
        // Seconds (various spellings / case)
        assertEquals(10_000L, Duration.valueOf("10 SECOnds").getMilliseconds());
        assertEquals(12_000L, Duration.valueOf("12seconde").getMilliseconds());
        assertEquals(14_000L, Duration.valueOf("14 SECONDES").getMilliseconds());
        assertEquals(12_000L, Duration.valueOf("12second").getMilliseconds());
        assertEquals(10_700L, Duration.valueOf("10.7 seconds").getMilliseconds());
        // Minutes
        assertEquals(60_000L, Duration.valueOf("1 minute").getMilliseconds());
        assertEquals(132_000L, Duration.valueOf("2.2 minutes").getMilliseconds());
        // Hours
        assertEquals(3_600_000L, Duration.valueOf("1 hour").getMilliseconds());
        assertEquals(15_120_000L, Duration.valueOf("4.2 hours").getMilliseconds());
        // Days
        assertEquals(432_000_000L, Duration.valueOf("5 days").getMilliseconds());
    }

    /**
     * Parameterized test that covers the additional factory‑method scenarios
     * described in the JSON test data (zero, fractional seconds, negative
     * values, etc.). Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the expected millisecond value</li>
     *   <li>a {@link Supplier} that creates the {@link Duration} under test</li>
     *   <li>a textual description used as the test name</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("provideFactoryDurations")
    @DisplayName("getMilliseconds() works with various build* factory methods (parameterized)")
    void getMilliseconds_fromFactoryMethodsParameterized(long expectedMillis, Supplier<Duration> durationSupplier, String description) {
        Duration d = durationSupplier.get();
        assertEquals(expectedMillis, d.getMilliseconds(), () -> "Failed for case: " + description);
    }
}