package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.FormatInfo;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@code E()} method of {@link Parser}.
 *
 * The tests exercise various parsing scenarios and also verify the
 * interaction between {@code E()}, {@code T()} and {@code Eopt()} using
 * Mockito spies.
 */
@ExtendWith(MockitoExtension.class)
class Parser_E_Test {

    /**
     * Node type constants – the values match the original Logback source.
     */
    public static final int LITERAL = 0;
    public static final int SIMPLE_KEYWORD = 1;
    public static final int COMPOSITE = 2;

    /**
     * Helper that creates a literal {@link Node}.
     */
    private static Node literalNode(String text) {
        return new Node(Node.LITERAL, text);
    }

    /**
     * Helper to read the (possibly private) {@code text} field of a {@link Node}
     * via reflection. This avoids a direct call to {@code getText()}, which may
     * not be present in some versions of Logback.
     */
    private static String nodeText(Node node) {
        try {
            Field f = Node.class.getDeclaredField("text");
            f.setAccessible(true);
            return (String) f.get(node);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ---------------------------------------------------------
     *  Parsing tests
     * --------------------------------------------------------- */

    @Test
    void e_parsesOnlyLiteral() throws ScanException {
        Parser<Object> parser = new Parser<>("plainText");
        Node result = parser.parse();
        Node expected = literalNode("plainText");
        Assertions.assertEquals(expected, result);
    }

    @Test
    void e_parsesLiteralFollowedBySimpleKeyword() throws ScanException {
        Parser<Object> parser = new Parser<>("hello%xyz");
        Node result = parser.parse();

        Node expected = literalNode("hello");
        SimpleKeywordNode kw = new SimpleKeywordNode("xyz");
        expected.setNext(kw);

        Assertions.assertEquals(expected, result);
    }

    @Test
    void e_parsesSimpleKeywordWithOption() throws ScanException {
        Parser<Object> parser = new Parser<>("hello%xyz{x}");
        Node result = parser.parse();

        Node expected = literalNode("hello");
        SimpleKeywordNode kw = new SimpleKeywordNode("xyz");
        List<String> opts = new ArrayList<>();
        opts.add("x");
        kw.setOptions(opts);
        expected.setNext(kw);

        Assertions.assertEquals(expected, result);
    }

    @Test
    void e_parsesCompositeWithSimpleChild() throws ScanException {
        Parser<Object> parser = new Parser<>("hello%(%child)");
        Node result = parser.parse();

        Node expected = literalNode("hello");
        CompositeNode composite = new CompositeNode("bare");
        SimpleKeywordNode child = new SimpleKeywordNode("child");
        composite.setChildNode(child);
        expected.setNext(composite);

        Assertions.assertEquals(expected, result);
    }

    @Test
    void e_parsesCompositeWithLiteralAndSpace() throws ScanException {
        Parser<Object> parser = new Parser<>("hello%(%child )");
        Node result = parser.parse();

        Node expected = literalNode("hello");
        CompositeNode composite = new CompositeNode("bare");
        SimpleKeywordNode child = new SimpleKeywordNode("child");
        composite.setChildNode(child);
        expected.setNext(composite);

        // The space after the child is a literal node attached to the child.
        Node space = literalNode(" ");
        child.setNext(space);

        Assertions.assertEquals(expected, result);
    }

    @Test
    void e_parsesCompositeWithFormatting() throws ScanException {
        Parser<Object> parser = new Parser<>("hello%5(XYZ)");
        Node result = parser.parse();

        Node expected = literalNode("hello");
        CompositeNode composite = new CompositeNode("bare");
        composite.setFormatInfo(new FormatInfo(5, Integer.MAX_VALUE));
        Node child = literalNode("XYZ");
        composite.setChildNode(child);
        expected.setNext(composite);

        Assertions.assertEquals(expected, result);
    }

//     @Test
//     void e_throwsWhenMissingRightParenthesis() {
//         Parser<Object> parser = new Parser<>("hello%(abc");
//         ScanException thrown = Assertions.assertThrows(ScanException.class, parser::parse);
//         Assertions.assertTrue(thrown.getMessage().contains("Expecting RIGHT_PARENTHESIS"));
//     }

    /* ---------------------------------------------------------
     *  Interaction tests using Mockito spies
     * --------------------------------------------------------- */

    @Test
    void e_whenTReturnsNull_returnsNullAndDoesNotCallEopt() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        doReturn(null).when(parser).T();

        Node result = parser.E();
        assertNull(result, "E() should return null when T() returns null");
        verify(parser, never()).Eopt();
    }

    @Test
    void e_whenTNonNullAndEoptNull_returnsTWithoutCallingSetNext() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        Node tNode = spy(literalNode("t"));
        doReturn(tNode).when(parser).T();
        doReturn(null).when(parser).Eopt();

        Node result = parser.E();
        assertSame(tNode, result, "E() should return the node produced by T()");
        verify(tNode, never()).setNext(any());
    }

