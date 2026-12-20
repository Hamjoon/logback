package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TokenConverter_setNext_Test {

    private TokenConverter first;

    private TokenConverter second;

    private TokenConverter third;

    /**
     * Simple concrete subclass used only for testing.
     */
    private static class TestTokenConverter extends TokenConverter {

        // The real TokenConverter has a protected constructor that accepts the type.
        // We simply delegate to it.
        TestTokenConverter(int type) {
            super(type);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – fresh independent TokenConverter instances for each test.
        first = new TestTokenConverter(TokenConverter.IDENTITY);
        second = new TestTokenConverter(TokenConverter.INTEGER);
        third = new TestTokenConverter(TokenConverter.DATE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help GC and avoid accidental cross‑test leakage.
        first = null;
        second = null;
        third = null;
    }

    @Test
    void setNext_assignsNextConverter() {
        // WHEN
        first.setNext(second);
        // THEN
        assertSame(second, first.getNext(), "setNext should store the provided TokenConverter as the next element in the chain");
    }

    @Test
    void setNext_allowsNullToClearChain() {
        // GIVEN – a previously linked converter
        first.setNext(second);
        assertNotNull(first.getNext(), "Pre‑condition: next must be set before clearing it");
        // WHEN
        first.setNext(null);
        // THEN
        assertNull(first.getNext(), "Passing null to setNext should clear the existing link");
    }

    @Test
    void testSetNextBasic() {
        // description: Verify that setNext correctly assigns a non‑null TokenConverter to the next field.
        first.setNext(second);
        assertSame(second, first.getNext(), "setNext should store the provided TokenConverter as the next element in the chain");
    }

    @Test
    void testSetNextNull() {
        // description: Ensure that passing null clears the next reference without throwing an exception.
        // pre‑condition
        first.setNext(second);
        assertNotNull(first.getNext(), "Pre‑condition failed: next must be set before clearing it");
        first.setNext(null);
        assertNull(first.getNext(), "Passing null to setNext should clear the existing link");
    }

    @Test
    void testSetNextOverwrite() {
        // description: Set next twice and verify that the second call overwrites the previous reference.
        TokenConverter firstNext = new TestTokenConverter(TokenConverter.IDENTITY);
        TokenConverter secondNext = new TestTokenConverter(TokenConverter.INTEGER);
        first.setNext(firstNext);
        assertSame(firstNext, first.getNext(), "First assignment should succeed");
        // overwrite
        first.setNext(secondNext);
        assertSame(secondNext, first.getNext(), "Second assignment should overwrite the previous next reference");
    }

    @Test
    void testSetNextSelfReference() {
        // description: Assign the object to its own next field to confirm that self‑references are allowed.
        first.setNext(first);
        assertSame(first, first.getNext(), "A TokenConverter should be able to reference itself as the next element");
    }

    @Test
    void testSetNextChain() {
        // description: Create a three‑node chain by setting next on each node and verify the chain links correctly.
        first.setNext(second);
        second.setNext(third);
        assertSame(second, first.getNext(), "first.next should point to second");
        assertSame(third, second.getNext(), "second.next should point to third");
        assertNull(third.getNext(), "third.next should be null (end of chain)");
    }

    @Test
    void testSetNextDoesNotAffectType() {
        // description: Confirm that calling setNext does not modify the type field of the original TokenConverter.
        int initialType = TokenConverter.INTEGER;
        TokenConverter token = new TestTokenConverter(initialType);
        token.setNext(new TestTokenConverter(TokenConverter.IDENTITY));
        assertEquals(initialType, token.getType(), "setNext must not change the type of the TokenConverter");
    }

    @ParameterizedTest(name = "setNext with a newly created TokenConverter instance #{index}")
    @ValueSource(strings = { "IDENTITY", "INTEGER", "DATE" })
    void setNext_withVariousTypes(String typeName) {
        // This test shows that setNext works regardless of the concrete type value.
        int type = switch(typeName) {
            case "IDENTITY" ->
                TokenConverter.IDENTITY;
            case "INTEGER" ->
                TokenConverter.INTEGER;
            case "DATE" ->
                TokenConverter.DATE;
            default ->
                TokenConverter.IDENTITY;
        };
        TokenConverter newToken = new TestTokenConverter(type);
        first.setNext(newToken);
        assertSame(newToken, first.getNext(), "setNext should correctly store a newly created TokenConverter of type " + typeName);
    }
}