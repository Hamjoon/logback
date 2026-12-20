package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import java.util.Objects;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class StatusBase_hashCode_Test {

    /**
     * Creates an {@link InfoStatus} instance and forces the supplied values
     * for {@code level}, {@code message} and {@code timestamp} using reflection.
     *
     * @param level     the status level to set
     * @param message   the message (may be {@code null})
     * @param timestamp the timestamp to set
     * @return a fully initialised {@link InfoStatus}
     */
    private static InfoStatus createInfoStatus(int level, String message, long timestamp) {
        // temporary values
        InfoStatus status = new InfoStatus(message == null ? "" : message, new Object());
        try {
            // level
            Field levelField = StatusBase.class.getDeclaredField("level");
            levelField.setAccessible(true);
            levelField.setInt(status, level);
            // message
            Field messageField = StatusBase.class.getDeclaredField("message");
            messageField.setAccessible(true);
            messageField.set(status, message);
            // timestamp
            Field timestampField = StatusBase.class.getDeclaredField("timestamp");
            timestampField.setAccessible(true);
            timestampField.setLong(status, timestamp);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set fields via reflection", e);
        }
        return status;
    }

    /**
     * Sets the {@code origin} and {@code throwable} fields on a {@link StatusBase}
     * instance using reflection.
     *
     * @param status    the status object to mutate
     * @param origin    the origin object (may be {@code null})
     * @param throwable the throwable (may be {@code null})
     */
    private static void setIgnoredFields(StatusBase status, Object origin, Throwable throwable) {
        try {
            Field originField = StatusBase.class.getDeclaredField("origin");
            originField.setAccessible(true);
            originField.set(status, origin);
            Field throwableField = StatusBase.class.getDeclaredField("throwable");
            throwableField.setAccessible(true);
            throwableField.set(status, throwable);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set ignored fields via reflection", e);
        }
    }

    // ---------- hashCode_computation ----------
    static Stream<Arguments> hashCodeComputationProvider() {
        return Stream.of(// typical non‑null values
        Arguments.of(0, "initial", 1622547800000L, Objects.hash(0, "initial", 1622547800000L)), // null message handling
        Arguments.of(2, null, 0L, Objects.hash(2, null, 0L)));
    }

    // ---------- hashCode_ignoresOtherFields ----------
    static Stream<Arguments> hashCodeIgnoresOtherFieldsProvider() {
        return Stream.of(Arguments.of(// first instance values
        4, "ignore", 1234567890L, "originA", new RuntimeException("first"), // second instance values (different origin & throwable)
        "originB", new IllegalStateException("second")));
    }

    // ---------- hashCode_negativeTimestamp ----------
    static Stream<Arguments> hashCodeNegativeTimestampProvider() {
        return Stream.of(Arguments.of(1, "negative", -1L, Objects.hash(1, "negative", -1L)));
    }

    // ---------- hashCode_maxLongTimestamp ----------
    static Stream<Arguments> hashCodeMaxLongTimestampProvider() {
        return Stream.of(Arguments.of(0, "", Long.MAX_VALUE, Objects.hash(0, "", Long.MAX_VALUE)));
    }

    // ---------- hashCode_differentMessageSameLevelTimestamp ----------
    static Stream<Arguments> hashCodeDifferentMessageProvider() {
        return Stream.of(Arguments.of(2, "msgA", 1000L, "msgB"));
    }

    // ---------- hashCode_differentTimestampSameLevelMessage ----------
    static Stream<Arguments> hashCodeDifferentTimestampProvider() {
        return Stream.of(Arguments.of(3, "constant", 2000L, 3000L));
    }

    // ---------- hashCode_nullMessageAndZeroTimestamp ----------
    static Stream<Arguments> hashCodeNullMessageZeroTimestampProvider() {
        return Stream.of(Arguments.of(5, null, 0L, Objects.hash(5, null, 0L)));
    }

    /**
     * Verify that {@code hashCode()} returns the same value on repeated calls
     * (i.e. it is consistent) and that it matches the contract defined in
     * {@link StatusBase#hashCode()} which uses {@link Objects#hash(Object...)}.
     */
    @Test
    void hashCodeShouldBeConsistentAndMatchObjectsHash() {
        InfoStatus status = new InfoStatus("test-message", this);
        int first = status.hashCode();
        int second = status.hashCode();
        Assertions.assertEquals(first, second, "hashCode should be consistent across multiple invocations");
        int expected = Objects.hash(status.getLevel(), status.getMessage(), status.getTimestamp());
        Assertions.assertEquals(expected, first, "hashCode should be computed from level, message and timestamp");
    }

    /**
     * Different levels must lead to different hash codes even if the message
     * and timestamp are the same.
     */
    @Test
    void hashCodeDiffersWhenLevelDiffers() {
        InfoStatus info = new InfoStatus("same-message", this);
        WarnStatus warn = new WarnStatus("same-message", this);
        Assertions.assertNotEquals(info.hashCode(), warn.hashCode(), "hashCode should differ when the level differs");
    }

    /**
     * Different messages must lead to different hash codes even if the level
     * and timestamp are the same.
     */
    @Test
    void hashCodeDiffersWhenMessageDiffers() {
        InfoStatus status1 = new InfoStatus("message-1", this);
        InfoStatus status2 = new InfoStatus("message-2", this);
        Assertions.assertNotEquals(status1.hashCode(), status2.hashCode(), "hashCode should differ when the message differs");
    }

    /**
     * Different timestamps must lead to different hash codes. We create two
     * instances with a tiny pause between them to guarantee distinct timestamps.
     */
    @Test
    void hashCodeDiffersWhenTimestampDiffers() throws InterruptedException {
        InfoStatus first = new InfoStatus("msg", this);
        // Ensure the system clock advances at least one millisecond
        Thread.sleep(2);
        InfoStatus second = new InfoStatus("msg", this);
        Assertions.assertNotEquals(first.getTimestamp(), second.getTimestamp(), "Timestamps should differ after the sleep");
        Assertions.assertNotEquals(first.hashCode(), second.hashCode(), "hashCode should differ when the timestamp differs");
    }

    @ParameterizedTest(name = "[{index}] level={0}, message={1}, timestamp={2}")
    @MethodSource("hashCodeComputationProvider")
    @DisplayName("hashCode computation with typical and null values")
    void hashCode_computation(int level, String message, long timestamp, int expectedHash) {
        InfoStatus status = createInfoStatus(level, message, timestamp);
        Assertions.assertEquals(expectedHash, status.hashCode(), () -> "hashCode should equal Objects.hash(level, message, timestamp)");
    }

    @Test
    @DisplayName("hashCode ignores fields other than level, message and timestamp")
    void hashCode_ignoresOtherFields() {
        // first instance
        InfoStatus s1 = createInfoStatus(4, "ignore", 1234567890L);
        setIgnoredFields(s1, "originA", new RuntimeException("first"));
        // second instance with same core fields but different ignored fields
        InfoStatus s2 = createInfoStatus(4, "ignore", 1234567890L);
        setIgnoredFields(s2, "originB", new IllegalStateException("second"));
        Assertions.assertEquals(s1.hashCode(), s2.hashCode(), "hashCode must be based only on level, message and timestamp");
    }

    @ParameterizedTest(name = "[{index}] level={0}, message={1}, timestamp={2}")
    @MethodSource("hashCodeNegativeTimestampProvider")
    @DisplayName("hashCode works with negative timestamp")
    void hashCode_negativeTimestamp(int level, String message, long timestamp, int expectedHash) {
        InfoStatus status = createInfoStatus(level, message, timestamp);
        Assertions.assertEquals(expectedHash, status.hashCode(), "hashCode should correctly incorporate a negative timestamp");
    }

    @ParameterizedTest(name = "[{index}] level={0}, message={1}, timestamp=Long.MAX_VALUE")
    @MethodSource("hashCodeMaxLongTimestampProvider")
    @DisplayName("hashCode works with maximum long timestamp")
    void hashCode_maxLongTimestamp(int level, String message, long timestamp, int expectedHash) {
        InfoStatus status = createInfoStatus(level, message, timestamp);
        Assertions.assertEquals(expectedHash, status.hashCode(), "hashCode should correctly handle Long.MAX_VALUE timestamp");
    }

    @ParameterizedTest(name = "[{index}] level={0}, timestamp={2}, messages={1} vs {3}")
    @MethodSource("hashCodeDifferentMessageProvider")
    @DisplayName("hashCode differs when messages differ but level & timestamp equal")
    void hashCode_differentMessageSameLevelTimestamp(int level, String msg1, long timestamp, String msg2) {
        InfoStatus s1 = createInfoStatus(level, msg1, timestamp);
        InfoStatus s2 = createInfoStatus(level, msg2, timestamp);
        Assertions.assertNotEquals(s1.hashCode(), s2.hashCode(), "hashCode must differ when messages differ while level and timestamp are identical");
    }

    @ParameterizedTest(name = "[{index}] level={0}, message={1}, timestamps={2} vs {3}")
    @MethodSource("hashCodeDifferentTimestampProvider")
    @DisplayName("hashCode differs when timestamps differ but level & message equal")
    void hashCode_differentTimestampSameLevelMessage(int level, String message, long ts1, long ts2) {
        InfoStatus s1 = createInfoStatus(level, message, ts1);
        InfoStatus s2 = createInfoStatus(level, message, ts2);
        Assertions.assertNotEquals(s1.hashCode(), s2.hashCode(), "hashCode must differ when timestamps differ while level and message are identical");
    }

    @ParameterizedTest(name = "[{index}] level={0}, null message, timestamp=0")
    @MethodSource("hashCodeNullMessageZeroTimestampProvider")
    @DisplayName("hashCode with null message and zero timestamp")
    void hashCode_nullMessageAndZeroTimestamp(int level, String message, long timestamp, int expectedHash) {
        InfoStatus status = createInfoStatus(level, message, timestamp);
        Assertions.assertEquals(expectedHash, status.hashCode(), "hashCode should match Objects.hash(level, null, 0L)");
    }

    @Test
    @DisplayName("hashCode deterministic: repeated invocations return same int")
    void hashCode_deterministicRepeatedCalls() {
        InfoStatus status = new InfoStatus("consistent", this);
        int first = status.hashCode();
        int second = status.hashCode();
        int third = status.hashCode();
        Assertions.assertEquals(first, second, "First two calls must be equal");
        Assertions.assertEquals(second, third, "Second and third calls must be equal");
    }

    @Test
    @DisplayName("hashCode equality for two objects with identical core fields")
    void hashCode_identicalCoreFieldsEquality() {
        InfoStatus s1 = createInfoStatus(3, "duplicate", 987654321L);
        InfoStatus s2 = createInfoStatus(3, "duplicate", 987654321L);
        Assertions.assertEquals(s1.hashCode(), s2.hashCode(), "Two distinct objects with same level, message, timestamp must have identical hashCode");
    }

    @Test
    @DisplayName("hashCode inequality for two objects differing only in level")
    void hashCode_levelDifferenceInequality() {
        InfoStatus s1 = createInfoStatus(5, "same", 123456789L);
        InfoStatus s2 = createInfoStatus(6, "same", 123456789L);
        Assertions.assertNotEquals(s1.hashCode(), s2.hashCode(), "Different levels should produce different hashCodes (collision extremely unlikely)");
    }
}
