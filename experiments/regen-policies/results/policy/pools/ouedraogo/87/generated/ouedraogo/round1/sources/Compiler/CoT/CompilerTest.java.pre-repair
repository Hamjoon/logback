package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Compiler}. The tests are written against the
 * public API that is present in the supplied source code only.
 *
 * The tests cover:
 * <ul>
 *   <li>listing of public methods</li>
 *   <li>basic successful compilation for literal, simple and composite keywords</li>
 *   <li>edge‑cases such as unknown conversion words and class‑instantiation failures</li>
 *   <li>verification that the linked list of {@link Converter}s is built correctly</li>
 * </ul>
 *
 * All test classes (dummy converters, simple {@link Node} implementation, etc.)
 * are defined inside this file so that no external mocking framework is required.
 */
public class CompilerTest {

    /* --------------------------------------------------------------------- */
    /*  Helper classes used only by the tests                               */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal concrete {@link Node} implementation so that we can build
     * a linked list of nodes for the compiler.
     */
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

    /**
     * A very small {@link DynamicConverter} that simply returns the first
     * option (or a constant string if no option is supplied).  It is used
     * to verify that {@link Compiler#createConverter} can instantiate a
     * converter via {@link OptionHelper#instantiateByClassName}.
     */
    public static class TestDynamicConverter<E> extends DynamicConverter<E> {
        private boolean started = false;