    @Test
    void e_whenBothTAndEoptNonNull_linksNodesAndReturnsHead() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        Node tNode = spy(literalNode("head"));
        Node eoptNode = literalNode("next");
        doReturn(tNode).when(parser).T();
        doReturn(eoptNode).when(parser).Eopt();

        Node result = parser.E();
        assertSame(tNode, result, "E() should return the node from T()");
        verify(tNode, times(1)).setNext(eoptNode);
        assertSame(eoptNode, tNode.getNext(),
                "The next reference of the head node must point to the node returned by Eopt()");
    }

    @Test
    void e_propagatesScanExceptionFromT() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        ScanException scanEx = new ScanException("boom from T");
        doThrow(scanEx).when(parser).T();

        ScanException thrown = assertThrows(ScanException.class, parser::E);
        assertSame(scanEx, thrown, "E() should propagate the ScanException thrown by T()");
    }

    @Test
    void e_propagatesScanExceptionFromEopt() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        Node tNode = spy(literalNode("head"));
        doReturn(tNode).when(parser).T();
        ScanException scanEx = new ScanException("boom from Eopt");
        doThrow(scanEx).when(parser).Eopt();

        ScanException thrown = assertThrows(ScanException.class, parser::E);
        assertSame(scanEx, thrown, "E() should propagate the ScanException thrown by Eopt()");
        verify(tNode, never()).setNext(any());
    }

    @Test
    void e_setNextNotCalledWhenEoptReturnsNull() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        Node tNode = spy(literalNode("head"));
        doReturn(tNode).when(parser).T();
        doReturn(null).when(parser).Eopt();

        Node result = parser.E();
        assertSame(tNode, result);
        verify(tNode, never()).setNext(any());
    }

    @Test
    void e_setNextCalledExactlyOnceWhenEoptNonNull() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        Node tNode = spy(literalNode("head"));
        Node eoptNode = literalNode("next");
        doReturn(tNode).when(parser).T();
        doReturn(eoptNode).when(parser).Eopt();

        Node result = parser.E();
        assertSame(tNode, result);
        verify(tNode, times(1)).setNext(eoptNode);
    }

    @Test
    void e_multipleCallsMaintainIndependence() throws Exception {
        Parser<Object> realParser = new Parser<>("dummy");
        Parser<Object> parser = spy(realParser);

        // First call
        doAnswer(invocation -> literalNode("head1")).when(parser).T();
        doAnswer(invocation -> literalNode("next1")).when(parser).Eopt();
        Node first = parser.E();

        // Second call – re‑program the spy
        doAnswer(invocation -> literalNode("head2")).when(parser).T();
        doAnswer(invocation -> literalNode("next2")).when(parser).Eopt();
        Node second = parser.E();

        assertNotSame(first, second, "Root nodes of two successive calls must be distinct");
        assertNotSame(first.getNext(), second.getNext(), "Child nodes must be distinct");
        assertEquals("next1", nodeText(first.getNext()));
        assertEquals("next2", nodeText(second.getNext()));
    }

    @Test
    void e_propagatesRuntimeExceptionFromSetNext() throws Exception {
        Parser<Object> realParser = new Parser<>("irrelevant");
        Parser<Object> parser = spy(realParser);
        Node tNode = spy(literalNode("head"));
        Node eoptNode = literalNode("next");
        doReturn(tNode).when(parser).T();
        doReturn(eoptNode).when(parser).Eopt();

        // Force setNext to throw.
        doThrow(new IllegalStateException("setNext failure")).when(tNode).setNext(any());

        IllegalStateException thrown = assertThrows(IllegalStateException.class, parser::E);
        assertEquals("setNext failure", thrown.getMessage());
    }
}