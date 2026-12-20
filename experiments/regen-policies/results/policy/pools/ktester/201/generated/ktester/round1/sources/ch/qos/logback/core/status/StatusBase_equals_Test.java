package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusBase_equals_Test {

    /**
     * Simple concrete implementation of {@link StatusBase} used only for testing.
     */
    static class TestStatus extends StatusBase {

        TestStatus(int level, String message, Object origin, long timestamp) {
            // Use the constructor that also accepts a Throwable (null) to match the available signatures.
            super(level, message, origin, null);
            // timestamp is a protected mutable field in StatusBase.
            this.timestamp = timestamp;
        }

        // Minimal implementations of the abstract methods from Status.
        @Override
        public synchronized void add(Status child) {
            // not needed for equals tests
        }

        @Override
        public synchronized int getEffectiveLevel() {
            return level;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Object getOrigin() {
            return origin;
        }

        @Override
        public Throwable getThrowable() {
            return throwable;
        }

        @Override
        public long getTimestamp() {
            return timestamp;
        }

        @Override
        public synchronized boolean hasChildren() {
            return childrenList != null && !childrenList.isEmpty();
        }

        @Override
        public synchronized Iterator<Status> iterator() {
            return (childrenList == null) ? Collections.emptyIterator() : childrenList.iterator();
        }

        @Override
        public synchronized boolean remove(Status statusToRemove) {
            return childrenList != null && childrenList.remove(statusToRemove);
        }

        @Override
        public String toString() {
            return "TestStatus[level=" + level + ", message=" + message + ", timestamp=" + timestamp + "]";
        }

        @Override
        public int hashCode() {
            return Objects.hash(level, message, timestamp);
        }
    }

    /**
     * Provides the combinatorial test data described in the JSON matrix.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>first  – the left‑hand operand of {@code equals}</li>
     *   <li>second – the right‑hand operand (may be {@code null} or a different class)</li>
     *   <li>expected – the expected boolean result</li>
     *   <li>description – a human‑readable explanation (used only for documentation)</li>
     * </ul>
     */
    static Stream<Arguments> equalsTestCases() {
        TestStatus sameInstance = new TestStatus(1, "msg", new Object(), 1000L);
        return Stream.of(// identity check – same instance
        Arguments.of(sameInstance, sameInstance, true, "Both references point to the same instance (identity check)."), // null second argument
        Arguments.of(new TestStatus(2, "msg", null, 2000L), null, false, "Second argument is null."), // different class
        Arguments.of(new TestStatus(3, "msg", null, 3000L), new Object(), false, "Second argument is of a different class."), // different level
        Arguments.of(new TestStatus(4, "msg", null, 4000L), new TestStatus(5, "msg", null, 4000L), false, "Same class but different 'level' field."), // different timestamp
        Arguments.of(new TestStatus(6, "msg", null, 5000L), new TestStatus(6, "msg", null, 6000L), false, "Same class and same 'level' but different 'timestamp'."), // different message
        Arguments.of(new TestStatus(7, "msg1", null, 7000L), new TestStatus(7, "msg2", null, 7000L), false, "Same class, same 'level' and 'timestamp' but different 'message' strings."), // both messages null (positive case)
        Arguments.of(new TestStatus(8, null, null, 8000L), new TestStatus(8, null, null, 8000L), true, "Both objects have null 'message' fields."), // one message null, other non‑null (negative case)
        Arguments.of(new TestStatus(9, null, null, 9000L), new TestStatus(9, "non-null", null, 9000L), false, "One object has null 'message' while the other has a non‑null message."), // all fields equal (positive case)
        Arguments.of(new TestStatus(10, "msg", null, 10000L), new TestStatus(10, "msg", null, 10000L), true, "All compared fields (level, timestamp, message) are equal."));
    }

    @Test
    void equalsSameReference() {
        InfoStatus status = new InfoStatus("msg", this);
        assertTrue(status.equals(status), "Object should be equal to itself");
    }

    @Test
    void equalsNull() {
        InfoStatus status = new InfoStatus("msg", this);
        assertFalse(status.equals(null), "Object must not be equal to null");
    }

    @Test
    void equalsDifferentClass() {
        InfoStatus info = new InfoStatus("msg", this);
        WarnStatus warn = new WarnStatus("msg", this);
        assertFalse(info.equals(warn), "Objects of different concrete classes must not be equal");
    }

    @Test
    void equalsDifferentLevel() {
        // same message and timestamp, different level
        InfoStatus s1 = new InfoStatus("msg", this);
        ErrorStatus s2 = new ErrorStatus("msg", this);
        // force same timestamp to isolate the level difference
        long fixedTs = 123456789L;
        s1.timestamp = fixedTs;
        s2.timestamp = fixedTs;
        assertFalse(s1.equals(s2), "Objects with different level must not be equal");
    }

    @Test
    void equalsDifferentMessage() {
        InfoStatus s1 = new InfoStatus("msg1", this);
        InfoStatus s2 = new InfoStatus("msg2", this);
        // make timestamps equal
        long fixedTs = 987654321L;
        s1.timestamp = fixedTs;
        s2.timestamp = fixedTs;
        assertFalse(s1.equals(s2), "Objects with different messages must not be equal");
    }

    @Test
    void equalsDifferentTimestamp() {
        InfoStatus s1 = new InfoStatus("msg", this);
        InfoStatus s2 = new InfoStatus("msg", this);
        // ensure timestamps differ
        s1.timestamp = 1L;
        s2.timestamp = 2L;
        assertFalse(s1.equals(s2), "Objects with different timestamps must not be equal");
    }

    @Test
    void equalsAllFieldsMatch() {
        InfoStatus s1 = new InfoStatus("identical", this);
        InfoStatus s2 = new InfoStatus("identical", this);
        // force identical timestamps
        long fixedTs = System.currentTimeMillis();
        s1.timestamp = fixedTs;
        s2.timestamp = fixedTs;
        assertTrue(s1.equals(s2), "Objects with same level, message and timestamp must be equal");
        // also test symmetry
        assertTrue(s2.equals(s1), "Equality must be symmetric");
    }

    /**
     * Parameterised test that executes every scenario defined in {@link #equalsTestCases()}.
     *
     * @param first      the left‑hand operand of {@code equals}
     * @param second     the right‑hand operand (may be {@code null} or a different type)
     * @param expected   the expected result of {@code first.equals(second)}
     * @param description textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("equalsTestCases")
    void equalsParameterized(TestStatus first, Object second, boolean expected, String description) {
        boolean actual = first.equals(second);
        assertEquals(expected, actual, () -> "Equality test failed for scenario: " + description);
    }
}