        @Override
        public String convert(E event) {
            String opt = getFirstOption();
            return opt != null ? opt : "dyn";
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /**
     * A dummy {@link CompositeConverter}.  It simply forwards the
     * {@code convert} call to its child converter and prefixes the result
     * with “COMPOSITE:”.  This allows us to verify that the child converter
     * is correctly attached by the {@link Compiler}.
     */
    public static class TestCompositeConverter<E> extends CompositeConverter<E> {
        private boolean started = false;

        @Override
        public String convert(E event) {
            // The default implementation in the real library delegates to
            // transform(event, childConverter.convert(event)).  We mimic that
            // behaviour in a very simple way.
            String childResult = "";
            if (getChildConverter() != null) {
                childResult = getChildConverter().convert(event);
            }
            return transform(event, childResult);
        }

        @Override
        protected String transform(E event, String in) {
            return "COMPOSITE:" + in;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  1. List of public methods (extracted manually from the source)       */
    /* --------------------------------------------------------------------- */

    /**
     * Expected public methods of {@link Compiler}.
     *
     * <pre>
     *   Converter<E> compile()
     *   DynamicConverter<E> createConverter(SimpleKeywordNode kn)
     *   CompositeConverter<E> createCompositeConverter(CompositeNode cn)
     * </pre>
     *
     * The test below simply reflects on the class to ensure that the
     * signatures match the expectation.
     */
    @Test
    public void testPublicMethodSignatures() {
        Set<String> expected = new HashSet<>(Arrays.asList(
                "compile()",
                "createConverter(ch.qos.logback.core.pattern.parser.SimpleKeywordNode)",
                "createCompositeConverter(ch.qos.logback.core.pattern.parser.CompositeNode)"
        ));

        Set<String> actual = new HashSet<>();
        for (java.lang.reflect.Method m : Compiler.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                actual.add(m.getName() + "(" +
                        String.join(", ",
                                Arrays.stream(m.getParameterTypes())
                                        .map(Class::getName)
                                        .toArray(String[]::new)) + ")");
            }
        }

        assertEquals("Public method signatures do not match the expected list", expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /*  2. Basic successful compilation tests                                 */
    /* --------------------------------------------------------------------- */

    /** Helper that creates a Compiler with a given node chain and a map of
     *  keyword → converter class name. */
    private <E> Compiler<E> makeCompiler(Node top, Map<String, String> map) {
        Compiler<E> compiler = new Compiler<>(top, map);
        // The compiler does not really need a Context for the logic we test.
        compiler.setContext(null);
        return compiler;
    }

    @Test
    public void testCompileLiteralNode() {
        // Build a single literal node: %literal%
        TestNode literalNode = new TestNode(Node.LITERAL, "hello world");

        Compiler<Object> compiler = makeCompiler(literalNode, Collections.emptyMap());
        Converter<Object> head = compiler.compile();

        assertNotNull("Head of the converter list must not be null", head);
        assertTrue("Head must be a LiteralConverter", head instanceof LiteralConverter);
        assertEquals("LiteralConverter must contain the original literal",
                "hello world", head.convert(null));
        assertNull("There must be only one converter in the list", head.getNext());
    }

    @Test
    public void testCompileSimpleKeywordNode_successful() {
        // Register the dummy dynamic converter under the keyword "DYN"
        Map<String, String> map = new HashMap<>();
        map.put("DYN", TestDynamicConverter.class.getName());

        // SimpleKeywordNode with type SIMPLE_KEYWORD and value "DYN"
        SimpleKeywordNode skNode = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "DYN");
        skNode.setOptions(Arrays.asList("opt1"));
        // No next node – single element list
        Compiler<Object> compiler = makeCompiler(skNode, map);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof DynamicConverter);
        assertEquals("opt1", ((DynamicConverter<?>) head).getFirstOption());
        assertNull(head.getNext());
    }

    @Test
    public void testCompileCompositeKeywordNode_successful() {
        // Register the dummy composite converter under the keyword "COMP"
        Map<String, String> map = new HashMap<>();
        map.put("COMP", TestCompositeConverter.class.getName());

        // Build inner literal node that will become the child of the composite
        TestNode innerLiteral = new TestNode(Node.LITERAL, "inner");
        // Composite node with one child (the literal)
        CompositeNode compNode = new CompositeNode(Node.COMPOSITE_KEYWORD, "COMP");
        compNode.setChildNode(innerLiteral);
        // No next node after the composite
        Compiler<Object> compiler = makeCompiler(compNode, map);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue("Head must be a CompositeConverter", head instanceof CompositeConverter);
        // The child converter of the composite should be a LiteralConverter
        Converter<?> child = ((CompositeConverter<?>) head).getChildConverter();
        assertNotNull("CompositeConverter must have a child converter", child);
        assertTrue(child instanceof LiteralConverter);
        assertEquals("inner", child.convert(null));

        // The composite's own conversion result should be prefixed by "COMPOSITE:"
        assertEquals("COMPOSITE:inner", head.convert(null));
    }

    /* --------------------------------------------------------------------- */
    /*  3. Edge‑case and exception handling tests                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateConverter_unknownKeyword_returnsNullAndAddsError() {
        Map<String, String> map = Collections.emptyMap(); // no entry for "UNKNOWN"
        SimpleKeywordNode kn = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "UNKNOWN");

        Compiler<Object> compiler = makeCompiler(kn, map);
        DynamicConverter<Object> conv = compiler.createConverter(kn);

        assertNull("Converter should be null for unknown keyword", conv);
        // Compilation should replace the unknown keyword with an error literal
        Converter<Object> head = compiler.compile();
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[UNKNOWN]", head.convert(null));
    }

    @Test
    public void testCreateCompositeConverter_unknownKeyword_returnsNullAndAddsError() {
        Map<String, String> map = Collections.emptyMap(); // no entry for "UNKNOWN_COMP"
        CompositeNode cn = new CompositeNode(Node.COMPOSITE_KEYWORD, "UNKNOWN_COMP");
        cn.setChildNode(null); // child is irrelevant for this test

        Compiler<Object> compiler = makeCompiler(cn, map);
        CompositeConverter<Object> conv = compiler.createCompositeConverter(cn);

        assertNull("Composite converter should be null for unknown keyword", conv);
        // Compilation should replace the unknown composite with an error literal
        Converter<Object> head = compiler.compile();
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[UNKNOWN_COMP]", head.convert(null));
    }

    @Test
    public void testCreateConverter_instantiationFailure_returnsNullAndAddsError() {
        // Provide a class name that exists but does not extend DynamicConverter
        Map<String, String> map = new HashMap<>();
        map.put("BAD", LiteralConverter.class.getName()); // wrong type on purpose

        SimpleKeywordNode kn = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "BAD");

        Compiler<Object> compiler = makeCompiler(kn, map);
        DynamicConverter<Object> conv = compiler.createConverter(kn);

        assertNull("Converter should be null when instantiation fails", conv);
        // The compile method should again produce the parser‑error literal
        Converter<Object> head = compiler.compile();
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[BAD]", head.convert(null));
    }

    @Test
    public void testCreateCompositeConverter_instantiationFailure_returnsNullAndAddsError() {
        // Provide a class name that exists but does not extend CompositeConverter
        Map<String, String> map = new HashMap<>();
        map.put("BADCOMP", LiteralConverter.class.getName()); // wrong type

        CompositeNode cn = new CompositeNode(Node.COMPOSITE_KEYWORD, "BADCOMP");
        cn.setChildNode(null);

        Compiler<Object> compiler = makeCompiler(cn, map);
        CompositeConverter<Object> conv = compiler.createCompositeConverter(cn);

        assertNull("Composite converter should be null when instantiation fails", conv);
        // Compile should replace it with a parser‑error literal
        Converter<Object> head = compiler.compile();
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[BADCOMP]", head.convert(null));
    }

    @Test
    public void testCompileMultipleNodes_buildsCorrectLinkedList() {
        // Build a chain: Literal -> SimpleKeyword -> Composite -> Literal
        TestNode lit1 = new TestNode(Node.LITERAL, "first");
        SimpleKeywordNode sk = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "DYN");
        sk.setOptions(Collections.singletonList("opt"));
        CompositeNode comp = new CompositeNode(Node.COMPOSITE_KEYWORD, "COMP");
        TestNode litChild = new TestNode(Node.LITERAL, "child");
        comp.setChildNode(litChild);
        TestNode lit2 = new TestNode(Node.LITERAL, "last");

        // link the nodes
        lit1.setNext(sk);
        sk.setNext(comp);
        comp.setNext(lit2);
        lit2.setNext(null);

        // register converters
        Map<String, String> map = new HashMap<>();
        map.put("DYN", TestDynamicConverter.class.getName());
        map.put("COMP", TestCompositeConverter.class.getName());

        Compiler<Object> compiler = makeCompiler(lit1, map);
        Converter<Object> head = compiler.compile();

        // Walk the list and verify each element type and content
        List<String> results = new ArrayList<>();
        for (Converter<Object> c = head; c != null; c = c.getNext()) {
            if (c instanceof LiteralConverter) {
                results.add(((LiteralConverter<?>) c).convert(null));
            } else if (c instanceof DynamicConverter) {
                results.add(((DynamicConverter<?>) c).convert(null));
            } else if (c instanceof CompositeConverter) {
                results.add(((CompositeConverter<?>) c).convert(null));
            } else {
                results.add("UNKNOWN");
            }
        }

        // Expected conversion sequence:
        // 1. literal "first"
        // 2. dynamic converter returns its first option "opt"
        // 3. composite returns "COMPOSITE:child"
        // 4. literal "last"
        List<String> expected = Arrays.asList("first", "opt", "COMPOSITE:child", "last");
        assertEquals(expected, results);
    }
}
