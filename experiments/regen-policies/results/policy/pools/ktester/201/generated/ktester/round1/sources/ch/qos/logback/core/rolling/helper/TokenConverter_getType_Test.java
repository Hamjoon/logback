package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class TokenConverter_getType_Test {

    private TokenConverter tokenConverter;

    /**
     * Simple concrete subclass used for testing.  The {@code TokenConverter}
     * base class only provides a constructor that requires the initial type,
     * so the test subclass must forward the appropriate arguments.
     */
    private static class TestTokenConverter extends TokenConverter {

        /**
         * Creates a converter with the default type (IDENTITY).
         */
        TestTokenConverter() {
            super(TokenConverter.IDENTITY);
        }

        /**
         * Creates a converter with the supplied type.
         */
        TestTokenConverter(int type) {
            super(type);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default instance with a known type; individual tests may replace it.
        tokenConverter = new TestTokenConverter(TokenConverter.IDENTITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        tokenConverter = null;
    }

    private static Stream<Arguments> provideTypesForAfterSet() {
        return Stream.of(// IDENTITY
        Arguments.of(0), // INTEGER / DATE
        Arguments.of(1), // arbitrary positive
        Arguments.of(42), // negative value
        Arguments.of(-7));
    }

    private static Stream<Arguments> provideMultipleSetSequences() {
        return Stream.of(Arguments.of(new int[] { 3, 9 }, 9), Arguments.of(new int[] { -1, 0, Integer.MAX_VALUE }, Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("getType() returns the type set via constructor")
    void getTypeReturnsConstructorValue() {
        // given
        int expected = TokenConverter.INTEGER;
        TokenConverter tc = new TestTokenConverter(expected);
        // when
        int actual = tc.getType();
        // then
        assertEquals(expected, actual, "getType() should return the value supplied to the protected constructor");
    }

    @Test
    @DisplayName("getType() reflects changes made by setType(int)")
    void getTypeReflectsSetType() {
        // given
        int initial = TokenConverter.IDENTITY;
        // DATE has the same int value as INTEGER (1) in source, but we use it for clarity
        int updated = TokenConverter.DATE;
        TokenConverter tc = new TestTokenConverter(initial);
        assertEquals(initial, tc.getType(), "Pre‑condition: type should match constructor value");
        // when
        tc.setType(updated);
        int actual = tc.getType();
        // then
        assertEquals(updated, actual, "After calling setType(int), getType() should return the new value");
    }

    /**
     * Group: GetTypeDefault
     */
    @Test
    @DisplayName("Default type is IDENTITY (0) when no explicit set")
    void getTypeDefault() {
        // tokenConverter is created in @BeforeEach with IDENTITY (0)
        assertEquals(0, tokenConverter.getType(), "A newly created TokenConverter without setType should have type 0 (IDENTITY)");
    }

    /**
     * Group: GetTypeAfterSet
     */
    @ParameterizedTest(name = "[{index}] set type to {0} → expect {0}")
    @MethodSource("provideTypesForAfterSet")
    void getTypeAfterSet(int typeToSet) {
        // given
        tokenConverter.setType(typeToSet);
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(typeToSet, actual, "After setType(" + typeToSet + "), getType() must return the same value");
    }

    /**
     * Group: GetTypeMultipleSets
     */
    @ParameterizedTest(name = "[{index}] set sequence {0} → expect final {1}")
    @MethodSource("provideMultipleSetSequences")
    void getTypeMultipleSets(int[] setSequence, int expected) {
        // given – apply each set operation in order
        for (int value : setSequence) {
            tokenConverter.setType(value);
        }
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(expected, actual, "The last setType call should determine the value returned by getType()");
    }

    /**
     * Group: GetTypeBoundaryValues
     */
    @ParameterizedTest(name = "[{index}] set type to boundary value {0}")
    @ValueSource(ints = { Integer.MAX_VALUE, Integer.MIN_VALUE })
    void getTypeBoundaryValues(int boundaryValue) {
        // given
        tokenConverter.setType(boundaryValue);
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(boundaryValue, actual, "getType() must correctly return the extreme int value that was set");
    }

    /**
     * Group: GetTypeIndependenceFromNext
     */
    @Test
    @DisplayName("getType() is independent of the linked 'next' token")
    void getTypeIndependenceFromNext() {
        // given
        int typeToSet = 5;
        tokenConverter.setType(typeToSet);
        // default type 0
        TokenConverter nextToken = new TestTokenConverter();
        tokenConverter.setNext(nextToken);
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(typeToSet, actual, "Linking another TokenConverter via setNext must not affect the current token's type");
    }

    /**
     * Group: GetTypeNullReference
     */
    @Test
    @DisplayName("Calling getType() on a null reference throws NullPointerException")
    void getTypeNullReference() {
        TokenConverter nullRef = null;
        assertThrows(NullPointerException.class, nullRef::getType, "Invoking getType() on a null reference should throw NullPointerException");
    }
}
