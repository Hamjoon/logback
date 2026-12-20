package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TokenConverter_getNext_Test {

    // primary instance under test
    private TokenConverter tokenConverter;

    // a dummy next token
    private TokenConverter nextToken;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor that accepts a type is package‑private, therefore
        // accessible from this test class (same package).
        tokenConverter = new TokenConverter(TokenConverter.IDENTITY);
        nextToken = new TokenConverter(TokenConverter.INTEGER);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        tokenConverter = null;
        nextToken = null;
    }

    /**
     * Supplies pairs of TokenConverter instances to be set sequentially.
     * The first element is the token set initially, the second element is the
     * token that overwrites it.
     */
    private static Stream<Arguments> overwriteProvider() {
        return Stream.of(Arguments.of(new TokenConverter(TokenConverter.IDENTITY), new TokenConverter(TokenConverter.INTEGER)), Arguments.of(new TokenConverter(TokenConverter.INTEGER), new TokenConverter(TokenConverter.DATE)));
    }

    @Test
    @DisplayName("getNext() should return null when no next token has been set")
    void getNext_returnsNullWhenNotSet() {
        // Given: a fresh TokenConverter with no next token (setup in @BeforeEach)
        // When
        TokenConverter result = tokenConverter.getNext();
        // Then
        assertNull(result, "Expected getNext() to return null when no next token is set");
    }

    @Test
    @DisplayName("getNext() should return the token set via setNext()")
    void getNext_returnsSetToken() {
        // Given: a next token is linked to the primary token
        tokenConverter.setNext(nextToken);
        // When
        TokenConverter result = tokenConverter.getNext();
        // Then
        assertSame(nextToken, result, "Expected getNext() to return the exact instance that was set via setNext()");
    }

    @Test
    @DisplayName("setNext(null) should make getNext() return null")
    void setNext_nullMakesGetNextReturnNull() {
        // Given: a next token was previously set
        tokenConverter.setNext(nextToken);
        assertNotNull(tokenConverter.getNext(), "Precondition failed: next token should be non‑null");
        // When: we clear the link
        tokenConverter.setNext(null);
        // Then
        assertNull(tokenConverter.getNext(), "Expected getNext() to return null after setNext(null) was called");
    }

    @Test
    @DisplayName("setNext overwrites a previously set next token")
    void setNext_overwritesPreviousValue() {
        // Arrange: first link
        TokenConverter first = new TokenConverter(TokenConverter.INTEGER);
        tokenConverter.setNext(first);
        assertSame(first, tokenConverter.getNext(), "Precondition: first token should be returned");
        // Act: overwrite with a second token
        TokenConverter second = new TokenConverter(TokenConverter.DATE);
        tokenConverter.setNext(second);
        // Assert: the most recent token is returned
        assertSame(second, tokenConverter.getNext(), "Expected getNext() to return the latest token set via setNext()");
    }

    @Test
    @DisplayName("self‑reference via setNext(this) returns the same instance")
    void setNext_selfReference() {
        // Act: link the instance to itself
        tokenConverter.setNext(tokenConverter);
        // Assert: getNext() returns the same object (no special handling required)
        assertSame(tokenConverter, tokenConverter.getNext(), "Expected getNext() to return the same instance when setNext(this) is used");
    }

    @Test
    @DisplayName("multiple chained converters return their immediate next token")
    void multipleChainedConverters() {
        // Arrange: build a chain A → B → C
        TokenConverter a = new TokenConverter(TokenConverter.IDENTITY);
        TokenConverter b = new TokenConverter(TokenConverter.INTEGER);
        TokenConverter c = new TokenConverter(TokenConverter.DATE);
        a.setNext(b);
        b.setNext(c);
        // Act & Assert
        assertSame(b, a.getNext(), "A.getNext() should return B, the immediate successor in the chain");
        assertSame(c, b.getNext(), "B.getNext() should return C, the immediate successor in the chain");
        assertNull(c.getNext(), "C.getNext() should be null as it is the tail of the chain");
    }

    @ParameterizedTest(name = "Overwrite with different token types: initial={0}, overwrite={1}")
    @MethodSource("overwriteProvider")
    @DisplayName("setNext can be called multiple times with different instances")
    void setNext_multipleCallsWithDifferentInstances(TokenConverter first, TokenConverter second) {
        // First assignment
        tokenConverter.setNext(first);
        assertSame(first, tokenConverter.getNext(), "After first setNext, getNext should return the first token");
        // Overwrite with second token
        tokenConverter.setNext(second);
        assertSame(second, tokenConverter.getNext(), "After overwriting, getNext should return the second token");
    }
}