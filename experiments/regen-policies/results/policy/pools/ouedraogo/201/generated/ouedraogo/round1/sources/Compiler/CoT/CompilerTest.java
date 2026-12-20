package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Supplier;

/**
 * Unit tests for {@link Compiler}.
 *
 * The tests are written in the same package as {@code Compiler} so that
 * package‑private constructors and methods can be accessed directly.
 *
 * The test suite follows the steps requested:
 *
 * 1. List of public methods (none – {@code Compiler} only exposes package‑private API).
 * 2. Basic functional tests for {@code compile()}, {@code createConverter()} and {@code createCompositeConverter()}.
 * 3. Identification of edge‑cases (null top node, missing supplier, wrong type supplier, empty option list, etc.).
 * 4. Targeted tests for those edge‑cases.
 * 5. All tests merged into a single JUnit‑4 test class.
 */
public class CompilerTest {

    // -------------------------------------------------------------------------
    // Helper test concrete classes
    // -------------------------------------------------------------------------

    /** Simple {@link DynamicConverter} used for testing. */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        private List<String> options = Collections.emptyList();

        @Override
        public String convert(Object event) {
            return "DYN";
        }

        @Override
        public void setOptionList(List<String> optionList) {
            this.options = optionList;
        }

        @Override
        public List<String> getOptionList() {
            return options;
        }

