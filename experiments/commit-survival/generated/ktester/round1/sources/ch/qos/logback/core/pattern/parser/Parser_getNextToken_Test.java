package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.spi.ScanException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Parser_getNextToken_Test {

    // -----------------------------------------------------------------------
    @Mock
    TokenStream // mocked dependency
    mockTokenStream;

    // parser under test
    Parser<Object> parser;

    // token list returned by the mock
    List<Token> tokenList;

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // Prepare a mutable list that the mock will return.
        tokenList = new ArrayList<>();
        // Stub the TokenStream#tokenize() method to return our list.
        when(mockTokenStream.tokenize()).thenReturn(tokenList);
        // Use the package‑private constructor that accepts a TokenStream.
        parser = new Parser<>(mockTokenStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockTokenStream);
    }

    // -----------------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getNextToken_returnsTokensInOrder() {
        // Arrange: create three distinct mock tokens.
        Token t1 = mock(Token.class);
        Token t2 = mock(Token.class);
        Token t3 = mock(Token.class);
        tokenList.add(t1);
        tokenList.add(t2);
        tokenList.add(t3);
        // Act & Assert: successive calls return the tokens in the same order.
        assertSame(t1, parser.getNextToken(), "First call should return the first token");
        assertSame(t2, parser.getNextToken(), "Second call should return the second token");
        assertSame(t3, parser.getNextToken(), "Third call should return the third token");
        // After the last token the method must return null.
        assertNull(parser.getNextToken(), "After the last token, null should be returned");
    }

    @Test
    void getNextToken_returnsNullWhenNoTokens() {
        // Arrange: tokenList is empty (default from setup).
        // Act: call the method.
        Token result = parser.getNextToken();
        // Assert: result must be null.
        assertNull(result, "When the token list is empty, getNextToken should return null");
    }

    @Test
    void getNextToken_multipleCallsAfterExhaustionAlwaysReturnNull() {
        // Arrange: a single mock token.
        Token only = mock(Token.class);
        tokenList.add(only);
        // First call consumes the only token.
        assertSame(only, parser.getNextToken(), "First call should return the only token");
        // Subsequent calls should keep returning null.
        assertNull(parser.getNextToken(), "Second call should return null");
        assertNull(parser.getNextToken(), "Third call should still return null");
    }

    @Test
    void getNextToken_pointerBeyondSize_returnsNull() throws Exception {
        // tokenList contains two tokens
        tokenList.add(mock(Token.class));
        tokenList.add(mock(Token.class));
        // Force pointer to a value larger than size (3 > 2)
        setField(parser, "pointer", 3);
        // Expect null without any exception
        assertNull(parser.getNextToken(), "When pointer > tokenList.size(), getNextToken should return null");
    }

    @Test
    void getNextToken_nullElementInList_isReturnedAsNull() throws Exception {
        // List: [Token('X'), null, Token('Y')]
        // placeholder for 'X'
        tokenList.add(mock(Token.class));
        // explicit null element
        tokenList.add(null);
        // placeholder for 'Y'
        tokenList.add(mock(Token.class));
        // Set pointer to the index of the null element
        setField(parser, "pointer", 1);
        // The method should return null (the element) and advance the pointer
        assertNull(parser.getNextToken(), "When the current element is null, getNextToken should return null");
        // Verify that pointer has been incremented to 2
        Field p = parser.getClass().getDeclaredField("pointer");
        p.setAccessible(true);
        assertEquals(2, p.getInt(parser), "Pointer must be incremented after returning a null element");
    }

    @Test
    void getNextToken_negativePointer_throwsIndexOutOfBoundsException() throws Exception {
        // tokenList with a single token
        tokenList.add(mock(Token.class));
        // Set pointer to -1
        setField(parser, "pointer", -1);
        // Expect IndexOutOfBoundsException because tokenList.get(-1) is illegal
        assertThrows(IndexOutOfBoundsException.class, () -> parser.getNextToken(), "Negative pointer should cause IndexOutOfBoundsException");
    }

    @Test
    void getNextToken_nullTokenList_throwsNullPointerException() throws Exception {
        // Replace the internal tokenList with null
        setField(parser, "tokenList", null);
        setField(parser, "pointer", 0);
        // Any call should hit a NPE when evaluating tokenList.size()
        assertThrows(NullPointerException.class, () -> parser.getNextToken(), "Null tokenList must cause NullPointerException");
    }

    @Test
    void getNextToken_multipleSequentialCallsCoverFullList() {
        // tokenList: [1,2,3] (mock tokens)
        tokenList.add(mock(Token.class));
        tokenList.add(mock(Token.class));
        tokenList.add(mock(Token.class));
        // First three calls should return the three tokens in order
        assertSame(tokenList.get(0), parser.getNextToken(), "First token should be returned");
        assertSame(tokenList.get(1), parser.getNextToken(), "Second token should be returned");
        assertSame(tokenList.get(2), parser.getNextToken(), "Third token should be returned");
        // Fourth call must return null (exhausted)
        assertNull(parser.getNextToken(), "After all tokens are consumed, null should be returned");
    }

    // -----------------------------------------------------------------------
    @Test
    void getNextToken_pointerAtEnd_returnsNull() throws Exception {
        tokenList.add(mock(Token.class));
        // pointer == size (1)
        setField(parser, "pointer", 1);
        assertNull(parser.getNextToken(), "When pointer equals tokenList.size(), getNextToken should return null");
    }
}
