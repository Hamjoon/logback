package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TokenConverter_getNext_Test {

    private TokenConverter tokenConverter;

    /**
     * Simple concrete subclass used to instantiate the protected constructor.
     */
    private static class TestTokenConverter extends TokenConverter {

        TestTokenConverter(int type) {
            super(type);
        }
    }

    /**
     * Subclass used for the “next set to a subclass instance” test case.
     */
    private static class SubTokenConverter extends TokenConverter {

        SubTokenConverter(int type) {
            super(type);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test; use IDENTITY as a neutral type.
        tokenConverter = new TestTokenConverter(TokenConverter.IDENTITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        tokenConverter = null;
    }

    @Test
    @DisplayName("getNext() should return null when no next token is set")
    void getNextReturnsNullWhenNotSet() {
        // Given: a fresh TokenConverter with no next token (setup in @BeforeEach)
        // When
        TokenConverter result = tokenConverter.getNext();
        // Then
        assertNull(result, "Expected getNext() to return null when no next token has been set");
    }

    @Test
    @DisplayName("getNext() should return the token set via setNext()")
    void getNextReturnsSetToken() {
        // Given
        TokenConverter mockNext = new TestTokenConverter(TokenConverter.INTEGER);
        tokenConverter.setNext(mockNext);
        // When
        TokenConverter result = tokenConverter.getNext();
        // Then
        assertSame(mockNext, result, "Expected getNext() to return the exact instance that was set via setNext()");
    }

    @Test
    @DisplayName("Self‑reference: setNext(this) should be returned by getNext()")
    void getNextReturnsSelfReference() {
        // Given: a token that points to itself
        tokenConverter.setNext(tokenConverter);
        // When
        TokenConverter result = tokenConverter.getNext();
        // Then
        assertSame(tokenConverter, result, "When setNext(this) is used, getNext() must return the same instance");
    }

    @Test
    @DisplayName("Reassignment: later setNext overrides earlier assignment")
    void getNextReflectsLatestAssignment() {
        // Given: first assignment
        TokenConverter first = new TestTokenConverter(TokenConverter.INTEGER);
        tokenConverter.setNext(first);
        // When: second assignment
        TokenConverter second = new TestTokenConverter(TokenConverter.DATE);
        tokenConverter.setNext(second);
        // Then
        assertSame(second, tokenConverter.getNext(), "The most recent setNext() call should determine the value returned by getNext()");
    }

    @Test
    @DisplayName("Explicit null assignment overrides previous value")
    void explicitNullAssignmentResetsNext() {
        // Given: a previous non‑null next
        tokenConverter.setNext(new TestTokenConverter(TokenConverter.INTEGER));
        // When: explicitly set to null
        tokenConverter.setNext(null);
        // Then
        assertNull(tokenConverter.getNext(), "Calling setNext(null) must reset the next reference to null");
    }

    @Test
    @DisplayName("Chain of three tokens: getNext() returns only the immediate successor")
    void getNextWorksOnAThreeElementChain() {
        // Given: A -> B -> C
        TokenConverter a = new TestTokenConverter(TokenConverter.IDENTITY);
        TokenConverter b = new TestTokenConverter(TokenConverter.INTEGER);
        TokenConverter c = new TestTokenConverter(TokenConverter.DATE);
        a.setNext(b);
        b.setNext(c);
        // When / Then
        assertSame(b, a.getNext(), "A.getNext() must return B (the immediate next token)");
        assertSame(c, b.getNext(), "B.getNext() must return C (the immediate next token)");
        assertNull(c.getNext(), "C.getNext() should be null as it has no successor");
    }

    @Test
    @DisplayName("Changing the type of the next token does not affect getNext() reference")
    void getNextUnaffectedByNextTokenTypeChange() {
        // Given: parent -> child
        TokenConverter parent = new TestTokenConverter(TokenConverter.IDENTITY);
        TokenConverter child = new TestTokenConverter(TokenConverter.IDENTITY);
        parent.setNext(child);
        // When: modify child's type
        child.setType(TokenConverter.INTEGER);
        // Then: parent still returns the same child instance
        assertSame(child, parent.getNext(), "parent.getNext() must still return the same child reference after its type changes");
    }

    @Test
    @DisplayName("Self‑reference overwritten by a different instance")
    void selfReferenceOverwrittenByAnotherInstance() {
        // Given: self‑reference first
        tokenConverter.setNext(tokenConverter);
        // When: set to a different instance
        TokenConverter other = new TestTokenConverter(TokenConverter.INTEGER);
        tokenConverter.setNext(other);
        // Then
        assertSame(other, tokenConverter.getNext(), "A later setNext(other) must replace an earlier self‑reference");
    }

    @Test
    @DisplayName("Polymorphic next: subclass instance should be returned unchanged")
    void getNextReturnsSubclassInstance() {
        // Given: a subclass instance
        SubTokenConverter sub = new SubTokenConverter(TokenConverter.INTEGER);
        tokenConverter.setNext(sub);
        // When
        TokenConverter result = tokenConverter.getNext();
        // Then
        assertSame(sub, result, "getNext() must return the exact subclass instance that was set");
        assertTrue(result instanceof SubTokenConverter, "The returned instance should be recognised as SubTokenConverter");
    }

    @Test
    @DisplayName("Repeated identical setNext calls are idempotent")
    void repeatedSetNextWithSameInstance() {
        // Given: a token instance
        TokenConverter shared = new TestTokenConverter(TokenConverter.INTEGER);
        // When: set it twice
        tokenConverter.setNext(shared);
        tokenConverter.setNext(shared);
        // Then
        assertSame(shared, tokenConverter.getNext(), "Multiple setNext calls with the same instance must leave getNext() unchanged");
    }

    @Test
    @DisplayName("Calling getNext() does not modify the type field")
    void getNextHasNoSideEffectOnType() {
        // Given: a token with default type IDENTITY
        assertEquals(TokenConverter.IDENTITY, tokenConverter.getType(), "Pre‑condition: token type should be IDENTITY");
        // When: invoke getNext() (which returns null)
        tokenConverter.getNext();
        // Then: type must remain unchanged
        assertEquals(TokenConverter.IDENTITY, tokenConverter.getType(), "Invoking getNext() must not alter the token's type field");
    }
}
