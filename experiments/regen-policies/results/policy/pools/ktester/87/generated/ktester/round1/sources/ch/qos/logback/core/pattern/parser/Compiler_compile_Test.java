import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
// import ch.qos.logback.core.pattern.Parser;
// import ch.qos.logback.core.status.StatusChecker;

@ExtendWith(MockitoExtension.class)
class Compiler_compile_Test {

    /**
     * shared test fixtures
     */
    private Map<String, String> converterMap;

    private Context context;

    /**
     * A {@link Compiler} that forces {@code createConverter} to return {@code null}.
     */
//     class FailingCompiler extends Compiler<Object> {

//         FailingCompiler(Node top, Map<String, String> map) {
            super(top, map);
        }

//         @Override
//         @SuppressWarnings("unchecked")
//         protected DynamicConverter<Object> createConverter(SimpleKeywordNode kn) {
//             // Simulate failure for any keyword
//             return null;
//         }
    }

//     class LocalFailingCompiler extends Compiler<Object> {

//         LocalFailingCompiler(Node top, Map<String, String> map) {
            super(top, map);
        }

//         @Override
//         @SuppressWarnings("unchecked")
//         protected DynamicConverter<Object> createConverter(SimpleKeywordNode kn) {
//             // Simulate failure for any keyword
//             return null;
//         }
    }

    /**
     * Forces {@code createConverter} to return {@code null} for any simple
     * keyword, thereby exercising the error‑handling path.
     */
//     class LocalFailingCompiler extends Compiler<Object> {

        LocalFailingCompiler(Node top, Map<String, String> map) {
            super(top, map);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected DynamicConverter<Object> createConverter(SimpleKeywordNode kn) {
            // Simulate failure for any keyword
            return null;
        }
    }

    /**
     * Forces {@code createCompositeConverter} to return {@code null},
     * exercising the composite‑error path.
     */
//     class TestCompiler extends Compiler<Object> {

//         TestCompiler(Node top, Map<String, String> map) {
            super(top, map);
        }

//         @Override
//         @SuppressWarnings("unchecked")
//         protected CompositeConverter<Object> createCompositeConverter(CompositeNode cn) {
//             // force the failure path
//             return null;
//         }
    }

    /**
     * Simple {@link CompositeConverter} that delegates to its child
     * converter (if any). Used to verify that a composite correctly
     * compiles its child node.
     */
//     public static class TestCompositeConverter extends CompositeConverter<Object> {

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             // The child converter is guaranteed to be non‑null when the compiler
//             // succeeds. Delegating ensures the final output reflects the child.
//             if (getChildConverter() != null) {
//                 getChildConverter().write(sbuf, event);
//             }
//         }
    }

    /**
     * Dummy {@link DynamicConverter} that always writes the constant string
     * {@code "LEVEL"}.
     */
//     public static class TestDynamicConverter extends DynamicConverter<Object> {

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             sbuf.append("LEVEL");
//         }
    }

    /**
     * Dummy converters used only to populate the {@code converterMap}.
     */
//     public static class Converter123 extends CompositeConverter<Object> {

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             // no‑op
//         }
    }

//     public static class ConverterHello extends CompositeConverter<Object> {

//         @Override
//         public void write(StringBuilder sbuf, Object event) {
//             // no‑op
//         }
    }

//     class LocalFailingCompiler extends Compiler<Object> {

        LocalFailingCompiler(Node top, Map<String, String> map) {
            super(top, map);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected DynamicConverter<Object> createConverter(SimpleKeywordNode kn) {
            // Simulate failure for any keyword
            return null;
        }
    }

    // Simulate failure for any keyword
    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh context and converter map for every test
        context = new ContextBase();
        converterMap = new HashMap<>();
        converterMap.put("OTT", Compiler_compile_Test.Converter123.class.getName());
        converterMap.put("hello", Compiler_compile_Test.ConverterHello.class.getName());
        // the parser ships with a default map for composite converters (e.g. %replace)
//         converterMap.putAll(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
    }

    /**
     * helper that walks the linked list of converters and builds the final string
     */
    private static String write(final Converter<Object> head, Object event) {
        StringBuilder buf = new StringBuilder();
        Converter<Object> c = head;
        while (c != null) {
            c.write(buf, event);
            c = c.getNext();
        }
        return buf.toString();
    }

    /**
     * Verify that a single literal node is compiled into a LiteralConverter that
     * simply returns the literal text.
     */
