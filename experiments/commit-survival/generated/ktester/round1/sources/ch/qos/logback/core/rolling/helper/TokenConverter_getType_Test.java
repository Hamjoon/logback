package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TokenConverter_getType_Test {

    private TokenConverter tokenConverter;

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
        // Initialise with a known type value (e.g., TokenConverter.IDENTITY).
        tokenConverter = new TestTokenConverter(TokenConverter.IDENTITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        tokenConverter = null;
    }

    @Test
    @DisplayName("getType() returns the type supplied via constructor")
    void getTypeReturnsConstructorValue() {
        // given: tokenConverter was created with TokenConverter.IDENTITY (0) in setup
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(TokenConverter.IDENTITY, actual, "getType() should return the type set by the constructor");
    }

    @Test
    @DisplayName("getType() reflects a change made by setType(int)")
    void getTypeReflectsSetTypeChange() {
        // given
        // 1
        int newType = TokenConverter.INTEGER;
        tokenConverter.setType(newType);
        // when
        int actual = tokenConverter.getType();
        // then
        assertEquals(newType, actual, "getType() should return the value set via setType(int)");
    }

    @ParameterizedTest(name = "constructor type = {0}")
    @ValueSource(ints = { TokenConverter.IDENTITY, TokenConverter.INTEGER, TokenConverter.DATE, -5, 42 })
    @DisplayName("getType() returns the exact value passed to the constructor for various inputs")
    void getTypeMatchesConstructorForVariousValues(int suppliedType) {
        // given: a fresh instance created with the supplied type
        TokenConverter local = new TestTokenConverter(suppliedType);
        // when
        int actual = local.getType();
        // then
        assertEquals(suppliedType, actual, "getType() must return the exact type value supplied to the constructor");
    }

    @Test
    @DisplayName("Multiple instances maintain independent type values")
    void independentInstancesMaintainSeparateTypes() {
        // given: two distinct converters with different initial types
        TokenConverter first = new TestTokenConverter(TokenConverter.IDENTITY);
        TokenConverter second = new TestTokenConverter(TokenConverter.INTEGER);
        // when: we change the type of the first instance only
        first.setType(99);
        // then: each instance reports its own type correctly
        assertEquals(99, first.getType(), "First instance should reflect the updated type");
        assertEquals(TokenConverter.INTEGER, second.getType(), "Second instance should retain its original type unchanged");
    }
}
