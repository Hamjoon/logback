package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.List;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.Converter;

@ExtendWith(MockitoExtension.class)
class Parser_Eopt_Test {

    /**
     * Minimal concrete implementation of {@link Parser}.  All abstract
     * methods return {@code null} because they are not exercised by the
     * {@code Eopt()} tests, except for {@code getCurentToken()} which
     * reads the {@code tokenList} field.
     */
    private static class DummyParser extends Parser<Object> {

        DummyParser(List<Token> tokens) throws ScanException {
            // Use a non‑empty dummy pattern so that TokenStream does not reject it.
            super(new TokenStream("dummy"));
            // Replace the token list with the one supplied by the test.
            try {
                Field tokenListField = Parser.class.getDeclaredField("tokenList");
                tokenListField.setAccessible(true);
                tokenListField.set(this, tokens);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        FormattingNode C() {
            return null;
        }

        @Override
        FormattingNode COMPOSITE(String keyword) {
            return null;
        }

        @Override
        Node E() {
            return null;
        }

        @Override
        FormattingNode SINGLE() {
            return null;
        }

        @Override
        Node T() {
            return null;
        }

        @Override
        void advanceTokenPointer() {
            /* no‑op for our tests */
        }

        @Override
        public Converter<Object> compile(Node top, java.util.Map<String, String> converterMap) {
            return null;
        }

        @Override
        void expectNotNull(Token t, String expected) {
            /* no‑op */
        }

        @Override
        Token getCurentToken() {
            // Default implementation that works on the injected token list.
            // If the list is {@code null} a {@link NullPointerException} will be thrown,
            // which is exactly what we want for the corresponding test case.
            List<Token> list = (List<Token>) getTokenListViaReflection();
            int ptr = (int) getPointerViaReflection();
            return (list == null || ptr >= list.size()) ? null : list.get(ptr);
        }

        @Override
        Token getNextToken() {
            return null;
        }

        @Override
        public Node parse() throws ScanException {
            return null;
        }

        /* ----------------------------------------------------------------- */
        /*  Reflection helpers – used only inside the test harness            */
        /* ----------------------------------------------------------------- */
        private Object getTokenListViaReflection() {
            try {
                Field f = Parser.class.getDeclaredField("tokenList");
                f.setAccessible(true);
                return f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        private Object getPointerViaReflection() {
            try {
                Field f = Parser.class.getDeclaredField("pointer");
                f.setAccessible(true);
                return f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * When the token stream is empty {@code getCurentToken()} returns {@code null}
     * and {@code Eopt()} must return {@code null} without invoking {@code E()}.
     */
    @Test
    void shouldReturnNullWhenNoTokensAvailable() throws ScanException {
        // Arrange: mock a TokenStream that yields an empty token list.
        TokenStream emptyTokenStream = mock(TokenStream.class);
        when(emptyTokenStream.tokenize()).thenReturn(Collections.emptyList());
        // The parser constructor that accepts a TokenStream is package‑private,
        // but the test class is in the same package, so we can call it directly.
        Parser<Object> parser = new Parser<>(emptyTokenStream);
        // Act
        Node result = parser.Eopt();
        // Assert
        assertNull(result, "Eopt() should return null when there is no current token");
    }

    /**
     * When a token is present {@code Eopt()} must delegate to {@code E()} and
     * return whatever {@code E()} returns.
     */
    @Test
    void shouldDelegateToEWhenTokenExists() throws ScanException {
        // Arrange: a real parser built from a simple pattern that yields at least one token.
        Parser<Object> realParser = new Parser<>("hello");
        // Spy the parser so we can stub the package‑private method E().
        Parser<Object> parserSpy = spy(realParser);
        // Create a sentinel node that will be returned from the stubbed E().
        Node sentinel = new Node(Node.LITERAL, "sentinel");
        doReturn(sentinel).when(parserSpy).E();
        // Act
        Node result = parserSpy.Eopt();
        // Assert
        assertSame(sentinel, result, "Eopt() should return the node produced by E()");
        // Verify that E() was indeed invoked exactly once.
        verify(parserSpy, times(1)).E();
    }

    /**
     * When the token stream is empty {@code getCurentToken()} returns {@code null}
     * and {@code Eopt()} must return {@code null} without invoking {@code E()}.
     */
    @Test
    void testEoptWhenNoToken() throws ScanException {
        // Arrange: an empty token list.
        DummyParser parser = new DummyParser(Collections.emptyList());
        // Act
        Node result = parser.Eopt();
        // Assert
        assertNull(result, "Eopt() should return null when there is no current token");
    }

    /**
     * When a token is present {@code Eopt()} must delegate to {@code E()}
     * and return whatever {@code E()} returns.
     */
    @Test
    void testEoptWhenTokenPresent() throws ScanException {
        // Arrange: a token list with a single dummy token.
        Token dummyToken = mock(Token.class);
        DummyParser realParser = new DummyParser(Collections.singletonList(dummyToken));
        // Spy the parser so we can stub the abstract {@code E()} method.
        DummyParser parserSpy = spy(realParser);
        // Create a sentinel node that will be returned from the stubbed {@code E()}.
        Node sentinel = new Node(Node.LITERAL, "sentinel");
        doReturn(sentinel).when(parserSpy).E();
        // Act
        Node result = parserSpy.Eopt();
        // Assert
        assertSame(sentinel, result, "Eopt() should return the node produced by E()");
        verify(parserSpy, times(1)).E();
    }

    /**
     * If {@code E()} throws a {@link ScanException}, {@code Eopt()} must let it
     * propagate unchanged.
     */
    @Test
    void testEoptPropagatesException() throws ScanException {
        // Arrange: a parser with a non‑null token so that {@code E()} is invoked.
        Token dummyToken = mock(Token.class);
        DummyParser realParser = new DummyParser(Collections.singletonList(dummyToken));
        DummyParser parserSpy = spy(realParser);
        // Stub {@code E()} to throw a ScanException.
        ScanException scanException = new ScanException("forced");
        doThrow(scanException).when(parserSpy).E();
        // Act & Assert
        ScanException thrown = assertThrows(ScanException.class, parserSpy::Eopt, "Eopt() should propagate ScanException thrown by E()");
        assertSame(scanException, thrown, "The propagated exception must be the original instance");
    }

    /**
     * If the internal {@code tokenList} field is {@code null}, the default
     * implementation of {@code getCurentToken()} throws a {@link NullPointerException},
     * which must propagate out of {@code Eopt()}.
     */
    @Test
    void testEoptWhenTokenListIsNull() throws Exception {
        // Arrange: create a parser with a non‑null list, then set the field to null via reflection.
        DummyParser parser = new DummyParser(Collections.singletonList(mock(Token.class)));
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        // force NPE inside getCurentToken()
        tokenListField.set(parser, null);
        // Act & Assert
        assertThrows(NullPointerException.class, parser::Eopt, "Eopt() should let NullPointerException from getCurentToken() propagate");
    }

    /**
     * When a subclass overrides {@code getCurentToken()} to throw an unchecked
     * exception (e.g., {@link IllegalStateException}), {@code Eopt()} must not
     * catch it.
     */
    @Test
    void testEoptWhenGetCurrentTokenThrowsRuntime() {
        // Arrange: anonymous subclass that deliberately throws.
        Parser<Object> parser;
        try {
            parser = new Parser<Object>("") {

                @Override
                FormattingNode C() {
                    return null;
                }

                @Override
                FormattingNode COMPOSITE(String keyword) {
                    return null;
                }

                @Override
                Node E() {
                    return null;
                }

                @Override
                FormattingNode SINGLE() {
                    return null;
                }

                @Override
                Node T() {
                    return null;
                }

                @Override
                void advanceTokenPointer() {
                }

                @Override
                public Converter<Object> compile(Node top, java.util.Map<String, String> converterMap) {
                    return null;
                }

                @Override
                void expectNotNull(Token t, String expected) {
                }

                @Override
                Token getCurentToken() {
                    throw new IllegalStateException("forced");
                }

                @Override
                Token getNextToken() {
                    return null;
                }

                @Override
                public Node parse() throws ScanException {
                    return null;
                }
            };
        } catch (ScanException e) {
            throw new RuntimeException(e);
        }
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, parser::Eopt, "Eopt() must propagate unchecked exceptions from getCurentToken()");
        assertEquals("forced", thrown.getMessage());
    }

    /**
     * When a subclass overrides {@code E()} to throw an unchecked exception
     * (e.g., {@link IllegalArgumentException}), the exception must bubble up
     * through {@code Eopt()}.
     */
    @Test
    void testEoptWhenEThrowsRuntime() {
        // Arrange: a parser with a non‑null token so that {@code E()} is called.
        Token dummyToken = mock(Token.class);
        Parser<Object> parser;
        try {
            parser = new Parser<Object>("") {

                @Override
                FormattingNode C() {
                    return null;
                }

                @Override
                FormattingNode COMPOSITE(String keyword) {
                    return null;
                }

                @Override
                Node E() {
                    throw new IllegalArgumentException("forced");
                }

                @Override
                FormattingNode SINGLE() {
                    return null;
                }

                @Override
                Node T() {
                    return null;
                }

                @Override
                void advanceTokenPointer() {
                }

                @Override
                public Converter<Object> compile(Node top, java.util.Map<String, String> converterMap) {
                    return null;
                }

                @Override
                void expectNotNull(Token t, String expected) {
                }

                @Override
                Token getCurentToken() {
                    // Return a dummy token to make the path go into E().
                    return dummyToken;
                }

                @Override
                Token getNextToken() {
                    return null;
                }

                @Override
                public Node parse() throws ScanException {
                    return null;
                }
            };
        } catch (ScanException e) {
            throw new RuntimeException(e);
        }
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, parser::Eopt, "Eopt() must propagate unchecked exceptions from E()");
        assertEquals("forced", thrown.getMessage());
    }
}
