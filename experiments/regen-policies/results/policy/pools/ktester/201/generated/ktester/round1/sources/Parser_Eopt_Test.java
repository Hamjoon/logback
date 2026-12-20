package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Parser_Eopt_Test {

    /**
     * A parser instance that will be spied on in each test.
     */
    private Parser<Object> parser;

    /**
     * A fresh spy created before each test method.
     */
    private Parser<Object> spyParser;

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // any non‑empty pattern is sufficient – the token list will be populated,
        // but we will stub the methods that read from it.
        parser = new Parser<>("any");
        spyParser = Mockito.spy(parser);
    }

    @Test
    void eoptReturnsNullWhenCurrentTokenIsNull() throws ScanException {
        // GIVEN: getCurentToken() returns null
        doReturn(null).when(spyParser).getCurentToken();
        // WHEN
        Node result = spyParser.Eopt();
        // THEN
        assertNull(result, "Eopt() should return null when there is no current token");
        // verify that E() was never invoked
        verify(spyParser, never()).E();
    }

    @Test
    void eoptDelegatesToEWhenCurrentTokenIsPresent() throws ScanException {
        // GIVEN: a non‑null token and a stubbed E() result
        Token dummyToken = mock(Token.class);
        Node expectedNode = new Node(Node.LITERAL, "dummy");
        doReturn(dummyToken).when(spyParser).getCurentToken();
        doReturn(expectedNode).when(spyParser).E();
        // WHEN
        Node result = spyParser.Eopt();
        // THEN
        assertSame(expectedNode, result, "Eopt() should return the node produced by E()");
        // verify that E() was indeed called exactly once
        verify(spyParser, times(1)).E();
    }

    /**
     * If {@code E()} throws {@link ScanException}, Eopt() must propagate it.
     */
    @Test
    void eoptPropagatesScanExceptionFromE() throws ScanException {
        // GIVEN
        Token token = mock(Token.class);
        ScanException cause = new ScanException("boom");
        doReturn(token).when(spyParser).getCurentToken();
        doThrow(cause).when(spyParser).E();
        // WHEN / THEN
        ScanException thrown = assertThrows(ScanException.class, () -> spyParser.Eopt(), "Eopt() should propagate ScanException thrown by E()");
        assertSame(cause, thrown, "The propagated exception must be the original one");
    }

    /**
     * If {@code E()} returns {@code null}, Eopt() must return {@code null}.
     */
    @Test
    void eoptReturnsNullWhenEReturnsNull() throws ScanException {
        // GIVEN
        Token token = mock(Token.class);
        doReturn(token).when(spyParser).getCurentToken();
        doReturn(null).when(spyParser).E();
        // WHEN
        Node result = spyParser.Eopt();
        // THEN
        assertNull(result, "Eopt() should return null when E() returns null");
        verify(spyParser, times(1)).E();
    }

    /**
     * Verify correct behaviour when the internal token list contains exactly one token
     * (i.e. the pointer is positioned at the last element).  We let the real
     * {@code getCurentToken()} implementation run and only stub {@code E()}.
     */
    @Test
    void eoptWithSingleTokenInList() throws Exception {
        // GIVEN: a real token list with a single token
        Token singleToken = mock(Token.class);
        List<Token> tokenList = Collections.singletonList(singleToken);
        // Use reflection to inject the list and set pointer = 0 (the default after construction)
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);
        // Re‑create the spy after the field manipulation so that the spy sees the updated state
        spyParser = Mockito.spy(parser);
        Node expected = new Node(Node.LITERAL, "single");
        doReturn(expected).when(spyParser).E();
        // WHEN
        Node result = spyParser.Eopt();
        // THEN
        assertSame(expected, result, "Eopt() should delegate to E() and return its result even for a single‑token list");
        verify(spyParser, times(1)).E();
    }

    /**
     * When the internal {@code tokenList} reference is {@code null},
     * {@code getCurentToken()} (and therefore {@code Eopt()}) will throw a
     * {@link NullPointerException}.  The test verifies that the unchecked
     * exception propagates unchanged.
     */
    @Test
    void eoptThrowsNullPointerExceptionWhenTokenListIsNull() throws Exception {
        // GIVEN: force tokenList to null via reflection
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, null);
        // Re‑create the spy so that it operates on the mutated instance
        spyParser = Mockito.spy(parser);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spyParser.Eopt(), "Eopt() should propagate NullPointerException when tokenList is null");
    }
}