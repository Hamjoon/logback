package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TokenConverter_setType_Test {

    private TokenConverter tokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a TokenConverter with a known type (IDENTITY).
        tokenConverter = new TokenConverter(TokenConverter.IDENTITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        tokenConverter = null;
    }

    @Test
    void setType_updatesTypeToIntegerConstant() {
        // given
        int newType = TokenConverter.INTEGER;
        // when
        tokenConverter.setType(newType);
        // then
        assertEquals(newType, tokenConverter.getType(), "setType should update the internal type to the provided INTEGER constant");
    }

    @Test
    void setType_updatesTypeToIdentityConstant() {
        // given
        int newType = TokenConverter.IDENTITY;
        // when
        tokenConverter.setType(newType);
        // then
        assertEquals(newType, tokenConverter.getType(), "setType should update the internal type to the provided IDENTITY constant");
    }

    @Test
    void setType_allowsArbitraryIntegerValues() {
        // given
        int arbitraryValue = 42;
        // when
        tokenConverter.setType(arbitraryValue);
        // then
        assertEquals(arbitraryValue, tokenConverter.getType(), "setType should accept and store arbitrary integer values");
    }

    @Test
    void setType_doesNotAffectNextToken() {
        // given: create a next token with a known type
        TokenConverter next = new TokenConverter(TokenConverter.DATE);
        tokenConverter.setNext(next);
        int originalNextType = next.getType();
        // when: change the type of the current token
        tokenConverter.setType(TokenConverter.INTEGER);
        // then: the next token's type must remain unchanged
        assertEquals(originalNextType, tokenConverter.getNext().getType(), "Changing the type of the current token must not modify the next token's type");
    }

    /**
     * Parameterized test that verifies {@code setType} stores each of the
     * defined constant values correctly.
     *
     * @param newType one of the public constant values
     */
    @ParameterizedTest(name = "setType should store constant value {0}")
    @ValueSource(ints = { TokenConverter.IDENTITY, TokenConverter.INTEGER, TokenConverter.DATE })
    void setType_storesDefinedConstants(int newType) {
        // when
        tokenConverter.setType(newType);
        // then
        assertEquals(newType, tokenConverter.getType(), "setType must update the internal type to the supplied constant");
    }

    /**
     * Test that {@code setType} accepts and stores an arbitrary integer that
     * is not defined as a constant.
     */
    @Test
    void setType_allowsArbitraryInteger() {
        // given
        int arbitrary = 42;
        // when
        tokenConverter.setType(arbitrary);
        // then
        assertEquals(arbitrary, tokenConverter.getType(), "setType should accept and retain arbitrary integer values");
    }
}