//     @Test
//     void testCompileLiteral() {
//         // build a literal node: "hello"
//         Node literal = new Node(Node.LITERAL, "hello");
//         Compiler<Object> compiler = new Compiler<>(literal, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head, "head should not be null");
//         assertEquals("hello", write(head, new Object()));
//     }

    /**
     * When the parser encounters an unknown simple keyword the compiler should
     * add an {@link ErrorStatus} and replace the unknown word with a dummy
     * LiteralConverter containing the %PARSER_ERROR marker.
     */
//     @Test
//     void testCompileUnknownSimpleKeyword() {
//         // use the public Parser to obtain a node tree containing an unknown keyword
//         Parser<Object> parser = new Parser<>("[%unknown]");
//         parser.setContext(context);
//         // contains a SimpleKeywordNode with value "unknown"
//         Node root = parser.parse();
//         Compiler<Object> compiler = new Compiler<>(root, converterMap);
//         compiler.setContext(context);
//         // compile – we do not care about the returned converter, only about the status
//         compiler.compile();
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("\\[unknown\\] is not a valid conversion word");
//     }

    /**
     * Simulate a situation where {@code createCompositeConverter} returns {@code null}.
     * The compiler must insert a literal converter with the %PARSER_ERROR marker
     * and log an error status.
     */
//     @Test
//     void testCompileCompositeConverterNull() {
//         // Build a composite node manually.  The concrete type is CompositeNode.
//         CompositeNode composite = new CompositeNode(Node.COMPOSITE_KEYWORD, "abc");
//         // a simple literal child so that the node chain is well‑formed
//         composite.setChildNode(new Node(Node.LITERAL, "child"));
//         // terminate the chain
//         composite.next = null;
//         TestCompiler compiler = new TestCompiler(composite, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         // The head should be a LiteralConverter containing the %PARSER_ERROR marker
//         assertNotNull(head, "head must not be null");
//         String result = write(head, new Object());
//         assertTrue(result.startsWith("%PARSER_ERROR[abc]"), "Result should start with the parser error marker, got: " + result);
//         // Verify that an error status was recorded
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("Failed to create converter for \\[%abc\\] keyword");
//     }

    /**
     * Verify that two consecutive LITERAL nodes are linked correctly,
     * producing a chain of two {@link LiteralConverter}s.
     */
//     @Test
//     void testCompileMultipleLiterals() {
//         // first literal node
//         Node first = new Node(Node.LITERAL, "first");
//         // second literal node
//         Node second = new Node(Node.LITERAL, "second");
//         // link them
//         first.next = second;
//         second.next = null;
//         Compiler<Object> compiler = new Compiler<>(first, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head, "head must not be null");
//         // head should contain "first"
//         assertEquals("first", write(head, new Object()));
//         // ensure the chain length is 2
//         assertNotNull(head.getNext(), "second converter should be linked");
//         assertNull(head.getNext().getNext(), "no further converters expected");
//         // the concatenated output must be "firstsecond"
//         assertEquals("firstsecond", write(head, new Object()));
//     }

    /**
     * Successful handling of a COMPOSITE_KEYWORD node.
     * The test provides a custom {@link CompositeConverter} implementation
     * and verifies that the child converter is compiled recursively.
     */
//     @Test
//     void testCompileCompositeKeywordSuccess() {
//         // child literal node for the composite
//         Node childLiteral = new Node(Node.LITERAL, "inner");
//         // composite node that wraps the child
//         CompositeNode composite = new CompositeNode(Node.COMPOSITE_KEYWORD, "msg");
//         composite.setChildNode(childLiteral);
//         composite.next = null;
//         // register a test composite converter class
//         converterMap.put("msg", Compiler_compile_Test.TestCompositeConverter.class.getName());
//         Compiler<Object> compiler = new Compiler<>(composite, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head, "head must not be null");
//         assertTrue(head instanceof TestCompositeConverter, "head should be an instance of the test composite converter");
//         // The composite should delegate to its child (a LiteralConverter with "inner")
//         String result = write(head, new Object());
//         assertEquals("inner", result, "Composite should output its child's text");
//     }

    /**
     * Successful handling of a SIMPLE_KEYWORD node.
     * The test registers a dummy {@link DynamicConverter} implementation
     * and checks that it is configured and placed in the chain.
     */
