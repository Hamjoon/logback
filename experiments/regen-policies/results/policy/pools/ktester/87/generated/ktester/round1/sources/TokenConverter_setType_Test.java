package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TokenConverter_setType_Test {

    private TokenConverter tokenConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor taking an initial type is package‑private, therefore
        // accessible from this test class which lives in the same package.
        tokenConverter = new TokenConverter(TokenConverter.IDENTITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        tokenConverter = null;
    }

    @Test
    void setType_updatesInternalType() {
        // given
        int newType = TokenConverter.INTEGER;
        // when
        tokenConverter.setType(newType);
        // then
        assertEquals(newType, tokenConverter.getType(), "setType should update the internal type field");
    }

    @Test
    void setType_canBeCalledMultipleTimes() {
        // given
        int firstType = TokenConverter.IDENTITY;
        // DATE constant has same value as INTEGER in source
        int secondType = TokenConverter.DATE;
        // when
        tokenConverter.setType(firstType);
        assertEquals(firstType, tokenConverter.getType(), "First call to setType should set the type correctly");
        tokenConverter.setType(secondType);
        // then
        assertEquals(secondType, tokenConverter.getType(), "Second call to setType should overwrite the previous type");
    }

    @Test
    void setType_doesNotAffectNextToken() {
        // given
        TokenConverter next = new TokenConverter(TokenConverter.INTEGER);
        tokenConverter.setNext(next);
        int originalNextType = next.getType();
        // when
        tokenConverter.setType(TokenConverter.DATE);
        // then
        assertSame(next, tokenConverter.getNext(), "Changing type of the current token must not change its next reference");
        assertEquals(originalNextType, next.getType(), "The next token's type should remain unchanged");
    }

    /**
     * Parameterized test that runs {@code setType} for every public constant
     * defined in {@link TokenConverter}. This ensures the method works for all
     * expected enum‑like values.
     */
    @ParameterizedTest
    @ValueSource(ints = { TokenConverter.IDENTITY, TokenConverter.INTEGER, TokenConverter.DATE })
    void setType_acceptsAllDefinedConstants(int constant) {
        // when
        tokenConverter.setType(constant);
        // then
        assertEquals(constant, tokenConverter.getType(), "setType should correctly store the constant value " + constant);
    }

    /**
     * Although the API does not define validation, we still verify that
     * an arbitrary integer (outside the defined constants) is stored as‑is.
     * This guards against accidental future validation logic.
     */
    @Test
    void setType_allowsArbitraryIntegers() {
        // given
        // not a defined constant
        int arbitrary = 42;
        // when
        tokenConverter.setType(arbitrary);
        // then
        assertEquals(arbitrary, tokenConverter.getType(), "setType should store any integer value, not only predefined constants");
    }
}