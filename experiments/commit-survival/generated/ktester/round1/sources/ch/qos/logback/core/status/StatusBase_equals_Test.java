package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_equals_Test {

    /**
     * a dummy origin object used for all status instances
     */
    private Object origin;

    @BeforeEach
    void setupBeforeEach() {
        // fresh origin for each test
        origin = new Object();
    }

    private static Stream<Arguments> basicEqualityCases() {
        // a shared timestamp so that objects can be aligned when needed
        long baseTs = System.currentTimeMillis();
        // Helper objects
        Object origin = new Object();
        // -----------------------------------------------------------------
        // sameInstance
        // -----------------------------------------------------------------
        InfoStatus sameInstance = new InfoStatus("msg", origin);
        sameInstance.timestamp = baseTs;
        // (right argument will be the same reference)
        // -----------------------------------------------------------------
        // null argument
        // -----------------------------------------------------------------
        InfoStatus nullArg = new InfoStatus("msg", origin);
        nullArg.timestamp = baseTs;
        // -----------------------------------------------------------------
        // differentClassObject
        // -----------------------------------------------------------------
        InfoStatus diffClassLeft = new InfoStatus("msg", origin);
        diffClassLeft.timestamp = baseTs;
        ErrorStatus diffClassRight = new ErrorStatus("msg", origin);
        diffClassRight.timestamp = baseTs;
        // -----------------------------------------------------------------
        // sameClassDifferentLevel
        // -----------------------------------------------------------------
        InfoStatus levelLeft = new InfoStatus("msg", origin);
        levelLeft.timestamp = baseTs;
        WarnStatus levelRight = new WarnStatus("msg", origin);
        levelRight.timestamp = baseTs;
        // -----------------------------------------------------------------
        // sameClassDifferentTimestamp
        // -----------------------------------------------------------------
        InfoStatus tsLeft = new InfoStatus("msg", origin);
        tsLeft.timestamp = baseTs;
        InfoStatus tsRight = new InfoStatus("msg", origin);
        // different timestamp
        tsRight.timestamp = baseTs + 10;
        // -----------------------------------------------------------------
        // sameClassDifferentMessage
        // -----------------------------------------------------------------
        InfoStatus msgLeft = new InfoStatus("msg1", origin);
        msgLeft.timestamp = baseTs;
        InfoStatus msgRight = new InfoStatus("msg2", origin);
        msgRight.timestamp = baseTs;
        // -----------------------------------------------------------------
        // sameClassBothMessagesNull
        // -----------------------------------------------------------------
        InfoStatus nullMsgLeft = new InfoStatus(null, origin);
        nullMsgLeft.timestamp = baseTs;
        InfoStatus nullMsgRight = new InfoStatus(null, origin);
        nullMsgRight.timestamp = baseTs;
        // -----------------------------------------------------------------
        // sameClassMessageNullVsNonNull
        // -----------------------------------------------------------------
        InfoStatus nullVsNonNullLeft = new InfoStatus(null, origin);
        nullVsNonNullLeft.timestamp = baseTs;
        InfoStatus nullVsNonNullRight = new InfoStatus("notNull", origin);
        nullVsNonNullRight.timestamp = baseTs;
        // -----------------------------------------------------------------
        // identicalAllFields
        // -----------------------------------------------------------------
        InfoStatus identicalLeft = new InfoStatus("sameMessage", origin);
        identicalLeft.timestamp = baseTs;
        InfoStatus identicalRight = new InfoStatus("sameMessage", origin);
        // align timestamps
        identicalRight.timestamp = baseTs;
        return Stream.of(Arguments.of("sameInstance returns true", sameInstance, sameInstance, true), Arguments.of("null argument returns false", nullArg, null, false), Arguments.of("different concrete class returns false", diffClassLeft, diffClassRight, false), Arguments.of("same class but different level returns false", levelLeft, levelRight, false), Arguments.of("same class but different timestamp returns false", tsLeft, tsRight, false), Arguments.of("same class but different message returns false", msgLeft, msgRight, false), Arguments.of("both messages null → true", nullMsgLeft, nullMsgRight, true), Arguments.of("one message null, other non‑null → false", nullVsNonNullLeft, nullVsNonNullRight, false), Arguments.of("identical all fields → true", identicalLeft, identicalRight, true));
    }

    private static Stream<Arguments> additionalEqualityCases() {
        long baseTs = System.currentTimeMillis();
        // -----------------------------------------------------------------
        // sameClassDifferentOrigin
        // -----------------------------------------------------------------
        Object origin1 = new Object();
        Object origin2 = new Object();
        InfoStatus diffOriginLeft = new InfoStatus("msg", origin1);
        diffOriginLeft.timestamp = baseTs;
        InfoStatus diffOriginRight = new InfoStatus("msg", origin2);
        diffOriginRight.timestamp = baseTs;
        // -----------------------------------------------------------------
        // sameClassDifferentThrowable
        // -----------------------------------------------------------------
        InfoStatus diffThrowableLeft = new InfoStatus("msg", origin1);
        diffThrowableLeft.timestamp = baseTs;
        diffThrowableLeft.throwable = new RuntimeException("left");
        InfoStatus diffThrowableRight = new InfoStatus("msg", origin1);
        diffThrowableRight.timestamp = baseTs;
        diffThrowableRight.throwable = new IllegalStateException("right");
        // -----------------------------------------------------------------
        // sameClassDifferentChildren
        // -----------------------------------------------------------------
        InfoStatus childrenLeft = new InfoStatus("msg", origin1);
        childrenLeft.timestamp = baseTs;
        childrenLeft.add(new InfoStatus("child1", origin1));
        InfoStatus childrenRight = new InfoStatus("msg", origin1);
        childrenRight.timestamp = baseTs;
        // right status has no children
        // -----------------------------------------------------------------
        // sameClassBothMessagesNullDifferentLevel
        // -----------------------------------------------------------------
        InfoStatus nullMsgInfo = new InfoStatus(null, origin1);
        nullMsgInfo.timestamp = baseTs;
        WarnStatus nullMsgWarn = new WarnStatus(null, origin1);
        nullMsgWarn.timestamp = baseTs;
        // -----------------------------------------------------------------
        // sameClassBothMessagesNullDifferentTimestamp
        // -----------------------------------------------------------------
        InfoStatus nullMsgTsLeft = new InfoStatus(null, origin1);
        nullMsgTsLeft.timestamp = baseTs;
        InfoStatus nullMsgTsRight = new InfoStatus(null, origin1);
        // different timestamp
        nullMsgTsRight.timestamp = baseTs + 5;
        // -----------------------------------------------------------------
        // sameClassEmptyMessage
        // -----------------------------------------------------------------
        InfoStatus emptyMsgLeft = new InfoStatus("", origin1);
        emptyMsgLeft.timestamp = baseTs;
        InfoStatus emptyMsgRight = new InfoStatus("", origin1);
        emptyMsgRight.timestamp = baseTs;
        return Stream.of(Arguments.of("different origin objects → true", diffOriginLeft, diffOriginRight, true), Arguments.of("different throwable objects → true", diffThrowableLeft, diffThrowableRight, true), Arguments.of("different children lists → true", childrenLeft, childrenRight, true), Arguments.of("both messages null but different level → false", nullMsgInfo, nullMsgWarn, false), Arguments.of("both messages null but different timestamp → false", nullMsgTsLeft, nullMsgTsRight, false), Arguments.of("both messages empty string → true", emptyMsgLeft, emptyMsgRight, true));
    }

    @Test
    void equalsSameInstanceReturnsTrue() {
        InfoStatus status = new InfoStatus("msg", origin);
        assertTrue(status.equals(status), "An object must be equal to itself");
    }

    @Test
    void equalsNullReturnsFalse() {
        InfoStatus status = new InfoStatus("msg", origin);
        assertFalse(status.equals(null), "An object must not be equal to null");
    }

    @Test
    void equalsDifferentClassReturnsFalse() {
        InfoStatus info = new InfoStatus("msg", origin);
        ErrorStatus error = new ErrorStatus("msg", origin);
        assertFalse(info.equals(error), "Objects of different concrete classes must not be equal");
    }

    @Test
    void equalsSameValuesReturnsTrue() {
        // Create two statuses with identical constructor arguments
        InfoStatus s1 = new InfoStatus("sameMessage", origin);
        InfoStatus s2 = new InfoStatus("sameMessage", origin);
        // Align timestamps so that the equality test can succeed.
        // The field is package‑private, therefore we can set it directly.
        s2.timestamp = s1.timestamp;
        assertTrue(s1.equals(s2), "Objects with identical level, message and timestamp must be equal");
        assertTrue(s2.equals(s1), "Equality must be symmetric");
    }

    @Test
    void equalsDifferentLevelReturnsFalse() {
        // level = INFO (200)
        InfoStatus s1 = new InfoStatus("msg", origin);
        // level = WARN (300)
        WarnStatus s2 = new WarnStatus("msg", origin);
        // Align timestamps
        s2.timestamp = s1.timestamp;
        assertFalse(s1.equals(s2), "Objects with different levels must not be equal");
    }

    @Test
    void equalsDifferentMessageReturnsFalse() {
        InfoStatus s1 = new InfoStatus("msg1", origin);
        InfoStatus s2 = new InfoStatus("msg2", origin);
        // Align timestamps
        s2.timestamp = s1.timestamp;
        assertFalse(s1.equals(s2), "Objects with different messages must not be equal");
    }

    @Test
    void equalsDifferentTimestampReturnsFalse() throws InterruptedException {
        InfoStatus s1 = new InfoStatus("msg", origin);
        // Ensure a different timestamp by waiting a millisecond
        Thread.sleep(1);
        InfoStatus s2 = new InfoStatus("msg", origin);
        // No manual alignment – timestamps differ
        assertNotEquals(s1.timestamp, s2.timestamp, "Timestamps should differ for this test");
        assertFalse(s1.equals(s2), "Objects with different timestamps must not be equal");
    }

    @Test
    void equalsConsidersAllThreeFieldsTogether() {
        // Same level and message but different timestamp
        InfoStatus s1 = new InfoStatus("msg", origin);
        InfoStatus s2 = new InfoStatus("msg", origin);
        // artificially change timestamp
        s2.timestamp = s1.timestamp + 10;
        assertFalse(s1.equals(s2), "Equality must fail when any of level, message or timestamp differs");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicEqualityCases")
    void testBasicEquality(String description, StatusBase left, Object right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalEqualityCases")
    void testAdditionalEquality(String description, StatusBase left, Object right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }
}
