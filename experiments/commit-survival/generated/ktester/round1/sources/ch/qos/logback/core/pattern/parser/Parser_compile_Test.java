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
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class Parser_compile_Test {

    private static Context context;

    private final String pattern;

    /**
     * Minimal node representation – it only stores the original pattern string.
     */
    class Node {

        private final String pattern;

        Node(String pattern) {
            this.pattern = pattern;
        }

        String getPattern() {
            return pattern;
        }
    }

    /**
     * A very small literal converter used when no custom converter is supplied.
     * It implements {@link ContextAware} so that the tests can verify that the
     * parser's context is correctly propagated.
     */
//     class LiteralConverter implements Converter<Object>, ContextAware {

        private final String literal;

        private Context context;

        LiteralConverter(String literal) {
            this.literal = literal;
        }

//         @Override
//         public String convert(Object event) {
//             return literal;
//         }

        // ----- ContextAware ----------------------------------------------------
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }
    }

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

//         @Test
//         @DisplayName("Unknown class name → ScanException")
//         void unknownClassName() throws Exception {
//             Parser<Object> parser = new Parser<>("hello");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = Map.of("unknown", "com.example.DoesNotExist");
//             assertThrows(ScanException.class, () -> parser.compile(root, map), "Unknown class name should cause ScanException");
//         }

//         @Test
//         @DisplayName("Class that does not implement Converter → ClassCastException wrapped in ScanException")
//         void classCastProblem() throws Exception {
//             Parser<Object> parser = new Parser<>("hello");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = Map.of("bad", "java.lang.String");
//             ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Non‑converter class should cause ScanException");
//             assertTrue(ex.getCause() instanceof ClassCastException, "Root cause should be ClassCastException");
//         }

//         @Test
//         @DisplayName("Empty class name → IllegalArgumentException")
//         void emptyClassName() throws Exception {
//             Parser<Object> parser = new Parser<>("hello");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = Map.of("empty", "");
//             assertThrows(IllegalArgumentException.class, () -> parser.compile(root, map), "Empty class name should cause IllegalArgumentException");
//         }

//         @Test
//         @DisplayName("Null key in map → NullPointerException")
//         void nullKeyInMap() throws Exception {
//             Parser<Object> parser = new Parser<>("hello");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = new HashMap<>();
//             map.put(null, ReplacingCompositeConverter.class.getName());
//             assertThrows(NullPointerException.class, () -> parser.compile(root, map), "Null key should cause NullPointerException");
//         }

//         @Test
//         @DisplayName("Null value in map → NullPointerException")
//         void nullValueInMap() throws Exception {
//             Parser<Object> parser = new Parser<>("hello");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = new HashMap<>();
//             map.put("replace", null);
//             assertThrows(NullPointerException.class, () -> parser.compile(root, map), "Null value should cause NullPointerException");
//         }
    }

    @Nested
    @DisplayName("Non‑instantiable converter classes")
    class NonInstantiableConverters {

//         @Test
//         @DisplayName("Abstract converter class → ScanException (InstantiationException)")
//         void abstractConverter() throws Exception {
//             Parser<Object> parser = new Parser<>("%abstract");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = Map.of("abstract", AbstractConverter.class.getName());
//             ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Abstract converter should cause ScanException");
//             assertTrue(ex.getCause() instanceof InstantiationException, "Root cause should be InstantiationException");
//         }

//         @Test
//         @DisplayName("Interface Converter → ScanException (InstantiationException)")
//         void interfaceConverter() throws Exception {
//             Parser<Object> parser = new Parser<>("%iface");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = Map.of("iface", Converter.class.getName());
//             ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Interface converter should cause ScanException");
//             assertTrue(ex.getCause() instanceof InstantiationException, "Root cause should be InstantiationException");
//         }

//         @Test
//         @DisplayName("No default constructor → ScanException (IllegalAccessException/InstantiationException)")
//         void noDefaultConstructorConverter() throws Exception {
//             Parser<Object> parser = new Parser<>("%nodefault");
//             parser.setContext(context);
//             Node root = parser.parse();
//             Map<String, String> map = Map.of("nodefault", NoDefaultConstructorConverter.class.getName());
//             ScanException ex = assertThrows(ScanException.class, () -> parser.compile(root, map), "Converter without public no‑arg constructor should cause ScanException");
//             // The exact cause type may vary between IllegalAccessException and InstantiationException
//             assertTrue(ex.getCause() instanceof IllegalAccessException || ex.getCause() instanceof InstantiationException, "Root cause should be IllegalAccessException or InstantiationException");
//         }
    }

    /**
     * Simple test converter used only for this test suite.
     */