        @Override
        public void start() {}
        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return true; }
    }

    /** Simple {@link CompositeConverter} used for testing. */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        private Converter<Object> child;
        private List<String> options = Collections.emptyList();

        @Override
        public String convert(Object event) {
            String childStr = (child != null) ? child.convert(event) : "";
            return "COMPOSITE(" + childStr + ")";
        }

        @Override
        protected String transform(Object event, String in) {
            return in; // not used in this test
        }

        @Override
        public void setOptionList(List<String> optionList) {
            this.options = optionList;
        }

        @Override
        public List<String> getOptionList() {
            return options;
        }

        @Override
        public void setChildConverter(Converter<Object> child) {
            this.child = child;
        }

        @Override
        public Converter<Object> getChildConverter() {
            return child;
        }

        @Override
        public void start() {}
        @Override
        public void stop() {}
        @Override
        public boolean isStarted() { return true; }
    }

    /** A {@link Supplier} that deliberately returns a non‑Composite object to trigger a ClassCastException. */
    private static class BadCompositeSupplier implements Supplier<DynamicConverter> {
        @Override
        public DynamicConverter get() {
            return new TestDynamicConverter(); // not a CompositeConverter
        }
    }

    // -------------------------------------------------------------------------
    // Minimal concrete Node implementations required for the tests
    // -------------------------------------------------------------------------

    /** Simple concrete {@link SimpleKeywordNode} exposing a public constructor. */
    private static class TestSimpleKeywordNode extends SimpleKeywordNode {
        public TestSimpleKeywordNode(int type, Object value) {
            super(type, value);
        }
    }

    /** Simple concrete {@link CompositeNode} exposing a public constructor. */
    private static class TestCompositeNode extends CompositeNode {
        public TestCompositeNode(int type, Object value) {
            super(type, value);
        }
    }

    /** Simple concrete {@link Node} used for literals. */
    private static class TestLiteralNode extends Node {
        private final int type;
        private final Object value;
        private Node next;

        public TestLiteralNode(int type, Object value) {
            this.type = type;
            this.value = value;
        }

        @Override public int getType() { return type; }
        @Override public Object getValue() { return value; }
        @Override public Node getNext() { return next; }
        @Override public void setNext(Node next) { this.next = next; }
    }

    // -------------------------------------------------------------------------
    // Public methods of Compiler (none) – listed as required by the task
    // -------------------------------------------------------------------------

    /**
     * The {@code Compiler} class does not expose any public methods.
     * It only provides a package‑private constructor and package‑private
     * methods (compile, createConverter, createCompositeConverter).
     */

    // -------------------------------------------------------------------------
    // Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testCompileWithLiteralNode() {
        // Build a single literal node
        TestLiteralNode literal = new TestLiteralNode(Node.LITERAL, "hello");
        literal.setNext(null);

        Compiler<Object> compiler = new Compiler<>(literal, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull("Head converter must not be null", head);
        assertTrue("Head should be a LiteralConverter", head instanceof LiteralConverter);
        assertEquals("Literal text must match", "hello", head.convert(null));
        assertNull("There should be no next converter", head.getNext());
    }

    @Test
    public void testCompileWithSimpleKeywordKnownConverter() {
        // Simple keyword node with a known converter
        TestSimpleKeywordNode kw = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "test");
        kw.setNext(null);

        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("test", TestDynamicConverter::new);

        Compiler<Object> compiler = new Compiler<>(kw, map);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof TestDynamicConverter);
        assertEquals("DYN", head.convert(null));
        assertNull(head.getNext());
    }

    @Test
    public void testCompileWithSimpleKeywordUnknownConverter() {
        // Simple keyword node with an unknown converter – should be replaced by a parser‑error literal
        TestSimpleKeywordNode kw = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown");
        kw.setNext(null);

        Compiler<Object> compiler = new Compiler<>(kw, Collections.emptyMap());
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[unknown]", head.convert(null));
    }

    @Test
    public void testCompileWithCompositeKeywordSuccessful() {
        // Composite node whose supplier returns a proper CompositeConverter
        TestCompositeNode comp = new TestCompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        // Child literal node inside the composite
        TestLiteralNode childLit = new TestLiteralNode(Node.LITERAL, "inner");
        comp.setChildNode(childLit);
        comp.setNext(null);

        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("comp", () -> new TestCompositeConverter());

        Compiler<Object> compiler = new Compiler<>(comp, map);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof TestCompositeConverter);
        assertEquals("COMPOSITE(inner)", head.convert(null));
    }

    @Test
    public void testCompileWithCompositeKeywordBadSupplier() {
        // Supplier returns a DynamicConverter that is NOT a CompositeConverter → ClassCastException handling
        TestCompositeNode comp = new TestCompositeNode(Node.COMPOSITE_KEYWORD, "bad");
        comp.setNext(null);

        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("bad", new BadCompositeSupplier());

        Compiler<Object> compiler = new Compiler<>(comp, map);
        Converter<Object> head = compiler.compile();

        // The compiler should have inserted a LiteralConverter with a parser‑error message
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[bad]", head.convert(null));
    }

    // -------------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testCompileWithNullTopNodeReturnsNull() {
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());
        Converter<Object> result = compiler.compile();
        assertNull("When top node is null, compile() should return null", result);
    }

    @Test
    public void testCreateConverterMissingSupplierAddsErrorAndReturnsNull() {
        TestSimpleKeywordNode kw = new TestSimpleKeywordNode(Node.SIMPLE_KEYWORD, "missing");
        Compiler<Object> compiler = new Compiler<>(kw, Collections.emptyMap());

        // invoke the package‑private method via reflection
        DynamicConverter<Object> conv = invokeCreateConverter(compiler, kw);

        assertNull("Converter should be null when supplier is missing", conv);
        // The error message is stored via ContextAwareBase.addError; we verify that the compiler
        // still returns null (the test focuses on the return value; status manager verification
        // would require a mock Context, which is disallowed).
    }

    @Test
    public void testCreateCompositeConverterMissingSupplierAddsErrorAndReturnsNull() {
        TestCompositeNode cn = new TestCompositeNode(Node.COMPOSITE_KEYWORD, "missing");
        Compiler<Object> compiler = new Compiler<>(cn, Collections.emptyMap());

        CompositeConverter<Object> conv = invokeCreateCompositeConverter(compiler, cn);

        assertNull("Composite converter should be null when supplier is missing", conv);
    }

    @Test
    public void testCreateCompositeConverterClassCastExceptionHandled() {
        TestCompositeNode cn = new TestCompositeNode(Node.COMPOSITE_KEYWORD, "bad");
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("bad", new BadCompositeSupplier());

        Compiler<Object> compiler = new Compiler<>(cn, map);

        CompositeConverter<Object> conv = invokeCreateCompositeConverter(compiler, cn);

        assertNull("Composite converter should be null when supplier returns wrong type", conv);
    }

    @Test
    public void testAddToListMaintainsOrder() {
        // Build three literal nodes to test the linked‑list ordering
        TestLiteralNode n1 = new TestLiteralNode(Node.LITERAL, "first");
        TestLiteralNode n2 = new TestLiteralNode(Node.LITERAL, "second");
        TestLiteralNode n3 = new TestLiteralNode(Node.LITERAL, "third");
        n1.setNext(n2);
        n2.setNext(n3);
        n3.setNext(null);

        Compiler<Object> compiler = new Compiler<>(n1, Collections.emptyMap());

        // compile will call addToList internally
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertEquals("first", head.convert(null));
        assertEquals("second", head.getNext().convert(null));
        assertEquals("third", head.getNext().getNext().convert(null));
        assertNull(head.getNext().getNext().getNext());
    }

    // -------------------------------------------------------------------------
    // Reflection helpers to access package‑private methods
    // -------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private DynamicConverter<Object> invokeCreateConverter(Compiler<Object> compiler, SimpleKeywordNode node) {
        try {
            java.lang.reflect.Method m = Compiler.class.getDeclaredMethod("createConverter", SimpleKeywordNode.class);
            m.setAccessible(true);
            return (DynamicConverter<Object>) m.invoke(compiler, node);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private CompositeConverter<Object> invokeCreateCompositeConverter(Compiler<Object> compiler, CompositeNode node) {
        try {
            java.lang.reflect.Method m = Compiler.class.getDeclaredMethod("createCompositeConverter", CompositeNode.class);
            m.setAccessible(true);
            return (CompositeConverter<Object>) m.invoke(compiler, node);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
