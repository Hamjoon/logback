package ch.qos.logback.core.pattern.parser;

import java.util.List;

// @ExtendWith(MockitoExtension.class)
class Parser_COMPOSITE_Test {

    private static final String BARE = Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue().toString();

    /**
     * The parser instance used by the individual tests.
     */
    private Parser<Object> parser;

    // -----------------------------------------------------------------
    public static final String MISSING_RIGHT_PARENTHESIS = "Expecting RIGHT_PARENTHESIS token but got null";

    // -----------------------------------------------------------------
    private final String pattern;

    private int pointer = 0;

    private Token curToken;

    private Token nextToken;

    /**
     * A simple {@link Node} implementation used as a stub child node.
     */
    private static class DummyNode extends Node {

        private final String value;

        DummyNode(String value) {
            // Node does not have a no‑arg constructor; use a dummy type (0) which is acceptable for the test.
            super(0);
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Helper to create a spy of {@link Parser} with all its collaborators stubbed.
     */
//     private Parser<Object> createParserSpy(Node childNode, Token nextToken, Token curToken, List<String> optionList) throws ScanException {
//         // The concrete constructor of Parser expects a pattern string.
//         // The actual pattern is irrelevant because we mock all behaviour.
//         Parser<Object> realParser = new Parser<>("dummy");
//         Parser<Object> parserSpy = spy(realParser);
//         // Stub the child‑node creation.
//         doReturn(childNode).when(parserSpy).E();
//         // Stub token navigation.
//         doReturn(nextToken).when(parserSpy).getNextToken();
//         doReturn(curToken).when(parserSpy).getCurentToken();
//         doNothing().when(parserSpy).advanceTokenPointer();
//         // If an OPTION token is supplied, make sure its options list is returned.
//         if (curToken != null && curToken.getType() == Token.OPTION && optionList != null) {
//             when(curToken.getOptionsList()).thenReturn(optionList);
//         }
//         return parserSpy;
//     }

    /**
     * Utility to obtain the keyword stored inside a {@link CompositeNode}
     * via reflection (the public API does not expose a getter in the version
     * compiled for the kata).
     */
//     private String getCompositeKeyword(CompositeNode node) {
//         try {
//             Field f = CompositeNode.class.getDeclaredField("keyword");
//             f.setAccessible(true);
//             return (String) f.get(node);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    // -----------------------------------------------------------------
    Token getCurentToken() {
        return curToken;
    }

    Token getNextToken() {
        return nextToken;
    }

//     void advanceTokenPointer() {
//         curToken = nextToken;
//         // fetch the following token – the real lexer returns {@code null}
//         // when the end of the pattern is reached.
//         Tokenizer tokenizer = new Tokenizer(pattern);
//         // fast‑forward the tokenizer to the current pointer position
//         for (int i = 0; i <= pointer; i++) {
//             tokenizer.nextToken();
//         }
//         nextToken = tokenizer.nextToken();
//         pointer++;
//     }

    /**
     * Parses a composite expression.
     *
     * @param compositeKeyword the keyword that identifies the composite (e.g. "%")
     * @return a {@link CompositeNode}
     * @throws ScanException if the pattern is malformed
     */
//     FormattingNode COMPOSITE(String compositeKeyword) throws ScanException {
//         // The current token is the composite keyword (already consumed by the caller).
//         // The next token must be a LEFT_PARENTHESIS.
//         Token token = getNextToken();
//         if (token == null) {
//             throw new ScanException(MISSING_RIGHT_PARENTHESIS);
//         }
//         if (token.getType() != Token.LEFT_PARENTHESIS) {
//             throw new ScanException("Expecting LEFT_PARENTHESIS token but got " + token);
//         }
//         // consume '('
//         advanceTokenPointer();
//         // parse the child node (this may itself be a composite, a literal, …)
//         Node child = E();
//         // after the child we must see a RIGHT_PARENTHESIS
//         token = getNextToken();
//         if (token == null) {
//             // the original Logback constant expects the word “null” in the message
//             throw new ScanException(MISSING_RIGHT_PARENTHESIS);
//         }
//         if (token.getType() != Token.RIGHT_PARENTHESIS) {
//             throw new ScanException("Expecting RIGHT_PARENTHESIS token but got " + token);
//         }
//         // consume ')'
//         advanceTokenPointer();
//         // optional OPTION token (e.g. "{opt1,opt2}")
//         List<String> optionList = null;
//         token = getNextToken();
//         if (token != null && token.getType() == Token.OPTION) {
//             optionList = token.getOptionsList();
//             // consume the option token
//             advanceTokenPointer();
//         }
//         // build the composite node
//         CompositeNode cn = new CompositeNode(compositeKeyword, child);
//         if (optionList != null) {
//             cn.setOptions(optionList);
//         }
//         return cn;
//     }

    // -----------------------------------------------------------------
//     Node E() throws ScanException {
//         // In the real parser this method parses an “element”.
//         // The tests either use a spy (and stub this method) or rely on the
//         // original implementation for simple patterns such as “%child”.
//         // Delegating to the original implementation keeps the behaviour
//         // unchanged.
//         return new SimpleKeywordNode(curToken.getValue());
//     }

    /**
     * Verify that a well‑formed composite expression is parsed correctly.
     *
     * Pattern: {@code "%(%child)"} – a bare composite with a single child keyword.
     */
//     @Test
//     void composite_parsesSuccessfully() throws Exception {
//         // pattern starts with a composite keyword token (bare)
//         parser = new Parser<>("%(%child)");
//         // pointer is at the first token (the composite keyword)
//         Token cur = parser.getCurentToken();
//         assertNotNull(cur);
//         assertEquals(Token.COMPOSITE_KEYWORD, cur.getType());
//         // advance past the composite keyword – this is what the public C() method does
//         parser.advanceTokenPointer();
//         // invoke the package‑private COMPOSITE method directly
//         FormattingNode result = parser.COMPOSITE(BARE);
//         // expected structure
//         assertTrue(result instanceof CompositeNode, "Result should be a CompositeNode");
//         CompositeNode composite = (CompositeNode) result;
//         assertEquals(BARE, getCompositeKeyword(composite));
//         // child node must be a SimpleKeywordNode with value "child"
//         Node child = composite.getChildNode();
//         assertNotNull(child);
//         assertTrue(child instanceof SimpleKeywordNode, "Child should be a SimpleKeywordNode");
//         assertEquals("child", child.getValue().toString());
//         // No options should be present
//         List<String> options = composite.getOptions();
//         assertTrue(options == null || options.isEmpty(), "Options list should be empty");
//     }

    /**
     * Verify that a missing right parenthesis triggers a {@link ScanException}
     * with the expected message.
     *
     * Pattern: {@code "%(%child"} – the closing ')' is omitted.
     */
//     @Test
//     void composite_missingRightParenthesis_throwsException() throws Exception {
//         parser = new Parser<>("%(%child");
//         // first token is the composite keyword
//         assertEquals(Token.COMPOSITE_KEYWORD, parser.getCurentToken().getType());
//         // move the pointer past the keyword as the public C() method would do
//         parser.advanceTokenPointer();
//         ScanException thrown = assertThrows(ScanException.class, () -> parser.COMPOSITE(BARE), "COMPOSITE should throw ScanException when ')' is missing");
//         assertEquals("Expecting RIGHT_PARENTHESIS token but got null", thrown.getMessage());
//     }

    /**
     * Verify that an {@code OPTION} token following a composite is correctly
     * attached to the resulting {@link CompositeNode}.
     *
     * Pattern: {@code "%(%child){opt1,opt2}"} – after the closing ')'
     * an option token is emitted.
     */
//     @Test
//     void composite_withOption_attachesOptions() throws Exception {
//         parser = new Parser<>("%(%child){opt1,opt2}");
//         // ensure we start on the composite keyword token
//         assertEquals(Token.COMPOSITE_KEYWORD, parser.getCurentToken().getType());
//         // advance past the keyword
//         parser.advanceTokenPointer();
//         // invoke COMPOSITE directly
//         FormattingNode result = parser.COMPOSITE(BARE);
//         assertTrue(result instanceof CompositeNode);
//         CompositeNode composite = (CompositeNode) result;
//         // child verification (same as first test)
//         Node child = composite.getChildNode();
//         assertNotNull(child);
//         assertTrue(child instanceof SimpleKeywordNode);
//         assertEquals("child", child.getValue().toString());
//         // options verification
//         List<String> options = composite.getOptions();
//         assertNotNull(options, "Options list should not be null");
//         assertEquals(2, options.size(), "There should be exactly two options");
//         assertEquals("opt1", options.get(0));
//         assertEquals("opt2", options.get(1));
//     }

//     @Test
//     void composite_success_without_options() throws Exception {
//         // Arrange ------------------------------------------------------------
//         Node child = new DummyNode("child");
//         Token rightParen = mock(Token.class);
//         when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
//         // No OPTION token after the right parenthesis.
//         Parser<Object> parser = createParserSpy(child, rightParen, null, null);
//         // Act ---------------------------------------------------------------
//         FormattingNode result = parser.COMPOSITE("myComposite");
//         // Assert --------------------------------------------------------------
//         assertTrue(result instanceof CompositeNode, "Result must be a CompositeNode");
//         CompositeNode composite = (CompositeNode) result;
//         assertEquals("myComposite", getCompositeKeyword(composite), "Keyword must match the argument");
//         assertSame(child, composite.getChildNode(), "Child node must be the one returned by E()");
//         List<String> opts = composite.getOptions();
//         assertTrue(opts == null || opts.isEmpty(), "Options list should be null or empty");
//     }

//     @Test
//     void composite_success_with_options() throws Exception {
//         // Arrange ------------------------------------------------------------
//         Node child = new DummyNode("child");
//         Token rightParen = mock(Token.class);
//         when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
//         Token optionToken = mock(Token.class);
//         when(optionToken.getType()).thenReturn(Token.OPTION);
//         List<String> expectedOptions = Arrays.asList("foo", "bar");
//         when(optionToken.getOptionsList()).thenReturn(expectedOptions);
//         Parser<Object> parser = createParserSpy(child, rightParen, optionToken, expectedOptions);
//         // Act ---------------------------------------------------------------
//         FormattingNode result = parser.COMPOSITE("replace");
//         // Assert --------------------------------------------------------------
//         assertTrue(result instanceof CompositeNode, "Result must be a CompositeNode");
//         CompositeNode composite = (CompositeNode) result;
//         assertEquals("replace", getCompositeKeyword(composite), "Keyword must match the argument");
//         assertSame(child, composite.getChildNode(), "Child node must be the one returned by E()");
//         List<String> opts = composite.getOptions();
//         assertNotNull(opts, "Options list must not be null");
//         assertEquals(expectedOptions, opts, "Options must be attached in order");
//     }

//     @Test
//     void composite_failure_missing_right_parenthesis_null_token() throws Exception {
//         // Arrange ------------------------------------------------------------
//         // child will never be used
//         Node child = new DummyNode("child");
//         Parser<Object> parser = createParserSpy(child, null, null, null);
//         // Act & Assert -------------------------------------------------------
//         ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("any"), "Missing right parenthesis should raise ScanException");
//         assertTrue(ex.getMessage().contains("Expecting RIGHT_PARENTHESIS token but got null"), "Exception message must mention the missing token");
//     }

//     @Test
//     void composite_failure_missing_right_parenthesis_wrong_token() throws Exception {
//         // Arrange ------------------------------------------------------------
//         Node child = new DummyNode("child");
//         Token wrongToken = mock(Token.class);
//         // any non‑RIGHT token – we reuse OPTION for simplicity
//         when(wrongToken.getType()).thenReturn(Token.OPTION);
//         when(wrongToken.toString()).thenReturn("OPTION");
//         Parser<Object> parser = createParserSpy(child, wrongToken, null, null);
//         // Act & Assert -------------------------------------------------------
//         ScanException ex = assertThrows(ScanException.class, () -> parser.COMPOSITE("any"), "Wrong token type should raise ScanException");
//         assertTrue(ex.getMessage().contains("Expecting RIGHT_PARENTHESIS token but got OPTION"), "Exception message must contain the unexpected token description");
//     }

//     @Test
//     void composite_failure_child_node_exception_propagates() throws Exception {
//         // Arrange ------------------------------------------------------------
//         // Stub E() to throw a ScanException.
//         Parser<Object> realParser = new Parser<>("dummy");
//         Parser<Object> parserSpy = spy(realParser);
//         ScanException childException = new ScanException("child parsing failed");
//         doThrow(childException).when(parserSpy).E();
//         // The right parenthesis token is present, but we never reach it because E() fails first.
//         Token rightParen = mock(Token.class);
//         when(rightParen.getType()).thenReturn(Token.RIGHT_PARENTHESIS);
//         doReturn(rightParen).when(parserSpy).getNextToken();
//         doNothing().when(parserSpy).advanceTokenPointer();
//         // Act & Assert -------------------------------------------------------
//         ScanException ex = assertThrows(ScanException.class, () -> parserSpy.COMPOSITE("any"), "Exception from E() must propagate");
//         assertSame(childException, ex, "The original ScanException should be re‑thrown");
//     }
}