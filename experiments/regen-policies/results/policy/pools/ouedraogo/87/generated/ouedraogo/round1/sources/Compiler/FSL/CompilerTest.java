package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class CompilerTest {

    /* --------------------------------------------------------------------- */
    /* Helper node implementations                                            */
    /* --------------------------------------------------------------------- */

    /** Simple concrete implementation of {@link Node} used only for testing. */
    private static class TestNode extends Node {
        private final int type;
        private final Object value;
        private Node next;

        TestNode(int type, Object value) {
            this.type = type;
            this.value = value;
        }

        @Override
        public int getType() {
            return type;
        }

        @Override
        public Object getValue() {
            return value;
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

    /** Exposes a public constructor for {@link SimpleKeywordNode}. */
    private static class TestSimpleKeywordNode extends SimpleKeywordNode {
        public TestSimpleKeywordNode(int type, Object value) {
            super(type, value);
        }
    }

    /** Exposes a public constructor for {@link CompositeNode}. */
    private static class TestCompositeNode extends CompositeNode {
        public TestCompositeNode(int type, Object value) {
            super(type, value);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Dummy converter implementations                                        */
    /* --------------------------------------------------------------------- */

    /** A trivial {@link DynamicConverter} that always returns the constant string. */
    public static class MyDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dynamic";
        }

        // LifeCycle methods – not needed for the test but must be present.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** A trivial {@link CompositeConverter} that prefixes the child output. */
    public static class MyCompositeConverter extends CompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            Converter<Object> child = getChildConverter();
            String childStr = (child != null) ? child.convert(event) : "null";
            return "composite:" + childStr;
        }

        @Override
        protected String transform(Object event, String in) {
            // Not used in this test – simply return the input.
            return in;
        }

        // LifeCycle methods – not needed for the test but must be present.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLiteralNodeCompilation() {
        // Build a single literal node.
        TestNode literal = new TestNode(Node.LITERAL, "hello world");
        literal.setNext(null);

        Compiler<Object> compiler = new Compiler<>(literal, Collections.emptyMap());
        compiler.setContext(null); // context is not required for literals
        Converter<Object> head = compiler.compile();

        assertNotNull("Head converter must not be null", head);
        assertTrue("Head must be a LiteralConverter", head instanceof LiteralConverter);
        assertEquals("hello world", head.convert(null));
        assertNull("There must be no next converter", head.getNext());
    }

    @Test
    public void testSimpleKeywordNodeWithValidConverter() {
        // Register a valid DynamicConverter implementation.
        Map<String, String> map = new HashMap<>();
        map.put("kw", MyDynamicConverter.class.getName());

        // Simple keyword node.
        TestSimpleKeywordNode skn = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "kw");
        skn.setNext(null);

        Compiler<Object> compiler = new Compiler<>(skn, map);
        compiler.setContext(null);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof MyDynamicConverter);
        assertEquals("dynamic", head.convert(null));
        assertNull(head.getNext());
    }

    @Test
    public void testSimpleKeywordNodeWithMissingConverter() {
        // Empty map → keyword not registered.
        Map<String, String> map = Collections.emptyMap();

        TestSimpleKeywordNode skn = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown");
        skn.setNext(null);

        Compiler<Object> compiler = new Compiler<>(skn, map);
        compiler.setContext(null);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[unknown]", head.convert(null));
        assertNull(head.getNext());
    }

    @Test
    public void testSimpleKeywordNodeWithUninstantiableClass() {
        // Map contains a class name that does not exist → OptionHelper throws.
        Map<String, String> map = new HashMap<>();
        map.put("bad", "non.existent.ClassName");

        TestSimpleKeywordNode skn = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "bad");
        skn.setNext(null);

        Compiler<Object> compiler = new Compiler<>(skn, map);
        compiler.setContext(null);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        // Because instantiation failed, the compiler falls back to the error literal.
        assertEquals("%PARSER_ERROR[bad]", head.convert(null));
    }

    @Test
    public void testCompositeNodeWithValidConverter() {
        // Register a valid CompositeConverter implementation.
        Map<String, String> map = new HashMap<>();
        map.put("comp", MyCompositeConverter.class.getName());

        // Child literal node for the composite.
        TestNode childLiteral = new TestNode(Node.LITERAL, "inner");
        childLiteral.setNext(null);

        // Composite node that wraps the child literal.
        TestCompositeNode compNode = new TestCompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        compNode.setChildNode(childLiteral);
        compNode.setNext(null);

        Compiler<Object> compiler = new Compiler<>(compNode, map);
        compiler.setContext(null);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof MyCompositeConverter);
        // Verify that the child converter has been attached.
        MyCompositeConverter composite = (MyCompositeConverter) head;
        Converter<Object> child = composite.getChildConverter();
        assertNotNull("Composite should have a child converter", child);
        assertTrue(child instanceof LiteralConverter);
        assertEquals("inner", child.convert(null));

        // The composite's convert method should prepend "composite:".
        assertEquals("composite:inner", composite.convert(null));
    }

    @Test
    public void testCompositeNodeWithMissingConverter() {
        // No mapping for the composite keyword.
        Map<String, String> map = Collections.emptyMap();

        // Child literal node.
        TestNode childLiteral = new TestNode(Node.LITERAL, "inner");
        childLiteral.setNext(null);

        // Composite node with keyword "missing".
        TestCompositeNode compNode = new TestCompositeNode(Node.COMPOSITE_KEYWORD, "missing");
        compNode.setChildNode(childLiteral);
        compNode.setNext(null);

        Compiler<Object> compiler = new Compiler<>(compNode, map);
        compiler.setContext(null);
        Converter<Object> head = compiler.compile();

        // Expected: a literal error node.
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[missing]", head.convert(null));
        assertNull(head.getNext());
    }

    @Test
    public void testMultipleNodesSequence() {
        // Build a chain: Literal -> SimpleKeyword (valid) -> SimpleKeyword (invalid) -> Composite (valid)
        Map<String, String> map = new HashMap<>();
        map.put("dyn", MyDynamicConverter.class.getName());
        map.put("comp", MyCompositeConverter.class.getName());

        TestNode literal = new TestNode(Node.LITERAL, "start");
        TestSimpleKeywordNode dynNode = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "dyn");
        TestSimpleKeywordNode badNode = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "bad");
        TestNode innerLiteral = new TestNode(Node.LITERAL, "inner");
        TestCompositeNode compNode = new TestCompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        compNode.setChildNode(innerLiteral);

        // Link the nodes.
        literal.setNext(dynNode);
        dynNode.setNext(badNode);
        badNode.setNext(compNode);
        compNode.setNext(null);

        Compiler<Object> compiler = new Compiler<>(literal, map);
        compiler.setContext(null);
        Converter<Object> head = compiler.compile();

        // Verify the sequence.
        assertTrue(head instanceof LiteralConverter);
        assertEquals("start", head.convert(null));

        Converter<Object> second = head.getNext();
        assertTrue(second instanceof MyDynamicConverter);
        assertEquals("dynamic", second.convert(null));

        Converter<Object> third = second.getNext();
        assertTrue(third instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[bad]", third.convert(null));

        Converter<Object> fourth = third.getNext();
        assertTrue(fourth instanceof MyCompositeConverter);
        MyCompositeConverter composite = (MyCompositeConverter) fourth;
        assertEquals("composite:inner", composite.convert(null));
        assertNull(fourth.getNext());
    }
}
