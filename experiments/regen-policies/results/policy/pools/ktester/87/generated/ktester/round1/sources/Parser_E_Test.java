package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ScanException;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class Parser_E_Test {

    /**
     * Data holder for the parameterised tests of the three logical branches
     * inside {@code E()}.
     */
    private static class ConditionalBranchTestCase {

        // what the stubbed T() should return
        final Node tResult;

        // what the stubbed Eopt() should return
        final Node eoptResult;

        // the expected return value of E()
        final Node expectedResult;

        // human‑readable description for the test name
        final String description;

        ConditionalBranchTestCase(Node tResult, Node eoptResult, Node expectedResult, String description) {
            this.tResult = tResult;
            this.eoptResult = eoptResult;
            this.expectedResult = expectedResult;
            this.description = description;
        }

        /**
         * Used by the parameterised test name pattern.
         */
        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Creates a {@link Parser} for the given pattern.
     *
     * @param pattern the pattern string to be parsed
     * @return a freshly constructed parser
     */
    private Parser<Object> parserFor(String pattern) throws ScanException {
        return new Parser<>(pattern);
    }

    /**
     * Builds a simple literal node that can be used as a reference in assertions.
     */
    private Node literalNode(String text) {
        return new Node(Node.LITERAL, text);
    }

    /**
     * Builds a {@link SimpleKeywordNode} with the supplied keyword and optional
     * option list.
     */
    private SimpleKeywordNode keywordNode(String keyword, List<String> options) {
        SimpleKeywordNode node = new SimpleKeywordNode(keyword);
        if (options != null) {
            node.setOptions(options);
        }
        return node;
    }

    /**
     * Builds a {@link CompositeNode} that wraps a single child node.
     */
    private CompositeNode compositeNode(String keyword, Node child) {
        CompositeNode cn = new CompositeNode(keyword);
        cn.setChildNode(child);
        return cn;
    }

    /**
     * Supplies the three scenarios described in the JSON test case group
     * “Parser<E>.E() conditional branches”.
     */
    private static Stream<Arguments> conditionalBranchProvider() {
        // case 1: T() returns null → E() returns null, Eopt() never called
        ConditionalBranchTestCase case1 = new ConditionalBranchTestCase(null, null, null, "T returns null → E returns null");
        // case 2: T() returns a node, Eopt() returns null → node.next stays null
        Node nodeA2 = new Node(Node.LITERAL, "A");
        ConditionalBranchTestCase case2 = new ConditionalBranchTestCase(nodeA2, null, nodeA2, "T returns nodeA, Eopt returns null → nodeA.next == null");
        // case 3: T() returns a node, Eopt() returns another node → nodeA.next == nodeB
        Node nodeA3 = new Node(Node.LITERAL, "A");
        Node nodeB3 = new Node(Node.LITERAL, "B");
        // Expected result is nodeA3 with its next pointing to nodeB3
        nodeA3.next = nodeB3;
        ConditionalBranchTestCase case3 = new ConditionalBranchTestCase(new Node(Node.LITERAL, "A"), new Node(Node.LITERAL, "B"), nodeA3, "T returns nodeA, Eopt returns nodeB → nodeA.next == nodeB");
        return Stream.of(Arguments.of(case1), Arguments.of(case2), Arguments.of(case3));
    }

    @Test
    void eReturnsLiteralWhenPatternContainsOnlyText() throws Exception {
        Parser<Object> parser = parserFor("hello");
        // direct call to package‑private method
        Node result = parser.E();
        Node expected = literalNode("hello");
        assertEquals(expected, result);
    }

    @Test
    void eParsesLiteralFollowedBySimpleKeyword() throws Exception {
        Parser<Object> parser = parserFor("hello%xyz");
        Node result = parser.E();
        // Expected structure: LITERAL("hello") -> SimpleKeywordNode("xyz")
        Node expected = literalNode("hello");
        expected.next = keywordNode("xyz", null);
        assertEquals(expected, result);
    }

    @Test
    void eParsesLiteralFollowedBySimpleKeywordWithOption() throws Exception {
        Parser<Object> parser = parserFor("hello%xyz{x}");
        Node result = parser.E();
        // Expected: LITERAL("hello") -> SimpleKeywordNode("xyz") with option "x"
        Node expected = literalNode("hello");
        List<String> opts = new ArrayList<>();
        opts.add("x");
        expected.next = keywordNode("xyz", opts);
        assertEquals(expected, result);
    }

    @Test
    void eParsesCompositeNode() throws Exception {
        Parser<Object> parser = parserFor("hello%(%child)");
        Node result = parser.E();
        // Expected: LITERAL("hello") -> CompositeNode(BARE) -> SimpleKeywordNode("child")
        Node expected = literalNode("hello");
        CompositeNode composite = compositeNode(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString(), new SimpleKeywordNode("child"));
        expected.next = composite;
        assertEquals(expected, result);
    }

    @Test
    void eHandlesEmptyPatternWithScanException() {
        assertThrows(ScanException.class, () -> {
            Parser<Object> parser = parserFor("");
            // should propagate the exception from tokenisation / parsing
            parser.E();
        });
    }

    @Test
    void eReturnsNullWhenNoTokensRemain() throws Exception {
        Parser<Object> parser = parserFor("hello");
        // First call consumes the literal.
        Node first = parser.E();
        assertNotNull(first);
        // Second call should fail because there are no more tokens.
        assertThrows(IllegalStateException.class, parser::E);
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("conditionalBranchProvider")
    void eConditionalBranches(ConditionalBranchTestCase tc) throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a spy and stub the internal helper methods.
        // -----------------------------------------------------------------
        // pattern is irrelevant
        Parser<Object> realParser = parserFor("dummy");
        Parser<Object> parserSpy = spy(realParser);
        // Stub T()
        when(parserSpy.T()).thenReturn(tc.tResult);
        // Stub Eopt() – only relevant when T() is non‑null
        when(parserSpy.Eopt()).thenReturn(tc.eoptResult);
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Node result = parserSpy.E();
        // -----------------------------------------------------------------
        // Assert – verify return value and side‑effects.
        // -----------------------------------------------------------------
        assertEquals(tc.expectedResult, result, "Returned node does not match expectation");
        if (tc.tResult == null) {
            // When T() returns null, Eopt() must never be invoked.
            verify(parserSpy, never()).Eopt();
        } else {
            // When T() returns a node, Eopt() should be called exactly once.
            verify(parserSpy, times(1)).Eopt();
            if (tc.eoptResult != null) {
                // The returned node should have its `next` field set to the node
                // produced by Eopt().
                assertNotNull(result, "Result should not be null when T() is non‑null");
                assertSame(tc.eoptResult, result.next, "nodeA.next should be set to nodeB when Eopt() returns a node");
            } else {
                // No next node expected.
                assertNull(result.next, "nodeA.next must remain null when Eopt() returns null");
            }
        }
    }

    /**
     * Verifies that a {@link ScanException} thrown by {@code T()} propagates out
     * of {@code E()} unchanged.
     */
    @Test
    void ePropagatesScanExceptionFromT() throws Exception {
        Parser<Object> realParser = parserFor("malformed");
        Parser<Object> parserSpy = spy(realParser);
        // Force T() to throw a ScanException.
        when(parserSpy.T()).thenThrow(new ScanException("forced error"));
        // E() should re‑throw the same exception type.
        assertThrows(ScanException.class, parserSpy::E, "E() must propagate ScanException thrown by T()");
    }
}
