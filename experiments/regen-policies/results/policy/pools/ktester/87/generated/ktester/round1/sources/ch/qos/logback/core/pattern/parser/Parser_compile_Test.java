package ch.qos.logback.core.pattern.parser;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.IdentityCompositeConverter;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class Parser_compile_Test {

    private static Context context;

    abstract class Node {

        private String name;

        private final List<Node> children = new java.util.ArrayList<>();

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<Node> getChildren() {
            return children;
        }

        public void addChild(Node child) {
            children.add(child);
        }
    }

    /**
     * Represents a literal piece of the pattern (e.g. "%msg").
     */
    class LiteralNode extends Node {

        private final String literal;

        public LiteralNode(String literal) {
            this.literal = literal;
            setName(literal);
        }

        public String getLiteral() {
            return literal;
        }
    }

    /**
     * Represents a composite pattern element (e.g. "replace").
     */
    class CompositeNode extends Node {

        public CompositeNode(String name, List<Node> children) {
            setName(name);
            getChildren().addAll(children);
        }
    }

    /**
     * A dummy converter used only for the purpose of this test.  It simply
     * returns a constant string when {@code convert} is called.
     */
    public static class DummyConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

    @AfterAll
    static void teardownAfterAll() {
        // release the shared Context
        context = null;
    }

//     private static Stream<Arguments> validCompilationProvider() {
//         return Stream.of(// simple literal -> IdentityCompositeConverter (built‑in)
//         Arguments.of("Literal node resolved to IdentityCompositeConverter", new Parser.LiteralNode("%msg"), Map.of("msg", IdentityCompositeConverter.class.getName()), IdentityCompositeConverter.class), // composite "replace" -> ReplacingCompositeConverter
//         Arguments.of("Composite node with keyword 'replace' resolved to ReplacingCompositeConverter", new Parser.CompositeNode("replace", List.of(new Parser.LiteralNode("%msg"))), Map.of("replace", ReplacingCompositeConverter.class.getName()), ReplacingCompositeConverter.class));
//     }

    /**
     * Verify that {@link Parser#compile(Node, Map)} creates an instance of the
     * converter class supplied in the {@code converterMap} and that the created
     * converter inherits the {@link Context} from the {@link Parser}.
     */
//     @Test
//     void compileCreatesConverterFromMap() throws Exception {
//         // pattern contains a single keyword "my"
//         Parser<Object> parser = new Parser<>("%my");
//         parser.setContext(context);
//         // parse the pattern – this yields a Node tree that the Compiler will walk
//         Parser.Node root = parser.parse();
//         // map the keyword "my" to our DummyConverter class
//         Map<String, String> converterMap = new HashMap<>();
//         converterMap.put("my", DummyConverter.class.getName());
//         // invoke the method under test
//         Converter<Object> result = parser.compile(root, converterMap);
//         // the result must be an instance of DummyConverter
//         assertNotNull(result, "compile should not return null");
//         assertTrue(result instanceof DummyConverter, "Expected a DummyConverter instance, got: " + result.getClass().getName());
//         // the Context set on the Parser must be propagated to the created converter
//         assertSame(context, ((ContextAware) result).getContext(), "The converter should have the same Context as the Parser");
//     }

    /**
     * Ensure that when the {@code converterMap} does not contain an entry for a
     * keyword, the compilation fails with a {@link ScanException}.  This mirrors the
     * behaviour of the real {@code Compiler} which validates the map before
     * instantiating a converter.
     */
//     @Test
//     void compileFailsWhenConverterNotFound() throws Exception {
//         Parser<Object> parser = new Parser<>("%unknown");
//         parser.setContext(context);
//         Parser.Node root = parser.parse();
//         // empty map – no entry for "unknown"
//         Map<String, String> emptyMap = new HashMap<>();
//         // The real Compiler throws ScanException when it cannot resolve a converter.
//         assertThrows(ScanException.class, () -> parser.compile(root, emptyMap));
//     }

    /**
     * Normal compilation with valid inputs – two distinct scenarios are exercised
     * via a parameterised test.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validCompilationProvider")
//     @DisplayName("Normal compilation with valid inputs")
//     void compileValidInputs(String description, Node top, Map<String, String> map, Class<? extends Converter<?>> expectedClass) throws Exception {
//         Parser<Object> parser = new Parser<>("");
//         parser.setContext(context);
//         Converter<Object> converter = parser.compile(top, map);
//         assertNotNull(converter, "Converter must not be null");
//         assertTrue(expectedClass.isInstance(converter), () -> "Expected instance of " + expectedClass.getName() + " but got " + converter.getClass().getName());
//         assertSame(context, ((ContextAware) converter).getContext(), "Context must be propagated to the created converter");
//     }

    /**
     * Null top node handling – the method should fail fast with a
     * {@link NullPointerException}.
     */
    @Test
    void compileThrowsWhenTopIsNull() {
        Parser<Object> parser = new Parser<>("");
        parser.setContext(context);
        // empty map
        Map<String, String> map = Map.of();
        assertThrows(NullPointerException.class, () -> parser.compile(null, map));
    }

    /**
     * Null {@code converterMap} fallback – when the map argument is {@code null},
     * the parser should fall back to {@link Parser#DEFAULT_COMPOSITE_CONVERTER_MAP}
     * (which is empty) and still resolve the built‑in {@code IdentityCompositeConverter}
     * for a literal node.
     */
//     @Test
//     void compileWithNullConverterMapFallsBackToDefault() throws Exception {
//         Parser<Object> parser = new Parser<>("");
//         parser.setContext(context);
//         Parser.Node top = new Parser.LiteralNode("%msg");
//         // pass null as the map
//         Converter<Object> converter = parser.compile(top, null);
//         assertNotNull(converter);
//         assertTrue(converter instanceof IdentityCompositeConverter, "Expected IdentityCompositeConverter when converterMap is null");
//         assertSame(context, ((ContextAware) converter).getContext());
//     }

    /**
     * Empty converter map with built‑in converter – an empty user‑supplied map must
     * not interfere with the resolution of the default {@code IdentityCompositeConverter}.
     */
//     @Test
//     void compileWithEmptyMapResolvesBuiltInConverter() throws Exception {
//         Parser<Object> parser = new Parser<>("");
//         parser.setContext(context);
//         Parser.Node top = new Parser.LiteralNode("%msg");
//         Converter<Object> converter = parser.compile(top, Map.of());
//         assertNotNull(converter);
//         assertTrue(converter instanceof IdentityCompositeConverter, "Expected IdentityCompositeConverter with empty map");
//         assertSame(context, ((ContextAware) converter).getContext());
//     }

    /**
     * Missing mapping for a composite keyword – compilation must fail with a
     * {@link ScanException} (or {@link IllegalStateException}) when the keyword
     * cannot be resolved.
     */
//     @Test
//     void compileFailsWhenCompositeKeywordMissing() {
//         Parser<Object> parser = new Parser<>("");
//         parser.setContext(context);
//         Parser.Node top = new Parser.CompositeNode("replace", List.of(new Parser.LiteralNode("%msg")));
//         // empty map – no entry for "replace"
//         Map<String, String> emptyMap = Map.of();
//         assertThrows(RuntimeException.class, () -> parser.compile(top, emptyMap));
//     }

    /**
     * Invalid converter class name – a user‑provided map containing a class name
     * that cannot be loaded must result in an exception (wrapped in {@link ScanException}
     * or {@link IllegalStateException}).
     */
//     @Test
//     void compileFailsWhenConverterClassNotFound() {
//         Parser<Object> parser = new Parser<>("");
//         parser.setContext(context);
//         Parser.Node top = new Parser.CompositeNode("myBad", List.of(new Parser.LiteralNode("%msg")));
//         Map<String, String> map = Map.of("myBad", "non.existent.ClassName");
//         assertThrows(RuntimeException.class, () -> parser.compile(top, map));
//     }

    /**
     * Composite node with multiple children (replace with regex and replacement)
     * – verifies that a correctly built composite node is compiled into a
     * {@code ReplacingCompositeConverter}.
     */
//     @Test
//     void compileReplaceCompositeWithThreeChildren() throws Exception {
//         Parser<Object> parser = new Parser<>("");
//         parser.setContext(context);
//         Parser.Node top = new Parser.CompositeNode("replace", List.of(new Parser.LiteralNode("%msg"), new Parser.LiteralNode("foo"), new Parser.LiteralNode("bar")));
//         Map<String, String> map = Map.of("replace", ReplacingCompositeConverter.class.getName());
//         Converter<Object> converter = parser.compile(top, map);
//         assertNotNull(converter);
//         assertTrue(converter instanceof ReplacingCompositeConverter, "Expected ReplacingCompositeConverter for replace composite with three children");
//         assertSame(context, ((ContextAware) converter).getContext());
//     }

    /**
     * Custom user‑defined converter resolved via map – ensures that an arbitrary
     * keyword can be mapped to a concrete converter class.
     */
//     @Test
//     void compileCustomUserDefinedConverter() throws Exception {
//         Parser<Object> parser = new Parser<>("");
//         parser.setContext(context);
//         Parser.Node top = new Parser.CompositeNode("myConv", List.of(new Parser.LiteralNode("%msg")));
//         Map<String, String> map = Map.of("myConv", IdentityCompositeConverter.class.getName());
//         Converter<Object> converter = parser.compile(top, map);
//         assertNotNull(converter);
//         assertTrue(converter instanceof IdentityCompositeConverter, "Expected IdentityCompositeConverter when custom keyword is mapped to it");
//         assertSame(context, ((ContextAware) converter).getContext());
//     }

    /**
     * Null context handling – when the parser's {@code Context} is not set,
     * {@code compile} should fail because the underlying {@code Compiler}
     * attempts to call {@code setContext(null)}.
     */
//     @Test
//     void compileFailsWhenParserContextIsNull() {
//         Parser<Object> parser = new Parser<>("");
//         // deliberately do NOT call parser.setContext(...)
//         Parser.Node top = new Parser.LiteralNode("%msg");
//         // Even an empty map should trigger the failure when the compiler tries to use the null context.
//         assertThrows(RuntimeException.class, () -> parser.compile(top, Map.of()));
//     }
}