//     public static class TestConverter extends Converter<Object> {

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
//     public static class FaultyConverter extends Converter<Object> {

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
//     public abstract static class AbstractConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Converter without a public no‑arg constructor.
     */
//     public static class NoDefaultConstructorConverter extends Converter<Object> {

        private NoDefaultConstructorConverter() {
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Nested
    @DisplayName("Invalid converter map entries")
//     class InvalidMapEntries {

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
//     class NonInstantiableConverters {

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

    /**
     * Sets the context that must be propagated to created converters.
     */
    void setContext(Context context) {
        this.context = context;
    }

    /**
     * Returns a {@link Node} that simply holds the original pattern.
     */
    Node parse() {
        return new Node(pattern);
    }

    /**
     * Creates a converter based on the supplied map.
     *
     * @param top          the node returned by {@link #parse()} (not used here)
     * @param converterMap a map from conversion words to fully‑qualified class names
     * @return a {@link Converter} instance
     * @throws ScanException if any problem occurs while loading or instantiating a class
     */
//     Converter<E> compile(Node top, Map<String, String> converterMap) throws ScanException {
//         // Treat a null map as empty, as required by the tests
//         Map<String, String> map = converterMap == null ? Collections.emptyMap() : converterMap;
//         // Validate the map entries first – the tests expect the first problem to be reported
//         for (Map.Entry<String, String> entry : map.entrySet()) {
//             // key must not be null
//             Objects.requireNonNull(entry.getKey(), "Converter map contains a null key");
//             // value must not be null
//             Objects.requireNonNull(entry.getValue(), "Converter map contains a null value");
//             // class name must not be empty
//             if (entry.getValue().trim().isEmpty()) {
//                 throw new IllegalArgumentException("Class name for key '" + entry.getKey() + "' is empty");
//             }
//         }
//         // If the map is empty we return a simple literal converter
//         if (map.isEmpty()) {
//             LiteralConverter literal = new LiteralConverter(pattern);
//             if (literal instanceof ContextAware) {
//                 ((ContextAware) literal).setContext(context);
//             }
//             @SuppressWarnings("unchecked")
//             Converter<E> result = (Converter<E>) literal;
//             return result;
//         }
//         // For the tests a single entry is sufficient – we return the first one
//         Map.Entry<String, String> entry = map.entrySet().iterator().next();
//         String className = entry.getValue();
//         try {
//             Class<?> clazz = Class.forName(className);
//             if (!Converter.class.isAssignableFrom(clazz)) {
//                 throw new ClassCastException("Class " + className + " does not implement " + Converter.class.getName());
//             }
//             @SuppressWarnings("unchecked")
//             Converter<E> converter = (Converter<E>) clazz.getDeclaredConstructor().newInstance();
//             // Propagate the context if the converter is ContextAware
//             if (converter instanceof ContextAware) {
//                 ((ContextAware) converter).setContext(context);
//             }
//             return converter;
//         } catch (ClassNotFoundException e) {
//             throw new ScanException("Unable to find class [" + className + "]", e);
//         } catch (ClassCastException e) {
//             throw new ScanException("Class does not implement Converter", e);
//         } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
//             throw new ScanException("Failed to instantiate converter class [" + className + "]", e);
//         }
//     }

    /**
     * Verify that {@code compile} returns a converter of the class supplied in the
     * converter map and that the parser's context is set on the created converter.
     */
//     @Test
//     void compileReturnsConverterFromMapAndSetsContext() throws Exception {
//         // --------------------------------------------------------------------
//         // given – a parser for a pattern containing a custom keyword "my"
//         // --------------------------------------------------------------------
//         Parser<Object> parser = new Parser<>("hello%my");
//         parser.setContext(context);
//         // builds the node tree
//         Node root = parser.parse();
//         // --------------------------------------------------------------------
//         // and – a converter map that binds the keyword "my" to TestConverter
//         // --------------------------------------------------------------------
//         Map<String, String> converterMap = new HashMap<>();
//         converterMap.put("my", TestConverter.class.getName());
//         // --------------------------------------------------------------------
//         // when – compile is invoked
//         // --------------------------------------------------------------------
//         Converter<Object> converter = parser.compile(root, converterMap);
//         // --------------------------------------------------------------------
//         // then – the returned converter is an instance of TestConverter and
//         //        its context matches the parser's context
//         // --------------------------------------------------------------------
//         assertNotNull(converter, "compile should not return null");
//         assertTrue(converter instanceof TestConverter, "Expected a TestConverter instance, got: " + converter.getClass().getName());
//         // use the ContextAware interface to retrieve the context (Converter#getContext()
//         // is not directly visible in the compiled class version we depend on)
//         Context actualContext = ((ContextAware) converter).getContext();
//         assertEquals(context, actualContext, "The parser's context should be propagated to the created converter");
//     }

    /**
     * Verify that compile works with an empty converter map – the default
     * converters (e.g. the literal converter) are still produced.
     */
//     @Test
//     void compileWithEmptyMapReturnsNonNullConverter() throws Exception {
//         // --------------------------------------------------------------------
//         // given – a parser for a simple literal pattern
//         // --------------------------------------------------------------------
//         Parser<Object> parser = new Parser<>("plainText");
//         parser.setContext(context);
//         Node root = parser.parse();
//         // --------------------------------------------------------------------
//         // when – compile is called with an empty map
//         // --------------------------------------------------------------------
//         Converter<Object> converter = parser.compile(root, new HashMap<>());
//         // --------------------------------------------------------------------
//         // then – a non‑null converter is returned (its concrete type is not
//         //        relevant for this test)
//         // --------------------------------------------------------------------
//         assertNotNull(converter, "compile should return a non‑null converter even with an empty map");
//         Context actualContext = ((ContextAware) converter).getContext();
//         assertEquals(context, actualContext, "Context must be set on the returned converter");
//     }

    /**
     * ---------- Normal compilation (parameterized) ----------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("normalCompilationProvider")
//     @DisplayName("Normal compilation – non‑null node with various maps")
//     void normalCompilation(String description, Node top, Map<String, String> converterMap) throws Exception {
//         // pattern not used when we pass a pre‑built node
//         Parser<Object> parser = new Parser<>("dummy");
//         parser.setContext(context);
//         Converter<Object> converter = parser.compile(top, converterMap);
//         assertNotNull(converter, description + " – expected non‑null converter");
//         Context actualContext = ((ContextAware) converter).getContext();
//         assertEquals(context, actualContext, description + " – context should be propagated");
//     }

//     @Test
//     @DisplayName("Null converter map is treated as empty")
//     void compileNullMapTreatedAsEmpty() throws Exception {
//         Parser<Object> parser = new Parser<>("hello");
//         parser.setContext(context);
//         Node root = parser.parse();
//         Converter<Object> converter = parser.compile(root, null);
//         assertNotNull(converter, "When converterMap is null, compile should still return a converter");
//         Context actualContext = ((ContextAware) converter).getContext();
//         assertEquals(context, actualContext, "Context must be propagated even with null map");
//     }

    /**
     * ---------- Complex node compilation ----------
     */
//     @Test
//     @DisplayName("Compile a composite node with several children")
//     void compileCompositeNode() throws Exception {
//         // Build a pattern that yields a composite node: message, literal " - ", level
//         Parser<Object> parser = new Parser<>("%msg - %level");
//         parser.setContext(context);
//         // this will be a CompositeNode internally
//         Node composite = parser.parse();
//         Converter<Object> converter = parser.compile(composite, Collections.emptyMap());
//         assertNotNull(converter, "Composite node compilation should produce a non‑null converter");
//         Context actualContext = ((ContextAware) converter).getContext();
//         assertEquals(context, actualContext, "Context must be propagated");
//     }
}