package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompilerTest {

    /**
     * Helper node that allows us to set type/value via constructor.
     */
    private static class TestNode extends Node {
        private final int type;
        private final Object value;

        public TestNode(int type, Object value) {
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
    }

    /**
     * Expose a public constructor for SimpleKeywordNode (its ctor is protected).
     */
    private static class PublicSimpleKeywordNode extends SimpleKeywordNode {
        public PublicSimpleKeywordNode(int type, Object value) {
            super(type, value);
        }
    }

    /**
     * Expose a public constructor for CompositeNode (its ctor is protected).
     */
    private static class PublicCompositeNode extends CompositeNode {
        public PublicCompositeNode(int type, Object value) {
            super(type, value);
        }
    }

    /**
     * A trivial DynamicConverter used for testing successful instantiation.
     */
    public static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dyn";
        }

        @Override
        public void start() {}

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() { return true; }
    }

    /**
     * A trivial CompositeConverter used for testing successful instantiation.
     */
    public static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // simply prepend "comp:" to the child conversion result
            return "comp:" + in;
        }

        @Override
        public String convert(Object event) {
            // invoke child converter if present
            Converter<Object> child = getChildConverter();
            String childStr = (child != null) ? child.convert(event) : "";
            return transform(event, childStr);
        }

        @Override
        public void start() {}

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() { return true; }
    }

    /**
     * Utility to retrieve the head of the compiled chain via reflection.
     */
    private static <E> Converter<E> getHead(Compiler<E> compiler) throws Exception {
        java.lang.reflect.Field f = Compiler.class.getDeclaredField("head");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Converter<E> head = (Converter<E>) f.get(compiler);
        return head;
    }

    /** --------------------------------------------------------------------
     *  1. Test compile() with a single literal node.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCompileSingleLiteral() throws Exception {
        Node literal = new TestNode(Node.LITERAL, "hello");
        Compiler<Object> compiler = new Compiler<>(literal, Collections.emptyMap());

        Converter<Object> result = compiler.compile();
        assertNotNull(result);
        assertTrue(result instanceof LiteralConverter);
        assertEquals("hello", result.convert(null));
    }

    /** --------------------------------------------------------------------
     *  2. Test compile() with a simple keyword that resolves to a DynamicConverter.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCompileSimpleKeywordSuccess() throws Exception {
        // map keyword "dyn" to our TestDynamicConverter class name
        Map<String, String> map = new HashMap<>();
        map.put("dyn", TestDynamicConverter.class.getName());

        SimpleKeywordNode skn = new PublicSimpleKeywordNode(Node.SIMPLE_KEYWORD, "dyn");
        Compiler<Object> compiler = new Compiler<>(skn, map);

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof TestDynamicConverter);
        assertEquals("dyn", head.convert(null));
    }

    /** --------------------------------------------------------------------
     *  3. Test compile() with a simple keyword that is unknown – should produce a
     *     LiteralConverter containing the parser‑error marker.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCompileSimpleKeywordUnknown() throws Exception {
        Map<String, String> map = Collections.emptyMap(); // no entry for "unknown"

        SimpleKeywordNode skn = new PublicSimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown");
        Compiler<Object> compiler = new Compiler<>(skn, map);

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[unknown]", head.convert(null));
    }

    /** --------------------------------------------------------------------
     *  4. Test compile() with a composite keyword that resolves correctly.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCompileCompositeKeywordSuccess() throws Exception {
        // Register both composite and child converters
        Map<String, String> map = new HashMap<>();
        map.put("comp", TestCompositeConverter.class.getName());
        map.put("child", TestDynamicConverter.class.getName());

        // child node – simple keyword "child"
        SimpleKeywordNode childNode = new PublicSimpleKeywordNode(Node.SIMPLE_KEYWORD, "child");

        // composite node – keyword "comp" with the child node attached
        PublicCompositeNode compNode = new PublicCompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        compNode.setChildNode(childNode);

        Compiler<Object> compiler = new Compiler<>(compNode, map);
        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof TestCompositeConverter);

        // The composite should invoke the child converter (TestDynamicConverter) and
        // prepend "comp:" to its result.
        assertEquals("comp:dyn", head.convert(null));
    }

    /** --------------------------------------------------------------------
     *  5. Test compile() with a composite keyword whose class cannot be instantiated.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCompileCompositeKeywordInstantiationFailure() throws Exception {
        // Register an invalid class name for the composite keyword
        Map<String, String> map = new HashMap<>();
        map.put("badComp", "non.existing.ClassName");

        // child node – simple keyword (won't be reached because parent fails)
        SimpleKeywordNode childNode = new PublicSimpleKeywordNode(Node.SIMPLE_KEYWORD, "any");
        PublicCompositeNode compNode = new PublicCompositeNode(Node.COMPOSITE_KEYWORD, "badComp");
        compNode.setChildNode(childNode);

        Compiler<Object> compiler = new Compiler<>(compNode, map);
        Converter<Object> head = compiler.compile();

        // When composite creation fails, a literal error converter should be inserted.
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[badComp]", head.convert(null));
    }

    /** --------------------------------------------------------------------
     *  6. Directly test createConverter() – successful path.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateConverterSuccess() {
        Map<String, String> map = new HashMap<>();
        map.put("dyn", TestDynamicConverter.class.getName());

        SimpleKeywordNode skn = new PublicSimpleKeywordNode(Node.SIMPLE_KEYWORD, "dyn");
        Compiler<Object> compiler = new Compiler<>(null, map);

        DynamicConverter<Object> dc = compiler.createConverter(skn);
        assertNotNull(dc);
        assertTrue(dc instanceof TestDynamicConverter);
    }

    /** --------------------------------------------------------------------
     *  7. Directly test createConverter() – keyword not registered.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateConverterKeywordMissing() {
        Map<String, String> map = Collections.emptyMap();

        SimpleKeywordNode skn = new PublicSimpleKeywordNode(Node.SIMPLE_KEYWORD, "missing");
        Compiler<Object> compiler = new Compiler<>(null, map);

        DynamicConverter<Object> dc = compiler.createConverter(skn);
        assertNull(dc);
    }

    /** --------------------------------------------------------------------
     *  8. Directly test createCompositeConverter() – successful path.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateCompositeConverterSuccess() {
        Map<String, String> map = new HashMap<>();
        map.put("comp", TestCompositeConverter.class.getName());

        CompositeNode cn = new PublicCompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        Compiler<Object> compiler = new Compiler<>(null, map);

        CompositeConverter<Object> cc = compiler.createCompositeConverter(cn);
        assertNotNull(cc);
        assertTrue(cc instanceof TestCompositeConverter);
    }

    /** --------------------------------------------------------------------
     *  9. Directly test createCompositeConverter() – class not found.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateCompositeConverterClassNotFound() {
        Map<String, String> map = new HashMap<>();
        map.put("bad", "non.existing.Composite");

        CompositeNode cn = new PublicCompositeNode(Node.COMPOSITE_KEYWORD, "bad");
        Compiler<Object> compiler = new Compiler<>(null, map);

        CompositeConverter<Object> cc = compiler.createCompositeConverter(cn);
        assertNull(cc);
    }

    /** --------------------------------------------------------------------
     *  10. Verify that addToList correctly builds a linked list of converters.
     *       (We invoke compile() with two literal nodes and inspect the chain.)
     *  -------------------------------------------------------------------- */
    @Test
    public void testAddToListBuildsChain() throws Exception {
        Node n1 = new TestNode(Node.LITERAL, "first");
        Node n2 = new TestNode(Node.LITERAL, "second");
        n1.setNext(n2); // chain two literals

        Compiler<Object> compiler = new Compiler<>(n1, Collections.emptyMap());
        compiler.compile();

        Converter<Object> head = getHead(compiler);
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("first", head.convert(null));

        Converter<Object> second = head.getNext();
        assertNotNull(second);
        assertTrue(second instanceof LiteralConverter);
        assertEquals("second", second.convert(null));
        assertNull(second.getNext());
    }
}
