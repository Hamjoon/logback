package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

class StatusBase_equals_Test {

    /**
     * Minimal concrete subclass used only for testing the {@code equals} method.
     * It delegates to the protected {@code StatusBase} constructor that sets the
     * immutable fields.  The mutable {@code timestamp} field is adjusted after the
     * super‑call so that tests can control its value.
     */
    private static class TestStatus extends StatusBase {

        TestStatus(int level, String message, long timestamp) {
            // The three‑argument constructor sets the final fields (level, message, origin).
            super(level, message, null);
            // {@code timestamp} is not final in the current Logback version, so we can set it.
            this.timestamp = timestamp;
            // {@code childrenList} is already initialised by the superclass; we keep it empty.
        }

        // Convenience constructor when we want the current system time as timestamp
        TestStatus(int level, String message) {
            this(level, message, System.currentTimeMillis());
        }
    }

    /**
     * Helper that uses reflection to modify a (potentially final) field of {@link StatusBase}.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = StatusBase.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void equalsSameInstanceReturnsTrue() {
        InfoStatus status = new InfoStatus("msg", this);
        assertTrue(status.equals(status), "An object must be equal to itself");
    }

    @Test
    void equalsNullReturnsFalse() {
        InfoStatus status = new InfoStatus("msg", this);
        assertFalse(status.equals(null), "An object must not be equal to null");
    }

    @Test
    void equalsDifferentClassReturnsFalse() {
        InfoStatus info = new InfoStatus("msg", this);
        ErrorStatus error = new ErrorStatus("msg", this);
        assertFalse(info.equals(error), "Objects of different concrete classes must not be equal");
    }

    @Test
    void equalsSameValuesReturnsTrue() {
        InfoStatus s1 = new InfoStatus("sameMessage", this);
        InfoStatus s2 = new InfoStatus("sameMessage", this);
        // Force identical timestamps (timestamp field has package visibility)
        s2.timestamp = s1.timestamp;
        assertTrue(s1.equals(s2), "Objects with identical level, message and timestamp must be equal");
        assertTrue(s2.equals(s1), "Equality must be symmetric");
    }

    @Test
    void equalsDifferentLevelReturnsFalse() {
        // level = INFO (200)
        InfoStatus s1 = new InfoStatus("msg", this);
        // level = ERROR (400)
        ErrorStatus s2 = new ErrorStatus("msg", this);
        // Align timestamps so that only the level differs
        s2.timestamp = s1.timestamp;
        assertFalse(s1.equals(s2), "Objects with different levels must not be equal");
    }

    @Test
    void equalsDifferentMessageReturnsFalse() {
        InfoStatus s1 = new InfoStatus("msg1", this);
        InfoStatus s2 = new InfoStatus("msg2", this);
        // Align timestamps
        s2.timestamp = s1.timestamp;
        assertFalse(s1.equals(s2), "Objects with different messages must not be equal");
    }

    @Test
    void equalsDifferentTimestampReturnsFalse() {
        InfoStatus s1 = new InfoStatus("msg", this);
        // Small sleep to guarantee a different timestamp
        try {
            Thread.sleep(1);
        } catch (InterruptedException ignored) {
        }
        InfoStatus s2 = new InfoStatus("msg", this);
        // Ensure messages and levels are the same but timestamps differ
        assertNotEquals(s1.timestamp, s2.timestamp, "Timestamps should differ for this test");
        assertFalse(s1.equals(s2), "Objects with different timestamps must not be equal");
    }

    @Test
    void equalsSelf() {
        // The method should return true when the argument is the same instance (reference equality).
        TestStatus status = new TestStatus(2, "All good", 1622548800000L);
        assertTrue(status.equals(status), "An object must be equal to itself");
    }

    @Test
    void equalsNull() {
        // Passing null must return false according to the contract of Object.equals.
        TestStatus status = new TestStatus(2, "All good", 1622548800000L);
        assertFalse(status.equals(null), "An object must not be equal to null");
    }

    @Test
    void equalsDifferentClass() {
        // If the argument is an instance of a different runtime class, equals must return false.
        TestStatus status = new TestStatus(2, "All good", 1622548800000L);
        String other = "some string";
        assertFalse(status.equals(other), "Objects of different concrete classes must not be equal");
    }

    @Test
    void equalsSameValues() {
        // Two distinct instances of the same concrete subclass with identical level,
        // timestamp and message must be equal.
        TestStatus s1 = new TestStatus(2, "All good", 1622548800000L);
        TestStatus s2 = new TestStatus(2, "All good", 1622548800000L);
        assertTrue(s1.equals(s2), "Objects with identical level, message and timestamp must be equal");
        assertTrue(s2.equals(s1), "Equality must be symmetric");
    }

    @Test
    void equalsDifferentLevel() {
        // Instances that differ only in the 'level' field must not be equal.
        TestStatus s1 = new TestStatus(2, "All good", 1622548800000L);
        // different level
        TestStatus s2 = new TestStatus(3, "All good", 1622548800000L);
        assertFalse(s1.equals(s2), "Objects with different levels must not be equal");
    }

    @Test
    void equalsDifferentTimestamp() {
        // Instances that differ only in the 'timestamp' field must not be equal.
        TestStatus s1 = new TestStatus(2, "All good", 1622548800000L);
        // different timestamp
        TestStatus s2 = new TestStatus(2, "All good", 1622548801234L);
        assertFalse(s1.equals(s2), "Objects with different timestamps must not be equal");
    }

    @Test
    void equalsDifferentMessage() {
        // Instances that differ only in the 'message' field (both non‑null) must not be equal.
        TestStatus s1 = new TestStatus(2, "All good", 1622548800000L);
        // different message
        TestStatus s2 = new TestStatus(2, "Something else", 1622548800000L);
        assertFalse(s1.equals(s2), "Objects with different messages must not be equal");
    }

    @Test
    void equalsBothMessageNull() {
        // When both messages are null and level/timestamp match, equals must return true.
        TestStatus s1 = new TestStatus(2, null, 1622548800000L);
        TestStatus s2 = new TestStatus(2, null, 1622548800000L);
        assertTrue(s1.equals(s2), "Objects with null messages but identical level/timestamp must be equal");
    }

    @Test
    void equalsMessageNullVsNonNull() {
        // If one instance has a null message and the other a non‑null message, equals must return false.
        TestStatus s1 = new TestStatus(2, null, 1622548800000L);
        TestStatus s2 = new TestStatus(2, "Not null", 1622548800000L);
        assertFalse(s1.equals(s2), "Objects with one null and one non‑null message must not be equal");
    }

    @Test
    void equalsIgnoresOtherFields() {
        // Fields not used in equals (origin, throwable, children) must be ignored;
        // equality depends only on level, timestamp and message.
        TestStatus s1 = new TestStatus(2, "All good", 1622548800000L);
        TestStatus s2 = new TestStatus(2, "All good", 1622548800000L);
        // Populate s1 with extra data that should be ignored by equals()
        setField(s1, "origin", "differentOrigin");
        Exception dummyException = new Exception("dummy");
        setField(s1, "throwable", dummyException);
        TestStatus child = new TestStatus(1, "child", 0L);
        List<Status> children = new ArrayList<>();
        children.add(child);
        // childrenList is mutable, direct assignment is fine
        s1.childrenList = children;
        // s2 stays with default (null origin, null throwable, empty children list)
        assertTrue(s1.equals(s2), "Equals must ignore fields other than level, timestamp and message");
        assertTrue(s2.equals(s1), "Equality must be symmetric even when extra fields differ");
    }
}
