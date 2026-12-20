package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusBase_getLevel_Test {

    /**
     * Minimal concrete implementation of {@link StatusBase} used only for
     * exercising the {@code getLevel()} method.
     */
    private static class TestStatus extends StatusBase {

        TestStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        TestStatus(int level, String msg, Object origin, Throwable t) {
            super(level, msg, origin, t);
        }

        // -----------------------------------------------------------------
        // Boiler‑plate implementations of the {@link Status} interface.
        // They are not relevant for the current tests.
        // -----------------------------------------------------------------
        @Override
        public int getEffectiveLevel() {
            return 0;
        }

        @Override
        public String getMessage() {
            return null;
        }

        @Override
        public Object getOrigin() {
            return null;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return 0;
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public java.util.Iterator<Status> iterator() {
            return null;
        }
    }

    @Test
    void getLevel_returnsLevelProvidedInConstructor_withoutThrowable() {
        // GIVEN
        // any constant defined in Status
        int expectedLevel = Status.WARN;
        TestStatus status = new TestStatus(expectedLevel, "test message", this);
        // WHEN
        int actualLevel = status.getLevel();
        // THEN
        assertEquals(expectedLevel, actualLevel, "getLevel() should return the level supplied to the constructor");
    }

    @Test
    void getLevel_returnsLevelProvidedInConstructor_withThrowable() {
        // GIVEN
        int expectedLevel = Status.ERROR;
        Throwable cause = new IllegalStateException("boom");
        TestStatus status = new TestStatus(expectedLevel, "error message", this, cause);
        // WHEN
        int actualLevel = status.getLevel();
        // THEN
        assertEquals(expectedLevel, actualLevel, "getLevel() should return the level supplied to the constructor even when a Throwable is provided");
    }

    /**
     * Parameterized test that verifies {@link StatusBase#getLevel()} returns the
     * exact value supplied to the constructor, for a variety of edge‑case
     * integers.
     *
     * @param level    the value passed to the {@code TestStatus} constructor
     * @param expected the expected result from {@code getLevel()}
     */
    @ParameterizedTest(name = "getLevel() should return the level value {0}")
    @CsvSource({ // default level (no explicit modification)
    "0, 0", // a typical positive level
    "5, 5", // a negative level – the class does not enforce range checks
    "-3, -3", // upper bound of int
    "2147483647, 2147483647", // lower bound of int
    "-2147483648, -2147483648" })
    void getLevel_returnsProvidedLevel(int level, int expected) {
        // GIVEN a concrete StatusBase with the supplied level
        TestStatus status = new TestStatus(level, "test message", this);
        // WHEN the level is queried
        int actual = status.getLevel();
        // THEN it must match the value supplied at construction time
        assertEquals(expected, actual, () -> "Expected getLevel() to return " + expected + " but got " + actual);
    }

    /**
     * Additional sanity check that a {@code Throwable} supplied to the
     * constructor does not affect the behaviour of {@code getLevel()}.
     */
    @Test
    void getLevel_ignoresThrowableParameter() {
        // GIVEN a status with a specific level and an attached exception
        int expectedLevel = Status.ERROR;
        Throwable t = new IllegalStateException("boom");
        TestStatus status = new TestStatus(expectedLevel, "error message", this, t);
        // WHEN the level is queried
        int actual = status.getLevel();
        // THEN the level must be unchanged
        assertEquals(expectedLevel, actual, "getLevel() should return the level supplied to the constructor even when a Throwable is present");
    }
}
