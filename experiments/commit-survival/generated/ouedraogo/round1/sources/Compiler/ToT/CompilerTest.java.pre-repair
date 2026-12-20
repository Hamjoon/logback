package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompilerTest {

    /* ----------------------------------------------------------------------
     * Helper reflection utilities to obtain Node type constants (LITERAL,
     * SIMPLE_KEYWORD, COMPOSITE_KEYWORD) without depending on their actual
     * numeric values.
     * ---------------------------------------------------------------------- */
    private static final int NODE_LITERAL;
    private static final int NODE_SIMPLE_KEYWORD;
    private static final int NODE_COMPOSITE_KEYWORD;

    static {
        try {
            NODE_LITERAL = (int) Node.class.getField("LITERAL").get(null);
            NODE_SIMPLE_KEYWORD = (int) Node.class.getField("SIMPLE_KEYWORD").get(null);
            NODE_COMPOSITE_KEYWORD = (int) Node.class.getField("COMPOSITE_KEYWORD").get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read Node type constants", e);
        }
    }

    /* ----------------------------------------------------------------------
     * Minimal concrete Node implementations used in the tests.
     * ---------------------------------------------------------------------- */
    private static class TestLiteralNode extends Node {
        private final String literal;
        private Node next;

        TestLiteralNode(String literal) {
            this.literal = literal;
        }

        @Override
        public int getType() {
            return NODE_LITERAL;
        }

        @Override
        public Object getValue() {
            return literal;
        }

        @Override
        public Node getNext() {
            return next;
        }

        @Override
        public void setNext(Node next) {
            this.next = next;
        }
    }

    private static class TestSimpleKeywordNode extends SimpleKeywordNode {
        TestSimpleKeywordNode(String keyword) {
            super(NODE_SIMPLE_KEYWORD, keyword);
            setOptions(Collections.emptyList());
        }
    }

    private static class TestCompositeNode extends CompositeNode {
        TestCompositeNode(String keyword, Node child) {
            super(NODE_COMPOSITE_KEYWORD, keyword);
            setChildNode(child);
            setOptions(Collections.emptyList());
        }
    }

    /* ----------------------------------------------------------------------
     * Dummy DynamicConverter used for successful simple‑keyword compilation.
     * ---------------------------------------------------------------------- */
    public static class DummyDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "DUMMY";
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return false; }
    }

    /* ----------------------------------------------------------------------
     * Dummy CompositeConverter used for successful composite‑keyword compilation.
     * ---------------------------------------------------------------------- */
    public static class DummyCompositeConverter extends CompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // simple implementation that forwards the child conversion
            Converter<Object> child = getChildConverter();
            String childResult = (child != null) ? child.convert(event) : "null";
            return "COMPOSITE(" + childResult + ")";
        }

        @Override
        protected String transform(Object event, String in) {
            // identity transformation – not used by this test
            return in;
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return false; }
    }

    /* ----------------------------------------------------------------------
     * Helper to build a map of keyword → converter class name.
     * ---------------------------------------------------------------------- */
    private Map<String, String> buildConverterMap(String keyword, Class<?> clazz) {
        Map<String, String> map = new HashMap<>();
        map.put(keyword, clazz.getName());
        return map;
    }

    /* ----------------------------------------------------------------------
     * 1. Literal node compilation – the compiler should produce a single
     *    LiteralConverter containing the original literal.
     * ---------------------------------------------------------------------- */
    @Test
    public void compileLiteralNode_returnsLiteralConverter() {
        TestLiteralNode literalNode = new TestLiteralNode("hello");
        Compiler<Object> compiler = new Compiler<>(literalNode, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull("Head should not be null", head);
        assertTrue("Head must be a LiteralConverter", head instanceof LiteralConverter);
        assertEquals("Literal content must match", "hello", ((LiteralConverter<?>) head).convert(null));
        assertNull("There should be no next converter", head.getNext());
    }

    /* ----------------------------------------------------------------------
     * 2. Simple‑keyword node where a matching DynamicConverter is registered.
     *    The compiler must instantiate the converter and link it into the list.
     * ---------------------------------------------------------------------- */
    @Test
    public void compileSimpleKeyword_withRegisteredConverter_returnsDynamicConverter() {
        String keyword = "dummy";
        TestSimpleKeywordNode simpleNode = new TestSimpleKeywordNode(keyword);
        Map<String, String> map = buildConverterMap(keyword, DummyDynamicConverter.class);
        Compiler<Object> compiler = new Compiler<>(simpleNode, map);

        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof DummyDynamicConverter);
        assertEquals("DUMMY", head.convert(null));
        assertNull("Only one converter expected", head.getNext());
    }

    /* ----------------------------------------------------------------------
     * 3. Simple‑keyword node with no registered converter.
     *    The compiler must insert a LiteralConverter with a %PARSER_ERROR token.
     * ---------------------------------------------------------------------- */
    @Test
    public void compileSimpleKeyword_withoutRegisteredConverter_insertsErrorLiteral() {
        String keyword = "unknown";
        TestSimpleKeywordNode simpleNode = new TestSimpleKeywordNode(keyword);
        Compiler<Object> compiler = new Compiler<>(simpleNode, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        String expected = "%PARSER_ERROR[" + keyword + "]";
        assertEquals(expected, ((LiteralConverter<?>) head).convert(null));
        assertNull(head.getNext());
    }

    /* ----------------------------------------------------------------------
     * 4. Composite‑keyword node with a registered CompositeConverter and a
     *    child literal node. The resulting chain must be:
     *        CompositeConverter -> LiteralConverter
     * ---------------------------------------------------------------------- */
    @Test
    public void compileCompositeKeyword_withRegisteredConverter_andChildLiteral() {
        String compKeyword = "comp";
        TestLiteralNode childLiteral = new TestLiteralNode("child");
        TestCompositeNode compNode = new TestCompositeNode(compKeyword, childLiteral);

        Map<String, String> map = buildConverterMap(compKeyword, DummyCompositeConverter.class);
        Compiler<Object> compiler = new Compiler<>(compNode, map);

        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof DummyCompositeConverter);
        // verify that child converter is correctly linked
        Converter<Object> child = ((DummyCompositeConverter) head).getChildConverter();
        assertNotNull("Child converter must be set", child);
        assertTrue(child instanceof LiteralConverter);
        assertEquals("child", ((LiteralConverter<?>) child).convert(null));

        // ensure the overall conversion reflects the composite logic
        assertEquals("COMPOSITE(child)", head.convert(null));
        assertNull(head.getNext());
    }

    /* ----------------------------------------------------------------------
     * 5. Composite‑keyword node without a registered converter.
     *    The compiler must fallback to a %PARSER_ERROR literal.
     * ---------------------------------------------------------------------- */
    @Test
    public void compileCompositeKeyword_withoutRegisteredConverter_insertsErrorLiteral() {
        String compKeyword = "missingComp";
        TestLiteralNode childLiteral = new TestLiteralNode("ignored");
        TestCompositeNode compNode = new TestCompositeNode(compKeyword, childLiteral);

        Compiler<Object> compiler = new Compiler<>(compNode, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        String expected = "%PARSER_ERROR[" + compKeyword + "]";
        assertEquals(expected, ((LiteralConverter<?>) head).convert(null));
        // the child literal should be ignored – not part of the output chain
        assertNull(head.getNext());
    }

    /* ----------------------------------------------------------------------
     * 6. Multiple nodes (literal + simple keyword) – verify that addToList
     *    correctly links converters preserving order.
     * ---------------------------------------------------------------------- */
    @Test
    public void compileMultipleNodes_linksConvertersInCorrectOrder() {
        TestLiteralNode literalNode = new TestLiteralNode("first");
        TestSimpleKeywordNode simpleNode = new TestSimpleKeywordNode("dummy");
        literalNode.setNext(simpleNode); // chain: literal -> simple

        Map<String, String> map = buildConverterMap("dummy", DummyDynamicConverter.class);
        Compiler<Object> compiler = new Compiler<>(literalNode, map);

        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("first", ((LiteralConverter<?>) head).convert(null));

        Converter<Object> second = head.getNext();
        assertNotNull(second);
        assertTrue(second instanceof DummyDynamicConverter);
        assertEquals("DUMMY", second.convert(null));
        assertNull(second.getNext());
    }
}