//     @Test
//     void testCompileSimpleKeywordSuccess() {
//         // simple keyword node representing %level
//         SimpleKeywordNode simple = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "level");
//         simple.next = null;
//         // register a dummy dynamic converter
//         converterMap.put("level", Compiler_compile_Test.TestDynamicConverter.class.getName());
//         Compiler<Object> compiler = new Compiler<>(simple, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head, "head must not be null");
//         assertTrue(head instanceof TestDynamicConverter, "head should be an instance of the test dynamic converter");
//         // The dummy converter just writes a constant string
//         assertEquals("LEVEL", write(head, new Object()));
//     }

    /**
     * When {@code createConverter} returns {@code null} for a SIMPLE_KEYWORD,
     * the compiler must replace it with a literal containing the parser‑error
     * marker and record an {@link ErrorStatus}.
     */
//     @Test
//     void testCompileSimpleKeywordFailure() {
//         // simple keyword node with a value that will be forced to fail
//         SimpleKeywordNode simple = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "invalid");
//         simple.next = null;
//         // Subclass Compiler to force createConverter to return null
//         class LocalFailingCompiler extends Compiler<Object> {
// 
//             LocalFailingCompiler(Node top, Map<String, String> map) {
//                 super(top, map);
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             protected DynamicConverter<Object> createConverter(SimpleKeywordNode kn) {
//                 // Simulate failure for any keyword
//                 return null;
//             }
//         }
//         LocalFailingCompiler compiler = new LocalFailingCompiler(simple, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head, "head must not be null");
//         // The resulting literal should contain the parser error marker
//         String result = write(head, new Object());
//         assertTrue(result.startsWith("%PARSER_ERROR[invalid]"), "Result should start with parser error marker, got: " + result);
//         // Verify that an error status was added
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("\\[invalid\\] is not a valid conversion word");
//     }

    /**
     * Mixed node sequence that exercises all branches:
     * <pre>
     *   Literal "start "
     *   Composite %msg (child: SimpleKeyword %level)
     *   SimpleKeyword %unknown (unknown -> error)
     * </pre>
     * The test checks the final output string and that two error statuses are present
     * (one for the unknown simple keyword; the composite succeeds).
     */
//     @Test
//     void testCompileMixedNodeSequence() {
//         // 1) literal "start "
//         Node literal = new Node(Node.LITERAL, "start ");
//         // 2) composite %msg with child simple keyword %level
//         SimpleKeywordNode levelNode = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "level");
//         CompositeNode composite = new CompositeNode(Node.COMPOSITE_KEYWORD, "msg");
//         composite.setChildNode(levelNode);
//         // 3) unknown simple keyword %unknown
//         SimpleKeywordNode unknown = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "unknown");
//         // link the chain: literal -> composite -> unknown
//         literal.next = composite;
//         composite.next = unknown;
//         unknown.next = null;
//         // register test converters
//         converterMap.put("msg", Compiler_compile_Test.TestCompositeConverter.class.getName());
//         converterMap.put("level", Compiler_compile_Test.TestDynamicConverter.class.getName());
//         Compiler<Object> compiler = new Compiler<>(literal, converterMap);
//         compiler.setContext(context);
//         Converter<Object> head = compiler.compile();
//         assertNotNull(head, "head must not be null");
//         // Expected output: "start " + (output of composite) + (error literal for unknown)
//         // Composite will output "LEVEL"
//         // Unknown will become "%PARSER_ERROR[unknown]"
//         String expected = "start LEVEL%PARSER_ERROR[unknown]";
//         assertEquals(expected, write(head, new Object()));
//         // Verify error status for the unknown simple keyword
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("\\[unknown\\] is not a valid conversion word");
//     }

    /**
     * A literal node whose value is not a {@link String} should cause a
     * {@link ClassCastException} because the compiler casts the value to
     * {@code String} unconditionally.
     */
//     @Test
//     void testCompileLiteralWithNonStringValue() {
//         // LITERAL node with an Integer value
//         Node literal = new Node(Node.LITERAL, 12345);
//         Compiler<Object> compiler = new Compiler<>(literal, converterMap);
//         compiler.setContext(context);
//         assertThrows(ClassCastException.class, compiler::compile, "Compiling a literal node with a non‑String value must throw ClassCastException");
//     }
}