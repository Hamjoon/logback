package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Objects;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_hashCode_Test {

    /**
     * Helper that creates a concrete {@link StatusBase} instance with the
     * supplied field values. The {@code timestamp} is overridden after
     * construction because the base class sets it to the current time.
     */
    private static StatusBase createStatus(int level, String message, long timestamp, Object origin) {
        StatusBase sb = new StatusBase(level, message, origin) {
        };
        // direct field access – same package as the test class
        sb.timestamp = timestamp;
        return sb;
    }

    /**
     * Supplies the data for {@link #hashCodeComputationMatchesObjectsHash(int, String, long, String)}.
     */
    private static Stream<Arguments> provideHashCodeScenarios() {
        return Stream.of(// typical non‑null values
        Arguments.of(0, "test", 1000L, "deterministic hash for typical values"), // null message
        Arguments.of(0, null, 1000L, "null message should be handled by Objects.hash"), // negative level, empty message, zero timestamp (edge case)
        Arguments.of(-5, "", 0L, "negative level, empty string, zero timestamp"), // extreme positive level (Integer.MAX_VALUE)
        Arguments.of(Integer.MAX_VALUE, "max int level", 1_234_567_890L, "maximum int level"), // extreme negative level (Integer.MIN_VALUE)
        Arguments.of(Integer.MIN_VALUE, "min int level", 987_654_321L, "minimum int level"), // Unicode / emoji message
        Arguments.of(5, "𝔘𝔫𝔦𝔠𝔬𝔡𝔢 – 測試 – 🚀", 5_555L, "Unicode and emoji characters"), // Very long message (1000 'x')
        Arguments.of(3, "x".repeat(1000), 7_777L, "very long message (1000 characters)"), // Max long timestamp
        Arguments.of(2, "boundary timestamp", Long.MAX_VALUE, "maximum long timestamp"), // Min long timestamp
        Arguments.of(2, "boundary timestamp", Long.MIN_VALUE, "minimum long timestamp"));
    }

    /**
     * Verifies that {@code hashCode()} returns the same value as
     * {@code Objects.hash(level, message, timestamp)} for a freshly created
     * {@link StatusBase} instance.
     */
    @Test
    void hashCodeMatchesObjectsHash() {
        // given
        InfoStatus status = new InfoStatus("test-message", this);
        // when
        int actualHash = status.hashCode();
        // then
        int expectedHash = Objects.hash(status.getLevel(), status.getMessage(), status.getTimestamp());
        Assertions.assertEquals(expectedHash, actualHash, "hashCode() should be based on level, message and timestamp");
    }

    /**
     * Two different instances that have the same logical state (level,
     * message) but different timestamps must produce different hash codes,
     * because the timestamp participates in the calculation.
     */
    @Test
    void hashCodeDiffersWhenTimestampDiffers() throws InterruptedException {
        // given
        InfoStatus first = new InfoStatus("same-message", this);
        // ensure a different millisecond value for the second instance
        Thread.sleep(2);
        InfoStatus second = new InfoStatus("same-message", this);
        // sanity check – the timestamps really differ
        Assertions.assertNotEquals(first.getTimestamp(), second.getTimestamp(), "Timestamps should differ for the two instances");
        // when
        int hash1 = first.hashCode();
        int hash2 = second.hashCode();
        // then
        Assertions.assertNotEquals(hash1, hash2, "hashCode() must differ when timestamps differ");
    }

    /**
     * When the message is {@code null}, the hash code must still be computed
     * without throwing an exception and must match the contract of
     * {@link java.util.Objects#hash(Object...)}.
     */
    @Test
    void hashCodeHandlesNullMessage() {
        // given
        // InfoStatus does not allow a null message directly, so we create an
        // anonymous concrete subclass of StatusBase that forwards the constructor.
        StatusBase status = new StatusBase(InfoStatus.INFO, null, this) {
        };
        // when
        int actualHash = status.hashCode();
        // then
        int expectedHash = Objects.hash(status.getLevel(), status.getMessage(), status.getTimestamp());
        Assertions.assertEquals(expectedHash, actualHash, "hashCode() should correctly handle a null message");
    }

    /**
     * Changing the level of a status (by creating a different concrete subclass)
     * must affect the hash code.
     */
    @Test
    void hashCodeDiffersWhenLevelDiffers() throws InterruptedException {
        // given
        InfoStatus info = new InfoStatus("msg", this);
        // ensure a different timestamp to avoid accidental equality
        Thread.sleep(1);
        ErrorStatus error = new ErrorStatus("msg", this);
        // when
        int hashInfo = info.hashCode();
        int hashError = error.hashCode();
        // then
        Assertions.assertNotEquals(hashInfo, hashError, "hashCode() must differ when the level differs");
    }

    /**
     * Parameterised test that validates the hash code against the contract
     * for a wide range of field combinations (including edge values,
     * Unicode, long strings, etc.).
     */
    @ParameterizedTest(name = "[{index}] level={0}, message={1}, timestamp={2}")
    @MethodSource("provideHashCodeScenarios")
    void hashCodeComputationMatchesObjectsHash(int level, String message, long timestamp, String description) {
        // given
        StatusBase status = createStatus(level, message, timestamp, this);
        // when
        int actual = status.hashCode();
        // then
        int expected = Objects.hash(level, message, timestamp);
        Assertions.assertEquals(expected, actual, () -> "Hash code mismatch for scenario: " + description);
    }

    /**
     * Verifies that two distinct {@link StatusBase} objects with identical
     * {@code level}, {@code message} and {@code timestamp} produce the same
     * hash code, regardless of differing {@code origin} objects.
     */
    @Test
    void hashCodeIgnoresOrigin() {
        // given
        Object originA = new Object();
        Object originB = new Object();
        StatusBase a = createStatus(0, "same fields, different origin", 1_111L, originA);
        StatusBase b = createStatus(0, "same fields, different origin", 1_111L, originB);
        // when / then
        Assertions.assertEquals(a.hashCode(), b.hashCode(), "origin must not affect hashCode");
    }

    /**
     * Ensures that populating the {@code childrenList} does not influence the
     * hash code. The test adds a child status to one instance while keeping
     * the other child‑free.
     */
    @Test
    void hashCodeIgnoresChildrenList() {
        // given
        StatusBase parentWithChild = createStatus(0, "same fields, different children", 2_222L, this);
        StatusBase parentWithoutChild = createStatus(0, "same fields, different children", 2_222L, this);
        // add a child to the first instance
        parentWithChild.add(new InfoStatus("child", this));
        // when / then
        Assertions.assertEquals(parentWithChild.hashCode(), parentWithoutChild.hashCode(), "childrenList must not affect hashCode");
    }

    /**
     * Checks that calling {@code hashCode()} repeatedly on the same instance
     * yields a stable value (determinism).
     */
    @Test
    void hashCodeIsDeterministic() {
        // given
        StatusBase status = createStatus(7, "deterministic", 12345L, this);
        int first = status.hashCode();
        // when
        int second = status.hashCode();
        int third = status.hashCode();
        // then
        Assertions.assertAll(() -> Assertions.assertEquals(first, second, "Second call must match first"), () -> Assertions.assertEquals(first, third, "Third call must match first"));
    }

    /**
     * Confirms that two separate instances with identical field values are
     * considered equal by the {@code hashCode()} contract (i.e., they return
     * the same hash code). This mirrors the second case in the original JSON.
     */
    @Test
    void hashCodeIdenticalForEqualObjects() {
        // given
        StatusBase a = createStatus(0, "test", 1000L, this);
        StatusBase b = createStatus(0, "test", 1000L, this);
        // when / then
        Assertions.assertEquals(a.hashCode(), b.hashCode(), "Identical field values must yield identical hash codes");
    }

    /**
     * Verifies that a change in each individual field (level, message,
     * timestamp) results in a different hash code compared with a baseline
     * instance.
     */
    @Test
    void hashCodeDiffersWhenIndividualFieldChanges() {
        // baseline
        StatusBase base = createStatus(0, "test", 1000L, this);
        // level differs
        StatusBase levelDiff = createStatus(1, "test", 1000L, this);
        Assertions.assertNotEquals(base.hashCode(), levelDiff.hashCode(), "Different level must change hash code");
        // message differs
        StatusBase messageDiff = createStatus(0, "different", 1000L, this);
        Assertions.assertNotEquals(base.hashCode(), messageDiff.hashCode(), "Different message must change hash code");
        // timestamp differs
        StatusBase timestampDiff = createStatus(0, "test", 2_000L, this);
        Assertions.assertNotEquals(base.hashCode(), timestampDiff.hashCode(), "Different timestamp must change hash code");
    }
}
