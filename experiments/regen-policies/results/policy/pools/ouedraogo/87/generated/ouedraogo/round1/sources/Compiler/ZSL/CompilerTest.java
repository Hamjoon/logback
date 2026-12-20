package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CompilerTest {

    /** --------------------------------------------------------------------
     *  Helper concrete Node implementations used only by the tests.
     * -------------------------------------------------------------------- */
    private static class TestLiteralNode extends Node {
        private final String literal;

        TestLiteralNode(String literal) {
            this.literal = literal;
        }

        @Override
        public int getType() {
            return Node.LITERAL;
        }

        @Override
        public Object getValue() {
            return literal;
        }
    }

    /** Simple subclass exposing the protected constructor of SimpleKeywordNode. */
    private static class TestSimpleKeywordNode extends SimpleKeywordNode {
        TestSimpleKeywordNode(String keyword) {
            super(Node.SIMPLE_KEYWORD, keyword);
        }
    }

    /** Simple subclass exposing the protected constructor of CompositeNode. */
    private static class TestCompositeNode extends CompositeNode {
        TestCompositeNode(String keyword) {
            super(Node.COMPOSITE_KEYWORD, keyword);
        }
    }

    /** --------------------------------------------------------------------
     *  Dummy converters used by the tests – they are instantiated via
     *  OptionHelper.instantiateByClassName using their fully‑qualified names.
     * -------------------------------------------------------------------- */
    public static class DummyDynamicConverter<E> extends DynamicConverter<E> {
        @Override
        public String convert(E event) {
            return "DYNAMIC";
        }

        @Override
        public void start() {}

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    public static class DummyCompositeConverter<E> extends CompositeConverter<E> {
        @Override
        protected String transform(E event, String in) {
            return "COMPOSITE(" + in + ")";
        }

        @Override
        public String convert(E event) {
            String child = "";
            if (getChildConverter() != null) {
                child = getChildConverter().convert(event);
            }
            return transform(event, child);
        }

        @Override
        public void start() {}

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /** --------------------------------------------------------------------
     *  1. Literal node – the simplest case.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileLiteralNode() {
        Node literal = new TestLiteralNode("hello");
        Compiler<String> compiler = new Compiler<>(literal, Collections.emptyMap());

        Converter<String> head = compiler.compile();

        assertNotNull("head must not be null", head);
        assertTrue("head must be a LiteralConverter", head instanceof LiteralConverter);
        assertEquals("literal value must be preserved", "hello", head.convert("ignored"));
        assertNull("there must be only one element in the list", head.getNext());
    }

    /** --------------------------------------------------------------------
     *  2. Simple keyword node – successful conversion.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileSimpleKeywordNode_Valid() {
        Map<String, String> map = new HashMap<>();
        map.put("kw", DummyDynamicConverter.class.getName());

        SimpleKeywordNode skn = new TestSimpleKeywordNode("kw");
        Compiler<String> compiler = new Compiler<>(skn, map);

        Converter<String> head = compiler.compile();

        assertNotNull(head);
        assertTrue("should be a DummyDynamicConverter", head instanceof DummyDynamicConverter);
        assertEquals("DYNAMIC", head.convert("any"));
        assertNull(head.getNext());
    }

    /** --------------------------------------------------------------------
     *  3. Simple keyword node – unknown keyword => parser error literal.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileSimpleKeywordNode_Invalid() {
        SimpleKeywordNode skn = new TestSimpleKeywordNode("unknown");
        Compiler<String> compiler = new Compiler<>(skn, Collections.emptyMap());

        Converter<String> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[unknown]", head.convert("ignored"));
    }

    /** --------------------------------------------------------------------
     *  4. Composite keyword with a child node – both converters are created.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileCompositeKeywordNode_WithChild() {
        Map<String, String> map = new HashMap<>();
        map.put("comp", DummyCompositeConverter.class.getName());
        map.put("kw", DummyDynamicConverter.class.getName());

        // child simple keyword
        SimpleKeywordNode child = new TestSimpleKeywordNode("kw");

        // composite node that wraps the child
        CompositeNode comp = new TestCompositeNode("comp");
        comp.setChildNode(child);

        Compiler<String> compiler = new Compiler<>(comp, map);
        Converter<String> head = compiler.compile();

        assertNotNull(head);
        assertTrue("head must be a CompositeConverter", head instanceof DummyCompositeConverter);
        DummyCompositeConverter<String> compConv = (DummyCompositeConverter<String>) head;
        Converter<String> childConv = compConv.getChildConverter();

        assertNotNull("child converter must be set", childConv);
        assertTrue(childConv instanceof DummyDynamicConverter);
        // The whole conversion should combine both converters
        assertEquals("COMPOSITE(DYNAMIC)", compConv.convert("event"));
    }

    /** --------------------------------------------------------------------
     *  5. Composite keyword without a registered class – parser error literal.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileCompositeKeywordNode_Invalid() {
        CompositeNode comp = new TestCompositeNode("missing");
        Compiler<String> compiler = new Compiler<>(comp, Collections.emptyMap());

        Converter<String> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[missing]", head.convert("ignored"));
    }

    /** --------------------------------------------------------------------
     *  6. Direct testing of createConverter (success and failure paths).
     * -------------------------------------------------------------------- */
    @Test
    public void testCreateConverter() {
        Map<String, String> map = new HashMap<>();
        map.put("kw", DummyDynamicConverter.class.getName());

        Compiler<String> compiler = new Compiler<>(null, map);
        SimpleKeywordNode kn = new TestSimpleKeywordNode("kw");
        DynamicConverter<String> conv = compiler.createConverter(kn);
        assertNotNull(conv);
        assertTrue(conv instanceof DummyDynamicConverter);

        // failure – unknown keyword
        SimpleKeywordNode unknown = new TestSimpleKeywordNode("unknown");
        DynamicConverter<String> conv2 = compiler.createConverter(unknown);
        assertNull(conv2);
    }

    /** --------------------------------------------------------------------
     *  7. Direct testing of createCompositeConverter (success and failure).
     * -------------------------------------------------------------------- */
    @Test
    public void testCreateCompositeConverter() {
        Map<String, String> map = new HashMap<>();
        map.put("comp", DummyCompositeConverter.class.getName());

        Compiler<String> compiler = new Compiler<>(null, map);
        CompositeNode cn = new TestCompositeNode("comp");
        CompositeConverter<String> conv = compiler.createCompositeConverter(cn);
        assertNotNull(conv);
        assertTrue(conv instanceof DummyCompositeConverter);

        // failure – unknown keyword
        CompositeNode unknown = new TestCompositeNode("missing");
        CompositeConverter<String> conv2 = compiler.createCompositeConverter(unknown);
        assertNull(conv2);
    }
}
