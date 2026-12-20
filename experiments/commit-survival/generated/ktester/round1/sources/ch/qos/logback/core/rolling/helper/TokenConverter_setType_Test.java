package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class TokenConverter_setType_Test {

    private TokenConverter token;

    /**
     * Simple concrete subclass used only for testing purposes.
     */
    private static class TestTokenConverter extends TokenConverter {

        TestTokenConverter(int t) {
            super(t);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the token with a known type (IDENTITY = 0).
        token = new TestTokenConverter(TokenConverter.IDENTITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        token = null;
    }

    private static Stream<Arguments> basicSetAndGetProvider() {
        return Stream.of(// IDENTITY
        Arguments.of(0), // INTEGER / DATE
        Arguments.of(1), // negative value
        Arguments.of(-5));
    }

    private static Stream<Arguments> edgeValuesProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    private static Stream<Arguments> interactionWithNextProvider() {
        return Stream.of(// case 1: no next token set
        Arguments.of(42, false), // case 2: next token set before setType
        Arguments.of(99, true));
    }

    private static Stream<Arguments> multipleSequentialSetsProvider() {
        return Stream.of(Arguments.of(2, -1, -1), Arguments.of(123456, 654321, 654321));
    }

    private static Stream<Arguments> boundaryAdjacentProvider() {
        return Stream.of(Arguments.of(-1), Arguments.of(Integer.MAX_VALUE - 1), Arguments.of(Integer.MIN_VALUE + 1));
    }

    private static Stream<Arguments> repeatedSetOnNullNextProvider() {
        return Stream.of(Arguments.of(33), Arguments.of(44));
    }

    @Test
    void setType_ShouldUpdateInternalType() {
        // given: a token with initial type IDENTITY (0)
        assertEquals(TokenConverter.IDENTITY, token.getType(), "Pre‑condition: token should start with IDENTITY type");
        // when: we set a new type
        token.setType(TokenConverter.INTEGER);
        // then: the internal type reflects the new value
        assertEquals(TokenConverter.INTEGER, token.getType(), "setType should update the token's type");
    }

    @Test
    void setType_CanBeCalledMultipleTimes() {
        // first change
        token.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, token.getType());
        // second change to a different value (using the same constant for simplicity)
        token.setType(TokenConverter.IDENTITY);
        assertEquals(TokenConverter.IDENTITY, token.getType());
    }

    @Test
    void setType_DoesNotAffectNextToken() {
        // given: a second token linked via setNext
        TokenConverter next = new TestTokenConverter(TokenConverter.DATE);
        token.setNext(next);
        // when: we change the type of the first token
        token.setType(TokenConverter.INTEGER);
        // then: the next token's type remains unchanged
        assertEquals(TokenConverter.DATE, next.getType(), "Changing the type of one token must not modify the linked next token");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setType({0}) → getType() == {0}")
    @MethodSource("basicSetAndGetProvider")
    void setType_BasicSetAndGet(int input) {
        token.setType(input);
        assertEquals(input, token.getType(), "After setting type to " + input + " the getter should return the same value.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setType({0}) → getType() == {0}")
    @MethodSource("edgeValuesProvider")
    void setType_EdgeValues(int input) {
        token.setType(input);
        assertEquals(input, token.getType(), "Edge value " + input + " must be stored unchanged.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setType({0}) with next set = {1}")
    @MethodSource("interactionWithNextProvider")
    void setType_InteractionWithNext(int input, boolean setNextFirst) {
        if (setNextFirst) {
            // create a next token with a known type (55) before calling setType
            TokenConverter next = new TestTokenConverter(55);
            token.setNext(next);
        }
        token.setType(input);
        // the token's own type must reflect the new value
        assertEquals(input, token.getType(), "Token type should be updated to the supplied value.");
        // the next reference must stay exactly as it was before
        if (setNextFirst) {
            assertNotNull(token.getNext(), "Next token should still be present.");
            assertEquals(55, token.getNext().getType(), "Next token's type must remain unchanged after setType on the current token.");
        } else {
            assertNull(token.getNext(), "When no next token was set, getNext() must stay null.");
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setType({0}) then setType({1}) → final getType() == {2}")
    @MethodSource("multipleSequentialSetsProvider")
    void setType_MultipleSequentialSets(int first, int second, int expectedFinal) {
        token.setType(first);
        token.setType(second);
        assertEquals(expectedFinal, token.getType(), "The last call to setType should win.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setType({0}) → getType() == {0}")
    @MethodSource("boundaryAdjacentProvider")
    void setType_BoundaryAdjacentValues(int input) {
        token.setType(input);
        assertEquals(input, token.getType(), "Boundary‑adjacent value " + input + " must be stored correctly.");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Chain of two tokens – setting type on head does not affect next")
    void setType_ChainIntegrity_TwoNodes() {
        // A → B
        TokenConverter next = new TestTokenConverter(55);
        // link B
        token.setNext(next);
        // set type on A
        token.setType(77);
        assertEquals(77, token.getType(), "Head token should have the newly set type.");
        assertEquals(55, token.getNext().getType(), "Next token's type must stay unchanged.");
    }

    @Test
    @DisplayName("Chain of three tokens – setting type on head preserves B and C")
    void setType_ChainIntegrity_ThreeNodes() {
        // A → B → C
        TokenConverter nodeB = new TestTokenConverter(66);
        TokenConverter nodeC = new TestTokenConverter(77);
        nodeB.setNext(nodeC);
        // link B as next of A
        token.setNext(nodeB);
        // change type of A only
        token.setType(88);
        assertEquals(88, token.getType(), "Head token should reflect the new type.");
        assertEquals(66, token.getNext().getType(), "Middle token's type must stay unchanged.");
        assertEquals(77, token.getNext().getNext().getType(), "Tail token's type must stay unchanged.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setType({0}) → getType() == {0} and getNext() == null")
    @MethodSource("repeatedSetOnNullNextProvider")
    void setType_RepeatedOnNullNext(int input) {
        token.setType(input);
        assertEquals(input, token.getType(), "Token type should be set to " + input);
        assertNull(token.getNext(), "Next reference must remain null after setType.");
    }
}
