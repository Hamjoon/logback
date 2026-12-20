package ch.qos.logback.core.rolling;

// @ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_setCheckIncrement_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    /**
     * Duration expressed in milliseconds.
     */
    private final long milliseconds;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new SizeBasedTriggeringPolicy<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – not strictly required but makes the intent clear.
        policy = null;
    }

    /**
     * Provides a mixture of {@code null}, positive, zero and negative durations.
     * The {@link Duration} constructor expects a value in milliseconds.
     */
//     private static Stream<Arguments> provideDurations() {
//         return Stream.of(// null case
//         Arguments.of(null, null), // positive duration: 10 seconds -> 10_000 ms
//         Arguments.of(new Duration(10_000L), new Duration(10_000L)), // zero duration: 0 ms
//         Arguments.of(new Duration(0L), new Duration(0L)), // negative duration: -5 seconds -> -5_000 ms
//         Arguments.of(new Duration(-5_000L), new Duration(-5_000L)));
//     }

    /**
     * Returns the underlying duration in milliseconds.
     *
     * @return the duration in milliseconds.
     */
    public long getMilliseconds() {
        return milliseconds;
    }

//     @Test
//     void setCheckIncrement_assignsProvidedDuration() {
//         // given
//         // 5 seconds
//         Duration expected = new Duration(5_000L);
//         // when
//         policy.setCheckIncrement(expected);
//         // then
//         assertSame(expected, policy.getCheckIncrement(), "The checkIncrement field should return the exact Duration instance that was set.");
//     }

//     @Test
//     void setCheckIncrement_allowsNullValue() {
//         // given
//         Duration nullDuration = null;
//         // when
//         policy.setCheckIncrement(nullDuration);
//         // then
//         assertNull(policy.getCheckIncrement(), "The checkIncrement field should be null after setting a null value.");
//     }

//     @ParameterizedTest(name = "[{index}] setCheckIncrement({0}) → getCheckIncrement() = {1}")
//     @MethodSource("provideDurations")
//     void setCheckIncrement_variousValues(Duration input, Duration expected) {
//         // when
//         policy.setCheckIncrement(input);
//         // then
//         if (expected == null) {
//             assertNull(policy.getCheckIncrement(), "Expected null after setting a null Duration.");
//         } else {
//             assertEquals(expected, policy.getCheckIncrement(), "The getter should return a Duration equal to the one that was set.");
//         }
//     }

//     @Test
//     void setCheckIncrement_secondCallOverridesFirst() {
//         // first call – 1 minute (60_000 ms)
//         Duration first = new Duration(60_000L);
//         policy.setCheckIncrement(first);
//         assertEquals(first, policy.getCheckIncrement(), "After the first call the getter should return the first Duration.");
//         // second call – 2 minutes (120_000 ms)
//         Duration second = new Duration(120_000L);
//         policy.setCheckIncrement(second);
//         // the last value must win
//         assertEquals(second, policy.getCheckIncrement(), "After the second call the getter should return the second Duration, overriding the first.");
//     }

    /**
     * Returns a human‑readable representation of the duration.
     * The format matches the one used by Logback (e.g. {@code <10 seconds>}).
     *
     * @return a string representation of this duration.
     */
    @Override
    public String toString() {
        // Simple implementation that mirrors the original Logback format.
        // For values that are an exact number of seconds we show seconds,
        // otherwise we fall back to milliseconds.
        if (milliseconds % 1000 == 0) {
            long seconds = milliseconds / 1000;
            return "<" + seconds + " seconds>";
        }
        return "<" + milliseconds + " milliseconds>";
    }

    /**
     * Two {@code Duration} objects are considered equal when they represent the
     * same amount of time, regardless of whether they are the same instance.
     *
     * @param o the object to compare with.
     * @return {@code true} if {@code o} is a {@code Duration} with the same
     *         millisecond value; {@code false} otherwise.
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o) {
//             // same instance
//             return true;
//         }
//         if (!(o instanceof Duration)) {
//             // not a Duration
//             return false;
//         }
//         Duration other = (Duration) o;
//         return this.milliseconds == other.milliseconds;
//     }

    /**
     * Consistent with {@link #equals(Object)}.
     *
     * @return a hash code derived from the millisecond value.
     */
    @Override
    public int hashCode() {
        return Long.hashCode(milliseconds);
    }
}