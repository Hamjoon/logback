package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TokenConverter_getNext_Test {

    /**
     * Instance under test.
     */
    private TokenConverter tokenConverter;

    /**
     * A second token used to verify chaining.
     */
    private TokenConverter nextToken;

    /**
     * A simple concrete subclass used only for testing the base class behavior.
     */
    private static class TestTokenConverter extends TokenConverter {

        TestTokenConverter(int type) {
            super(type);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh TokenConverter with an arbitrary type (e.g., IDENTITY).
        tokenConverter = new TestTokenConverter(TokenConverter.IDENTITY);
        // Create a second token that will be linked via setNext().
        nextToken = new TestTokenConverter(TokenConverter.INTEGER);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help garbage collection; not strictly necessary but clean.
        tokenConverter = null;
        nextToken = null;
    }

    @Test
    @DisplayName("getNext() returns the token set via setNext()")
    void getNext_returnsConfiguredNextToken() {
        // given
        tokenConverter.setNext(nextToken);
        // when
        TokenConverter actual = tokenConverter.getNext();
        // then
        assertSame(nextToken, actual, "getNext() should return the exact instance that was set with setNext()");
    }

    @Test
    @DisplayName("getNext() returns null when no next token has been set")
    void getNext_returnsNullWhenNotConfigured() {
        // given: tokenConverter has no next token (default state)
        // when
        TokenConverter actual = tokenConverter.getNext();
        // then
        assertNull(actual, "getNext() should return null when no next token has been configured");
    }

    @Test
    @DisplayName("Default state – newly created TokenConverter has null next")
    void getNext_Default_isNull() {
        // The tokenConverter is freshly created in @BeforeEach.
        assertNull(tokenConverter.getNext(), "A newly created TokenConverter should have its 'next' field initialized to null.");
    }

    @Test
    @DisplayName("After setNext(b) – getNext() returns the same instance b")
    void getNext_AfterSet_returnsSameInstance() {
        tokenConverter.setNext(nextToken);
        assertSame(nextToken, tokenConverter.getNext(), "After calling setNext(b), getNext() must return the same instance b.");
    }

    @Test
    @DisplayName("Chain a → b → c – each getNext() returns the correct successor")
    void getNext_Chain_verifiesSuccessors() {
        // Arrange a chain a → b → c
        // a
        TokenConverter a = tokenConverter;
        // b
        TokenConverter b = nextToken;
        // c
        TokenConverter c = new TestTokenConverter(TokenConverter.DATE);
        a.setNext(b);
        b.setNext(c);
        // Act & Assert
        assertSame(b, a.getNext(), "a.getNext() should return b");
        assertSame(c, b.getNext(), "b.getNext() should return c");
        assertNull(c.getNext(), "c.getNext() should be null (end of chain)");
    }

    @Test
    @DisplayName("Self‑reference – a.setNext(a) should make getNext() return itself")
    void getNext_SelfReference_returnsSelf() {
        tokenConverter.setNext(tokenConverter);
        assertSame(tokenConverter, tokenConverter.getNext(), "A self‑reference is allowed; getNext() should return the same instance.");
    }

    @Test
    @DisplayName("Explicit setNext(null) resets the next field to null")
    void getNext_SetNull_resetsToNull() {
        // First set a non‑null next to ensure the reset really clears it.
        tokenConverter.setNext(nextToken);
        assertNotNull(tokenConverter.getNext(), "Precondition: next should be non‑null before resetting.");
        // Now reset to null.
        tokenConverter.setNext(null);
        assertNull(tokenConverter.getNext(), "After calling setNext(null), getNext() must return null.");
    }

    @Test
    @DisplayName("Calling getNext() on a null reference throws NullPointerException")
    void getNext_NullInstance_throwsNPE() {
        TokenConverter nullRef = null;
        assertThrows(NullPointerException.class, () -> nullRef.getNext(), "Invoking getNext() on a null TokenConverter reference should throw NullPointerException.");
    }

    @ParameterizedTest(name = "setNext({0}) → getNext() returns {0}")
    @ValueSource(strings = { "null", "self" })
    @DisplayName("Parameterized test for setNext variations")
    void getNext_Parameterized_variations(String scenario) {
        switch(scenario) {
            case "null":
                tokenConverter.setNext(null);
                assertNull(tokenConverter.getNext(), "setNext(null) should result in getNext() returning null.");
                break;
            case "self":
                tokenConverter.setNext(tokenConverter);
                assertSame(tokenConverter, tokenConverter.getNext(), "setNext(self) should result in getNext() returning the same instance.");
                break;
            default:
                fail("Unexpected scenario: " + scenario);
        }
    }
}