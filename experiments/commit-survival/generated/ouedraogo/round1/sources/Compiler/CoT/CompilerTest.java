package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link Compiler}.
 *
 * The test class follows the requested steps:
 *
 * 1. **Public methods extracted from {@link Compiler}**
 *
 *    ```text
 *    public Compiler<E>(Node top, Map<String,String> converterMap)
 *    public Converter<E> compile()
 *    public DynamicConverter<E> createConverter(SimpleKeywordNode kn)
 *    public CompositeConverter<E> createCompositeConverter(CompositeNode cn)
 *    ```
 *
 * 2. **Basic tests** for each public method.
 * 3. **Edge‑case & exception tests** (unknown keywords, wrong class types, composite handling, etc.).
 * 4. All tests are merged into a single JUnit‑4 test file.
 *
 * No external mocking frameworks are used – only concrete classes that can be instantiated
 * in the same package (protected constructors are accessible because the test resides in the
 * same package). Helper classes defined inside the test file are used to act as concrete
 * {@link DynamicConverter} and {@link CompositeConverter} implementations that can be loaded
 * via {@link OptionHelper#instantiateByClassName(String, Class, Context)}.
 */
public class CompilerTest {

    /* ----------------------------------------------------------------------
     * Helper concrete converter classes used by the tests.
     * ---------------------------------------------------------------------- */

    /**
     * Simple {@link DynamicConverter} that just returns the first option (or a
     * constant string when no option is supplied).  It is deliberately tiny
     * – only the abstract {@code convert} method is required.
     */
    public static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // Return the first option if present, otherwise a constant.
            String opt = getFirstOption();
            return (opt != null) ? opt : "DYNAMIC";
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return true; }
    }

    /**
     * Simple {@link CompositeConverter} that delegates to its child converter
     * and prefixes the result with the literal string “COMPOSITE:”.
     */
    public static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // Transform method does the actual work – we simply delegate.
            String childResult = "";
            if (getChildConverter() != null) {
                childResult = getChildConverter().convert(event);
            }
            return transform(event, childResult);
        }

        @Override
        protected String transform(Object event, String in) {
            return "COMPOSITE:" + in;
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return true; }
    }

    /* ----------------------------------------------------------------------
     * Minimal concrete Node implementation needed for building parser trees.
     * ---------------------------------------------------------------------- */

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

    /* ----------------------------------------------------------------------
     * 1. BASIC FUNCTIONALITY TESTS
     * ---------------------------------------------------------------------- */

    @Test
    public void testCompile_withOnlyLiteralNode_returnsLiteralConverter() {
        // Build a single literal node: %literal%
        TestNode literalNode = new TestNode(Node.LITERAL, "HelloWorld");

        Compiler<Object> compiler = new Compiler<>(literalNode,
                Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull("Head converter must not be null", head);
        assertTrue("Head must be a LiteralConverter",
                head instanceof LiteralConverter);
        assertEquals("Literal value must be preserved",
                "HelloWorld", ((LiteralConverter<Object>) head).convert(null));
        assertNull("There should be no next converter", head.getNext());
    }

    @Test
    public void testCreateConverter_knownKeyword_returnsInstance() {
        // Map the keyword "dyn" to our test dynamic converter class.
        Map<String, String> map = new HashMap<>();
        map.put("dyn", TestDynamicConverter.class.getName());

        SimpleKeywordNode kn = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "dyn");
        kn.setOptions(Arrays.asList("optValue"));

        Compiler<Object> compiler = new Compiler<>(null, map);
        DynamicConverter<Object> dc = compiler.createConverter(kn);

        assertNotNull("Dynamic converter should be created", dc);
        assertTrue("Returned instance must be of type TestDynamicConverter",
                dc instanceof TestDynamicConverter);
        // Verify that the option list was transferred.
        assertEquals("Option list must contain the supplied option",
                "optValue", dc.getFirstOption());
    }

    @Test
    public void testCreateCompositeConverter_knownKeyword_returnsInstance() {
        Map<String, String> map = new HashMap<>();
        map.put("comp", TestCompositeConverter.class.getName());

        CompositeNode cn = new CompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        // No child node is needed for this unit test of the factory method.

        Compiler<Object> compiler = new Compiler<>(null, map);
        CompositeConverter<Object> cc = compiler.createCompositeConverter(cn);

        assertNotNull("Composite converter should be created", cc);
        assertTrue("Returned instance must be of type TestCompositeConverter",
                cc instanceof TestCompositeConverter);
    }

    /* ----------------------------------------------------------------------
     * 2. EDGE‑CASE & EXCEPTION TESTS
     * ---------------------------------------------------------------------- */

    @Test
    public void testCompile_unknownSimpleKeyword_resultsInParserErrorLiteral() {
        // Keyword not present in the map.
        SimpleKeywordNode unknownKn = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown");

        // Build node chain: single unknown simple keyword.
        TestNode unknownNode = new TestNode(Node.SIMPLE_KEYWORD, "unknown") {
            {
                // The underlying node type is a SimpleKeywordNode; however,
                // Compiler only inspects the type field, so this suffices.
            }
        };
        // We need the compiler to treat the node as a SimpleKeywordNode, thus we
        // replace the node with the actual SimpleKeywordNode instance.
        // Because SimpleKeywordNode extends FormattingNode -> Node, we can cast.
        Node start = unknownKn; // SimpleKeywordNode is a Node.

        Compiler<Object> compiler = new Compiler<>(start, Collections.emptyMap());

        Converter<Object> head = compiler.compile();

        assertNotNull("Head must not be null even for unknown keyword", head);
        assertTrue("Head must be a LiteralConverter containing parser error",
                head instanceof LiteralConverter);
        String expectedLiteral = "%PARSER_ERROR[unknown]";
        assertEquals("Parser error literal must be inserted",
                expectedLiteral, ((LiteralConverter<Object>) head).convert(null));
    }

    @Test
    public void testCreateConverter_unknownKeyword_returnsNull() {
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());

        SimpleKeywordNode kn = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "noSuchKeyword");
        DynamicConverter<Object> dc = compiler.createConverter(kn);

        assertNull("createConverter should return null when keyword is not registered", dc);
    }

    @Test
    public void testCreateConverter_classDoesNotImplementDynamicConverter_returnsNull() {
        // Register a class that does NOT extend DynamicConverter (java.lang.String).
        Map<String, String> map = new HashMap<>();
        map.put("bad", String.class.getName());

        Compiler<Object> compiler = new Compiler<>(null, map);
        SimpleKeywordNode kn = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "bad");

        DynamicConverter<Object> dc = compiler.createConverter(kn);

        assertNull("createConverter should return null when the class cannot be cast to DynamicConverter", dc);
    }

    @Test
    public void testCreateCompositeConverter_classDoesNotImplementCompositeConverter_returnsNull() {
        // Register a class that does NOT extend CompositeConverter (java.util.ArrayList).
        Map<String, String> map = new HashMap<>();
        map.put("badComp", ArrayList.class.getName());

        Compiler<Object> compiler = new Compiler<>(null, map);
        CompositeNode cn = new CompositeNode(Node.COMPOSITE_KEYWORD, "badComp");

        CompositeConverter<Object> cc = compiler.createCompositeConverter(cn);

        assertNull("createCompositeConverter should return null when class is not a CompositeConverter", cc);
    }

    @Test
    public void testCompile_compositeKeyword_withChildLiteral() {
        // Map the composite keyword to our test composite converter.
        Map<String, String> map = new HashMap<>();
        map.put("comp", TestCompositeConverter.class.getName());

        // Child literal node that will be the inner part of the composite.
        SimpleKeywordNode childLiteral = new SimpleKeywordNode(Node.LITERAL, "inner");
        // In the real parser a literal node is just a Node with type LITERAL,
        // but for the purpose of the test we can reuse SimpleKeywordNode.
        TestNode childNode = new TestNode(Node.LITERAL, "inner");

        // Composite node with keyword "comp" and a child node.
        CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "comp");
        compNode.setChildNode(childNode);

        // Build the node chain (single composite node).
        Compiler<Object> compiler = new Compiler<>(compNode, map);
        Compiler<Object> childCompiler = new Compiler<>(childNode, map);
        // Ensure the child compiler works (it should produce a LiteralConverter).
        Converter<Object> childHead = childCompiler.compile();
        assertTrue(childHead instanceof LiteralConverter);
        assertEquals("inner", ((LiteralConverter<Object>) childHead).convert(null));

        // Now compile the parent composite node.
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue("Head must be a CompositeConverter", head instanceof CompositeConverter);
        CompositeConverter<Object> composite = (CompositeConverter<Object>) head;

        // Verify that the child converter inside the composite is the literal we expect.
        Converter<Object> inner = composite.getChildConverter();
        assertNotNull("Composite should have a child converter", inner);
        assertTrue("Child of composite must be a LiteralConverter", inner instanceof LiteralConverter);
        assertEquals("inner", ((LiteralConverter<Object>) inner).convert(null));

        // Finally, check that the composite's transform method works (prefix added).
        String result = composite.convert(null);
        assertEquals("COMPOSITE:inner", result);
    }

    /* ----------------------------------------------------------------------
     * 3. PUBLIC METHOD SIGNATURE LIST (for documentation purposes)
     * ---------------------------------------------------------------------- */
    // The signatures are reproduced here to satisfy the first requested step.
    //   public Compiler<E>(Node top, Map<String,String> converterMap)
    //   public Converter<E> compile()
    //   public DynamicConverter<E> createConverter(SimpleKeywordNode kn)
    //   public CompositeConverter<E> createCompositeConverter(CompositeNode cn)

}
