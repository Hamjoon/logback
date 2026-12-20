package ch.qos.logback.core.pattern.parser;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class Parser_compile_Test {

    private static Context context;

    /**
     * Simple test converter used only for this test suite.
     */
    public static class TestConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            // No real conversion – return a constant string so the method can be called.
            return "test";
        }
    }

    /**
     * Converter that throws an exception from its constructor – used to verify
     * that such errors are wrapped in a {@link ScanException}.
     */
    public static class FaultyConverter extends Converter<Object> {

        public FaultyConverter() {
            throw new IllegalStateException("Constructor failure");
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Abstract converter – cannot be instantiated.
     */
    public abstract static class AbstractConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Converter without a public no‑arg constructor.
     */
    public static class NoDefaultConstructorConverter extends Converter<Object> {

        private NoDefaultConstructorConverter() {
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Nested
    @DisplayName("Invalid converter map entries")
    class InvalidMapEntries {

        @Test
        @DisplayName("Unknown class name → ScanException")
        void unknownClassName() throws Exception {
            Parser<Object> parser = new Parser<>("hello");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = Map.of("unknown", "com.example.DoesNotExist");
            assertThrows(ScanException.class, () -> parser.compile(root, map), "Unknown class name should cause ScanException");
        }

        @Test
        @DisplayName("Class that does not implement Converter → ClassCastException wrapped in ScanException")
        void classCastProblem() throws Exception {
            Parser<Object> parser = new Parser<>("hello");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = Map.of("bad", "java.lang.String");
            ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Non‑converter class should cause ScanException");
            assertTrue(ex.getCause() instanceof ClassCastException, "Root cause should be ClassCastException");
        }

        @Test
        @DisplayName("Empty class name → IllegalArgumentException")
        void emptyClassName() throws Exception {
            Parser<Object> parser = new Parser<>("hello");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = Map.of("empty", "");
            assertThrows(IllegalArgumentException.class, () -> parser.compile(root, map), "Empty class name should cause IllegalArgumentException");
        }

        @Test
        @DisplayName("Null key in map → NullPointerException")
        void nullKeyInMap() throws Exception {
            Parser<Object> parser = new Parser<>("hello");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = new HashMap<>();
            map.put(null, ReplacingCompositeConverter.class.getName());
            assertThrows(NullPointerException.class, () -> parser.compile(root, map), "Null key should cause NullPointerException");
        }

        @Test
        @DisplayName("Null value in map → NullPointerException")
        void nullValueInMap() throws Exception {
            Parser<Object> parser = new Parser<>("hello");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = new HashMap<>();
            map.put("replace", null);
            assertThrows(NullPointerException.class, () -> parser.compile(root, map), "Null value should cause NullPointerException");
        }
    }

    @Nested
    @DisplayName("Non‑instantiable converter classes")
    class NonInstantiableConverters {

        @Test
        @DisplayName("Abstract converter class → ScanException (InstantiationException)")
        void abstractConverter() throws Exception {
            Parser<Object> parser = new Parser<>("%abstract");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = Map.of("abstract", AbstractConverter.class.getName());
            ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Abstract converter should cause ScanException");
            assertTrue(ex.getCause() instanceof InstantiationException, "Root cause should be InstantiationException");
        }

        @Test
        @DisplayName("Interface Converter → ScanException (InstantiationException)")
        void interfaceConverter() throws Exception {
            Parser<Object> parser = new Parser<>("%iface");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = Map.of("iface", Converter.class.getName());
            ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Interface converter should cause ScanException");
            assertTrue(ex.getCause() instanceof InstantiationException, "Root cause should be InstantiationException");
        }

        @Test
        @DisplayName("No default constructor → ScanException (IllegalAccessException/InstantiationException)")
        void noDefaultConstructorConverter() throws Exception {
            Parser<Object> parser = new Parser<>("%nodefault");
            parser.setContext(context);
            Node root = parser.parse();
            Map<String, String> map = Map.of("nodefault", NoDefaultConstructorConverter.class.getName());
            ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Converter without public no‑arg constructor should cause ScanException");
            // The exact cause type may vary between IllegalAccessException and InstantiationException
            assertTrue(ex.getCause() instanceof IllegalAccessException || ex.getCause() instanceof InstantiationException, "Root cause should be IllegalAccessException or InstantiationException");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

//     private static Stream<Arguments> normalCompilationProvider() {
//         // a node representing a literal string – we obtain it via the parser itself
//         Node literalNode = new Parser<>("literal").parse();
//         return Stream.of(Arguments.of("Empty converter map", literalNode, Collections.emptyMap()), Arguments.of("Map containing replace converter", literalNode, Map.of("replace", ReplacingCompositeConverter.class.getName())));
//     }

    /**
     * Verify that {@code compile} returns a converter of the class supplied in the
     * converter map and that the parser's context is set on the created converter.
     */
    @Test
    void compileReturnsConverterFromMapAndSetsContext() throws Exception {
        // --------------------------------------------------------------------
        // given – a parser for a pattern containing a custom keyword "my"
        // --------------------------------------------------------------------
        Parser<Object> parser = new Parser<>("hello%my");
        parser.setContext(context);
        // builds the node tree
        Node root = parser.parse();
        // --------------------------------------------------------------------
        // and – a converter map that binds the keyword "my" to TestConverter
        // --------------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("my", TestConverter.class.getName());
        // --------------------------------------------------------------------
        // when – compile is invoked
        // --------------------------------------------------------------------
        Converter<Object> converter = parser.compile(root, converterMap);
        // --------------------------------------------------------------------
        // then – the returned converter is an instance of TestConverter and
        //        its context matches the parser's context
        // --------------------------------------------------------------------
        assertNotNull(converter, "compile should not return null");
        assertTrue(converter instanceof TestConverter, "Expected a TestConverter instance, got: " + converter.getClass().getName());
        // use the ContextAware interface to retrieve the context (Converter#getContext()
        // is not directly visible in the compiled class version we depend on)
        Context actualContext = ((ContextAware) converter).getContext();
        assertEquals(context, actualContext, "The parser's context should be propagated to the created converter");
    }

    /**
     * Verify that compile works with an empty converter map – the default
     * converters (e.g. the literal converter) are still produced.
     */
    @Test
    void compileWithEmptyMapReturnsNonNullConverter() throws Exception {
        // --------------------------------------------------------------------
        // given – a parser for a simple literal pattern
        // --------------------------------------------------------------------
        Parser<Object> parser = new Parser<>("plainText");
        parser.setContext(context);
        Node root = parser.parse();
        // --------------------------------------------------------------------
        // when – compile is called with an empty map
        // --------------------------------------------------------------------
        Converter<Object> converter = parser.compile(root, new HashMap<>());
        // --------------------------------------------------------------------
        // then – a non‑null converter is returned (its concrete type is not
        //        relevant for this test)
        // --------------------------------------------------------------------
        assertNotNull(converter, "compile should return a non‑null converter even with an empty map");
        Context actualContext = ((ContextAware) converter).getContext();
        assertEquals(context, actualContext, "Context must be set on the returned converter");
    }

    /**
     * ---------- Normal compilation (parameterized) ----------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCompilationProvider")
    @DisplayName("Normal compilation – non‑null node with various maps")
    void normalCompilation(String description, Node top, Map<String, String> converterMap) throws Exception {
        // pattern not used when we pass a pre‑built node
        Parser<Object> parser = new Parser<>("dummy");
        parser.setContext(context);
        Converter<Object> converter = parser.compile(top, converterMap);
        assertNotNull(converter, description + " – expected non‑null converter");
        Context actualContext = ((ContextAware) converter).getContext();
        assertEquals(context, actualContext, description + " – context should be propagated");
    }

    /**
     * ---------- Null arguments ----------
     */
//     @Test
//     @DisplayName("Null top node should cause NullPointerException")
//     void compileNullTopThrowsNPE() {
//         Parser<Object> parser = new Parser<>("pattern");
//         parser.setContext(context);
//         assertThrows(NullPointerException.class, () -> parser.compile(null, Collections.emptyMap()), "Passing a null Node should throw NullPointerException");
//     }

    @Test
    @DisplayName("Null converter map is treated as empty")
    void compileNullMapTreatedAsEmpty() throws Exception {
        Parser<Object> parser = new Parser<>("hello");
        parser.setContext(context);
        Node root = parser.parse();
        Converter<Object> converter = parser.compile(root, null);
        assertNotNull(converter, "When converterMap is null, compile should still return a converter");
        Context actualContext = ((ContextAware) converter).getContext();
        assertEquals(context, actualContext, "Context must be propagated even with null map");
    }

    /**
     * ---------- Complex node compilation ----------
     */
    @Test
    @DisplayName("Compile a composite node with several children")
    void compileCompositeNode() throws Exception {
        // Build a pattern that yields a composite node: message, literal " - ", level
        Parser<Object> parser = new Parser<>("%msg - %level");
        parser.setContext(context);
        // this will be a CompositeNode internally
        Node composite = parser.parse();
        Converter<Object> converter = parser.compile(composite, Collections.emptyMap());
        assertNotNull(converter, "Composite node compilation should produce a non‑null converter");
        Context actualContext = ((ContextAware) converter).getContext();
        assertEquals(context, actualContext, "Context must be propagated");
    }

    /**
     * ---------- Custom converter class errors ----------
     */
//     @Test
//     @DisplayName("Faulty converter (exception in constructor) → ScanException")
//     void faultyConverterThrowsScanException() {
//         Parser<Object> parser = new Parser<>("hello%replace");
//         parser.setContext(context);
//         // pattern contains %replace which will be looked up
//         Node root = parser.parse();
//         Map<String, String> map = Map.of("replace", FaultyConverter.class.getName());
//         ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "FaultyConverter should cause ScanException");
//         assertTrue(ex.getCause() instanceof IllegalStateException, "Root cause should be the exception thrown from the constructor");
//     }

    /**
     * ---------- Syntax errors ----------
     */
//     @Test
//     @DisplayName("Missing right parenthesis → ScanException with MISSING_RIGHT_PARENTHESIS")
//     void missingRightParenthesis() {
//         // Pattern with an opening '(' but no closing ')'
//         Parser<Object> parser = new Parser<>("%replace(%msg");
//         parser.setContext(context);
//         // parsing itself will already detect the syntax error; we need to catch it
//         ScanException ex = assertThrows(ScanException.class, parser::parse, "Missing right parenthesis should cause ScanException during parsing");
//         assertTrue(ex.getMessage().contains(Parser.MISSING_RIGHT_PARENTHESIS), "Exception message should contain the MISSING_RIGHT_PARENTHESIS URL");
//     }
}