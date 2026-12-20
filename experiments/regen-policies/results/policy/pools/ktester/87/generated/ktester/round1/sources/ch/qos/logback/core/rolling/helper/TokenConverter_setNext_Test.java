package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class TokenConverter_setNext_Test {

    private TokenConverter first;

    private TokenConverter second;

    private TokenConverter third;

    /**
     * Data holder for the parameterised tests.
     */
    private static class SetNextScenario {

        final String description;

        // the object on which setNext is invoked
        final TokenConverter target;

        // the value passed to setNext
        final TokenConverter argument;

        // what getNext() should return after the call(s)
        final TokenConverter expectedNext;

        SetNextScenario(String description, TokenConverter target, TokenConverter argument, TokenConverter expectedNext) {
            this.description = description;
            this.target = target;
            this.argument = argument;
            this.expectedNext = expectedNext;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor taking an int is present in the real source (omitted in the excerpt).
        // We create anonymous concrete instances for testing.
        first = new TokenConverter(TokenConverter.IDENTITY) {
        };
        second = new TokenConverter(TokenConverter.INTEGER) {
        };
        third = new TokenConverter(TokenConverter.DATE) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test interference.
        first = null;
        second = null;
        third = null;
    }

    /**
     * Supplies scenarios for the basic “single call” behaviours.
     */
    private static Stream<SetNextScenario> singleCallScenarios() {
        // arbitrary type
        TokenConverter fresh = new TokenConverter(99) {
        };
        TokenConverter self = new TokenConverter(88) {
        };
        // self‑reference scenario: we need the same instance for target and argument
        TokenConverter selfRef = new TokenConverter(77) {
        };
        return Stream.of(new SetNextScenario("Setting next to null clears the link", fresh, null, null), new SetNextScenario("Setting next to a fresh instance stores that instance", fresh, fresh, fresh), new SetNextScenario("Self‑reference should be stored unchanged", selfRef, selfRef, selfRef));
    }

    /**
     * Scenarios where setNext is invoked multiple times on the same target.
     */
    private static Stream<SetNextScenario> multiCallScenarios() {
        TokenConverter firstCall = new TokenConverter(1) {
        };
        TokenConverter secondCall = new TokenConverter(2) {
        };
        // Overwrite with a different instance
        TokenConverter overwriteTarget = new TokenConverter(3) {
        };
        // Idempotent same‑instance calls
        TokenConverter idempotent = new TokenConverter(4) {
        };
        return Stream.of(// overwrite with a second instance
        new SetNextScenario("Second call overwrites previous reference", overwriteTarget, secondCall, secondCall), // overwrite with null after a non‑null
        new SetNextScenario("Non‑null followed by null clears the link", firstCall, null, null), // idempotent same instance
        new SetNextScenario("Repeated calls with the same instance keep that instance", idempotent, idempotent, idempotent));
    }

    @Test
    void setNext_ShouldLinkTwoConverters() {
        // given
        assertNull(first.getNext(), "Initially, 'first' should not have a next element.");
        // when
        first.setNext(second);
        // then
        assertSame(second, first.getNext(), "After setNext, 'first' should return the supplied next converter.");
    }

    @Test
    void setNext_ShouldAllowNull() {
        // given
        first.setNext(second);
        assertNotNull(first.getNext(), "Pre‑condition: 'first' must have a next converter before setting null.");
        // when
        first.setNext(null);
        // then
        assertNull(first.getNext(), "Setting null should clear the next reference.");
    }

    @Test
    void setNext_CanCreateAChainOfThree() {
        // given
        first.setNext(second);
        second.setNext(third);
        // when / then
        assertSame(second, first.getNext(), "First's next should be second.");
        assertSame(third, second.getNext(), "Second's next should be third.");
        assertNull(third.getNext(), "Third's next should be null by default.");
    }

    @Test
    void setNext_DoesNotAlterType() {
        // given
        int originalType = first.getType();
        // when
        first.setNext(second);
        // then
        assertEquals(originalType, first.getType(), "Calling setNext must not modify the converter's type.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("singleCallScenarios")
    void setNext_SingleCallBehaviours(SetNextScenario s) {
        // when
        s.target.setNext(s.argument);
        // then
        assertSame(s.expectedNext, s.target.getNext(), "After setNext, getNext() must return the expected reference.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("multiCallScenarios")
    void setNext_MultiCallBehaviours(SetNextScenario s) {
        // first call with a non‑null (or null) – the target may already have a value,
        // but we purposefully invoke setNext twice to simulate the overwrite cases.
        TokenConverter interim = new TokenConverter(999) {
        };
        // initial value (could be anything)
        s.target.setNext(interim);
        // when – second call as described by the scenario
        s.target.setNext(s.argument);
        // then
        assertSame(s.expectedNext, s.target.getNext(), "After the second setNext call, getNext() must reflect the latest argument.");
    }

    @Test
    void setNext_ChainIntegrity_ThreeNodeChain() {
        // given
        first.setNext(second);
        second.setNext(third);
        // when / then
        assertSame(second, first.getNext(), "A's next must be B.");
        assertSame(third, second.getNext(), "B's next must be C.");
        assertNull(third.getNext(), "C's next must be null.");
        assertNotSame(third, first.getNext(), "A must not skip directly to C.");
    }

    @Test
    void setNext_ChainIntegrity_ReplaceIntermediateLink() {
        // given a chain A -> B -> C
        first.setNext(second);
        second.setNext(third);
        // when we replace A's next with a new instance D
        TokenConverter fourth = new TokenConverter(55) {
        };
        first.setNext(fourth);
        // then
        assertSame(fourth, first.getNext(), "A's next should now be D.");
        assertSame(third, second.getNext(), "B's next should remain C; changing A's link must not affect B.");
    }

    @Test
    void setNext_VariableReassignmentDoesNotAffectStoredReference() {
        // given
        TokenConverter original = new TokenConverter(101) {
        };
        first.setNext(original);
        // reassign the local variable to a new object
        original = new TokenConverter(202) {
        };
        // when
        TokenConverter stored = first.getNext();
        // then
        assertNotSame(original, stored, "Reassigning the variable after setNext must not change the stored reference.");
        // also verify that the stored reference is the one created before reassignment
        assertEquals(101, stored.getType(), "The stored instance should retain its original type value.");
    }

    @Test
    void setNext_SelfReferenceDoesNotCreateInfiniteLoopWhenTraversed() {
        // given a self‑reference
        first.setNext(first);
        // when we traverse a single step
        TokenConverter next = first.getNext();
        // then
        assertSame(first, next, "Self‑reference should be returned unchanged.");
        // additional safety check: a second step should still be the same instance,
        // proving there is no hidden side‑effect.
        assertSame(first, next.getNext(), "Following the self‑reference again must still yield the original object.");
    }
}
