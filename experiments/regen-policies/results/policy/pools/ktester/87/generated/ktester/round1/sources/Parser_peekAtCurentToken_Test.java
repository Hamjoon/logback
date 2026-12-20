package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Parser_peekAtCurentToken_Test {

    // -----------------------------------------------------------------------
    private List<Token> tokenList;

    private Parser parser;

    @Mock
    private Token // first token
    token0;

    @Mock
    private Token // second token
    token1;

    @BeforeEach
    void setupBeforeEach() {
        // Build a deterministic token list containing two mocked tokens.
        tokenList = new ArrayList<>();
        tokenList.add(token0);
        tokenList.add(token1);
        // Create the Parser under test.
        parser = new Parser(tokenList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the
        // pattern consistent with the template.
        parser = null;
        tokenList = null;
    }

    /**
     * Provides a stream of arguments for {@link #parameterizedPeekTest}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a {@code List<Token>} (may be {@code null})</li>
     *   <li>an {@code int} pointer value</li>
     *   <li>the expected outcome:
     *       <ul>
     *         <li>a {@link Token} instance (for successful returns),</li>
     *         <li>{@code null} (for a {@code null} return), or</li>
     *         <li>a {@link Class}&lt;? extends Throwable&gt; (for expected exceptions).</li>
     *       </ul>
     *   </li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> providePeekCases() {
        // Helper to create distinct mock tokens with identifiable names.
        Token tokenA = mock(Token.class, "tokenA");
        Token tokenB = mock(Token.class, "tokenB");
        Token tokenC = mock(Token.class, "tokenC");
        Token tokenOnly = mock(Token.class, "tokenOnly");
        Token tokenNeg = mock(Token.class, "tokenNeg");
        Token tokenFirst = mock(Token.class, "tokenFirst");
        Token tokenSecond = mock(Token.class, "tokenSecond");
        Token tokenThird = mock(Token.class, "tokenThird");
        Token tokenX = mock(Token.class, "tokenX");
        Token tokenY = mock(Token.class, "tokenY");
        Token tokenZ = mock(Token.class, "tokenZ");
        return Stream.of(// 1. pointer within bounds, first element
        arguments(List.of(tokenA, tokenB), 0, tokenA), // 2. single‑element list, pointer at 0
        arguments(List.of(tokenOnly), 0, tokenOnly), // 3. empty list, pointer 0 -> null
        arguments(Collections.emptyList(), 0, null), // 4. pointer equals list size -> null
        arguments(List.of(tokenA, tokenB), 2, null), // 5. pointer far beyond size -> null
        arguments(List.of(tokenA, tokenB, tokenC), 5, null), // 6. negative pointer -> IndexOutOfBoundsException
        arguments(List.of(tokenNeg), -1, IndexOutOfBoundsException.class), // 7. pointer to last element of three‑element list
        arguments(List.of(tokenA, tokenB, tokenC), 2, tokenC), // 8. pointer in the middle of a three‑element list
        arguments(List.of(tokenFirst, tokenSecond, tokenThird), 1, tokenSecond), // 9. list contains a null token -> null is returned
        arguments(List.of((Token) null), 0, null), // 10. tokenList itself is null -> NullPointerException
        arguments(null, 0, NullPointerException.class), // 11. pointer = Integer.MAX_VALUE -> null
        arguments(List.of(tokenX, tokenY), Integer.MAX_VALUE, null), // 12. pointer = Integer.MIN_VALUE -> IndexOutOfBoundsException
        arguments(List.of(tokenOnly), Integer.MIN_VALUE, IndexOutOfBoundsException.class));
    }

    // -----------------------------------------------------------------------
    @Test
    void peekWhenPointerAtStartReturnsFirstToken() {
        // pointer defaults to 0
        Token result = parser.peekAtCurentToken();
        assertSame(token0, result, "peekAtCurentToken should return the token at index 0");
        assertEquals(0, parser.pointer, "peekAtCurentToken must not advance the pointer");
    }

    @Test
    void peekWhenPointerInMiddleReturnsCorrespondingToken() {
        // Move pointer manually (package‑private field, accessible from same package)
        parser.pointer = 1;
        Token result = parser.peekAtCurentToken();
        assertSame(token1, result, "peekAtCurentToken should return the token at index 1");
        assertEquals(1, parser.pointer, "peekAtCurentToken must not modify the pointer");
    }

    @Test
    void peekWhenPointerBeyondListReturnsNull() {
        // Position pointer after the last element (size == 2)
        parser.pointer = 2;
        Token result = parser.peekAtCurentToken();
        assertNull(result, "peekAtCurentToken should return null when pointer is out of bounds");
        assertEquals(2, parser.pointer, "peekAtCurentToken must not modify the pointer");
    }

    @Test
    void peekWithEmptyTokenListReturnsNull() {
        // Create a parser with an empty list
        Parser emptyParser = new Parser(new ArrayList<>());
        // pointer is 0 by default
        Token result = emptyParser.peekAtCurentToken();
        assertNull(result, "peekAtCurentToken should return null for an empty token list");
        assertEquals(0, emptyParser.pointer, "pointer should remain unchanged");
    }

    @ParameterizedTest(name = "[{index}] pointer={1}, listSize={2}")
    @MethodSource("providePeekCases")
    void parameterizedPeekTest(List<Token> list, int pointer, Object expected) {
        // Construct the parser (may receive a null list)
        Parser p = new Parser(list);
        // Directly set the package‑private pointer field.
        p.pointer = pointer;
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception.
            assertThrows((Class<? extends Throwable>) expected, p::peekAtCurentToken, () -> "Expected exception " + ((Class<?>) expected).getSimpleName());
        } else {
            // Normal execution path.
            Token result = p.peekAtCurentToken();
            if (expected == null) {
                assertNull(result, "Expected null result");
            } else {
                assertSame(expected, result, "Returned token should be the expected instance");
            }
            // Verify that the method does not modify the pointer.
            assertEquals(pointer, p.pointer, "peekAtCurentToken must not change the pointer");
        }
    }
}
