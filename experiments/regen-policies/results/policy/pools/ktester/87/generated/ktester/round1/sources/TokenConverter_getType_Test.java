package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class TokenConverter_getType_Test {

    /**
     * Instance used in the tests.
     */
    private TokenConverter tokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a TokenConverter with a known type (INTEGER = 1).
        tokenConverter = new TokenConverter(TokenConverter.INTEGER);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and makes the test class
        // robust if more tests are added later.
        tokenConverter = null;
    }

    /**
     * Supplies the data for {@link #getType_afterSetType_returnsExpected(int, int)}.
     */
    static Stream<Arguments> typeProvider() {
        return Stream.of(// constants defined in TokenConverter
        Arguments.of(TokenConverter.IDENTITY, 0), Arguments.of(TokenConverter.INTEGER, 1), // arbitrary positive value
        Arguments.of(TokenConverter.DATE, 1), // arbitrary positive value
        Arguments.of(5, 5), // negative value
        Arguments.of(-1, -1), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void getType_returnsInitialType() {
        // given – tokenConverter is created with type INTEGER in @BeforeEach
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(TokenConverter.INTEGER, actual, "getType() should return the type supplied to the constructor");
    }

    @Test
    void getType_reflectsChangesMadeBySetType() {
        // given
        tokenConverter.setType(TokenConverter.IDENTITY);
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(TokenConverter.IDENTITY, actual, "getType() should reflect the value set via setType(int)");
    }

    /**
     * Parameterised test that covers a variety of {@code setType} inputs
     * and asserts that {@code getType()} returns the exact same value.
     */
    @ParameterizedTest(name = "{index}: setType({0}) ⇒ getType() == {1}")
    @MethodSource("typeProvider")
    void getType_afterSetType_returnsExpected(int setValue, int expected) {
        tokenConverter.setType(setValue);
        assertEquals(expected, tokenConverter.getType(), "After setType(" + setValue + "), getType() should return " + expected);
    }

    @Test
    void getType_multipleSetCalls_lastValueWins() {
        // first scenario: 5 → IDENTITY
        tokenConverter.setType(5);
        tokenConverter.setType(TokenConverter.IDENTITY);
        assertEquals(TokenConverter.IDENTITY, tokenConverter.getType(), "The last setType call should overwrite the previous value");
        // second scenario: -3 → INTEGER
        tokenConverter.setType(-3);
        tokenConverter.setType(TokenConverter.INTEGER);
        assertEquals(TokenConverter.INTEGER, tokenConverter.getType(), "The most recent setType should be reflected");
    }

    @Test
    void getType_isIndependentOfNextToken() {
        // A's type is IDENTITY (0)
        TokenConverter a = new TokenConverter(0);
        a.setType(TokenConverter.IDENTITY);
        // B's type is 2
        TokenConverter b = new TokenConverter(0);
        b.setType(2);
        // link A → B
        a.setNext(b);
        // A's getType() must stay 0
        assertEquals(TokenConverter.IDENTITY, a.getType(), "A's getType() must not be affected by B's type");
    }

    @Test
    void getNext_returnsLinkedTokenWithCorrectType() {
        // A (default type 0) links to B (type 2)
        TokenConverter a = new TokenConverter(0);
        TokenConverter b = new TokenConverter(0);
        b.setType(2);
        a.setNext(b);
        TokenConverter retrieved = a.getNext();
        assertNotNull(retrieved, "getNext() should return the linked token");
        assertEquals(2, retrieved.getType(), "The linked token's getType() should reflect its own type");
    }

    @Test
    void getType_defaultConstructor_returnsZero() {
        // A freshly instantiated TokenConverter without an explicit type
        TokenConverter defaultToken = new TokenConverter(0);
        assertEquals(0, defaultToken.getType(), "A newly constructed TokenConverter without explicit type should have type 0");
    }
}
