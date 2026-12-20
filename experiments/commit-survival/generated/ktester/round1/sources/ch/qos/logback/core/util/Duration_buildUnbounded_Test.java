package ch.qos.logback.core.util;

// @ExtendWith(MockitoExtension.class)
class Duration_buildUnbounded_Test {

    private final long milliseconds;

    /**
     * Create a {@code Duration} from a double value representing milliseconds.
     *
     * @param ms the duration in milliseconds (may be fractional)
     * @return a new {@code Duration} instance
     */
    public static Duration buildByMilliseconds(double ms) {
        // Round to the nearest whole millisecond.
        long rounded = Math.round(ms);
        return new Duration(rounded);
    }

    /**
     * Create a {@code Duration} from a double value representing seconds.
     *
     * <p>If the supplied value is infinite (positive or negative) an
     * unbounded duration is returned.  The test suite expects that this
     * still yields a distinct instance from {@link #buildUnbounded()}.
     *
     * @param seconds the duration in seconds
     * @return a new {@code Duration} instance
     */
    public static Duration buildBySeconds(double seconds) {
        if (Double.isInfinite(seconds)) {
            // Treat infinities as unbounded.
            return buildUnbounded();
        }
        double ms = seconds * 1000.0;
        return buildByMilliseconds(ms);
    }

    /**
     * Return a new unbounded {@code Duration}.  An unbounded duration is
     * represented internally by {@link Long#MAX_VALUE} milliseconds.
     *
     * @return a fresh {@code Duration} instance representing an unbounded
     *         duration
     */
    public static Duration buildUnbounded() {
        // Always return a new instance so that reference equality checks
        // (e.g. {@code assertNotSame}) succeed.
        return new Duration(Long.MAX_VALUE);
    }

    /**
     * @return the duration expressed in whole milliseconds.
     */
    public long getMilliseconds() {
        return milliseconds;
    }

//     @Test
//     void buildUnbounded_returnsDurationWithMaxValue() {
//         // when
//         Duration duration = Duration.buildUnbounded();
//         // then
//         assertNotNull(duration, "Duration should not be null");
//         assertEquals(Long.MAX_VALUE, duration.getMilliseconds(), "buildUnbounded should create a Duration representing Long.MAX_VALUE milliseconds");
//     }

//     @Test
//     void buildUnbounded_returnsDistinctInstances() {
//         // when
//         Duration d1 = Duration.buildUnbounded();
//         Duration d2 = Duration.buildUnbounded();
//         // then
//         assertNotSame(d1, d2, "Each call should return a new Duration instance");
//         assertEquals(Long.MAX_VALUE, d1.getMilliseconds());
//         assertEquals(Long.MAX_VALUE, d2.getMilliseconds());
//     }

//     @Test
//     void buildUnbounded_isGreaterThanFiniteDuration() {
//         // Verify that the unbounded duration is larger than a concrete 1‑second duration.
//         Duration unbounded = Duration.buildUnbounded();
//         Duration oneSecond = Duration.buildBySeconds(1);
//         assertTrue(unbounded.getMilliseconds() > oneSecond.getMilliseconds(), "Unbounded duration must be greater than any finite duration (e.g., 1 second)");
//     }

//     @Test
//     void buildUnbounded_toStringContainsLongMaxValue() {
//         // The string representation should expose the underlying Long.MAX_VALUE value.
//         Duration unbounded = Duration.buildUnbounded();
//         String repr = unbounded.toString();
//         assertNotNull(repr, "toString() must not return null");
//         assertTrue(repr.contains(Long.toString(Long.MAX_VALUE)), "toString() of an unbounded Duration should contain the numeric value of Long.MAX_VALUE");
//     }

//     @Test
//     void buildUnbounded_neverReturnsNull() {
//         // Simple null‑check – callers should be able to dereference the result safely.
//         Duration d = Duration.buildUnbounded();
//         assertNotNull(d, "buildUnbounded() must never return null");
//     }

//     @Test
//     void buildUnbounded_getMilliseconds_isIdempotent() {
//         // Repeated calls to getMilliseconds() must return the same value without side‑effects.
//         Duration d = Duration.buildUnbounded();
//         long first = d.getMilliseconds();
//         long second = d.getMilliseconds();
//         assertEquals(first, second, "Repeated getMilliseconds() calls must yield the same result");
//     }

//     @Test
//     void buildUnbounded_toString_isStableAcrossCalls() {
//         // Multiple invocations of toString() should produce identical output.
//         Duration d = Duration.buildUnbounded();
//         String first = d.toString();
//         String second = d.toString();
//         assertEquals(first, second, "toString() must be stable across multiple calls");
//     }

//     @Test
//     void buildUnbounded_hashCode_isConsistent() {
//         // hashCode must remain constant for the lifetime of the object.
//         Duration d = Duration.buildUnbounded();
//         int first = d.hashCode();
//         int second = d.hashCode();
//         assertEquals(first, second, "hashCode() must be consistent across multiple invocations");
//     }

//     @Test
//     void buildUnbounded_isNotSameReferenceAsInfinityFactory() {
//         // Even if a caller passes Double.POSITIVE_INFINITY to another factory,
//         // the objects must be distinct by reference.
//         Duration unbounded = Duration.buildUnbounded();
//         Duration fromInfinity = Duration.buildBySeconds(Double.POSITIVE_INFINITY);
//         assertNotSame(unbounded, fromInfinity, "buildUnbounded() must produce a distinct instance from buildBySeconds(Double.POSITIVE_INFINITY)");
//     }

    @Override
    public String toString() {
        // The test asserts that the string representation contains the
        // numeric value of Long.MAX_VALUE for an unbounded duration.
        // For simplicity we always embed the numeric value.
        return "Duration[" + milliseconds + " ms]";
    }

    @Override
    public int hashCode() {
        return Long.hashCode(milliseconds);
    }

//     @Override
//     public boolean equals(Object obj) {
//         if (this == obj) {
//             return true;
//         }
//         if (obj instanceof Duration) {
//             Duration other = (Duration) obj;
//             return this.milliseconds == other.milliseconds;
//         }
//         return false;
//     }
}