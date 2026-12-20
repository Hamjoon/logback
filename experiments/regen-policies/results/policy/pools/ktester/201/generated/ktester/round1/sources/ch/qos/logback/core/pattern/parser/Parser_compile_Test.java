package ch.qos.logback.core.pattern.parser;

import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.HashMap;

import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Parser_compile_Test extends ContextAwareBase {

    private static ContextBase context;
    private static ContextBase sharedContext;

    private final String pattern = null; // not used in the tests

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context instance used by all tests
        context = new ContextBase();
        // reuse the same instance for simplicity
        sharedContext = context;
    }

    @AfterAll
    static void teardownAfterAll() {
        // release the shared Context
        context = null;
        sharedContext = null;
    }

    /**
     * Provides arguments for the {@code compile_validInputs} group.
     */
    private static Stream<Arguments> validInputProvider() {
        // case 1 – empty map
        Map<String, Supplier<DynamicConverter>> emptyMap = new HashMap<>();
        // case 2 – map containing a custom supplier for the "replace" keyword
        @SuppressWarnings("unchecked")
        Supplier<DynamicConverter> replaceSupplier = mock(Supplier.class);
        when(replaceSupplier.get()).thenReturn(mock(DynamicConverter.class));
        Map<String, Supplier<DynamicConverter>> mapWithReplace = new HashMap<>();
        mapWithReplace.put("replace", replaceSupplier);
        return Stream.of(
                Arguments.of("empty map", emptyMap),
                Arguments.of("map with replace supplier", mapWithReplace)
        );
    }

    /**
     * Returns a non‑null mock {@link Node}.
     */
    private static Node mockNonNullNode() {
        Node node = mock(Node.class);
        // the real Compiler does not call any methods on the node during
        // the delegation test, so a plain mock is sufficient.
        return node;
    }

    @Test
    void compile_delegatesToCompiler_andReturnsItsResult() throws Exception {
        // GIVEN – a Parser with a known Context, a simple Node and an
        // empty converter map.
        Parser<Object> parser = new Parser<>("dummyPattern");
        parser.setContext(context);
        Node dummyNode = new Node(Node.LITERAL, "dummyValue");
        Map<String, Supplier<DynamicConverter>> converterMap = new HashMap<>();
        // AND – a mocked Compiler that will be constructed inside the
        // Parser.compile method.
        @SuppressWarnings("unchecked")
        Converter<Object> expectedConverter = mock(Converter.class);
        try (MockedConstruction<Compiler> mocked = mockConstruction(Compiler.class, (mock, ctx) -> {
            when(mock.compile()).thenReturn(expectedConverter);
            // setContext is a void method – we just let it be a no‑op.
            doNothing().when(mock).setContext(any());
        })) {
            // WHEN – the compile method under test is invoked.
            Converter<Object> actual = parser.compile(dummyNode, converterMap);
            // THEN – a Compiler instance must have been created exactly once.
            assertEquals(1, mocked.constructed().size(),
                    "Parser.compile should construct exactly one Compiler");
            Compiler createdCompiler = mocked.constructed().get(0);
            // Verify that the parser's context was handed to the compiler.
            verify(createdCompiler).setContext(context);
            // Verify that the compiler's compile() method was invoked.
            verify(createdCompiler).compile();
            // The result returned by Parser.compile must be the same object
            // that the mocked Compiler.compile() returned.
            assertSame(expectedConverter, actual,
                    "Parser.compile must return the Converter produced by Compiler.compile()");
        }
    }

    @ParameterizedTest(name = "compile_validInputs – {0}")
    @MethodSource("validInputProvider")
    void compile_validInputs(String caseName,
                             Map<String, Supplier<DynamicConverter>> converterMap) throws Exception {
        // GIVEN
        Parser<Object> parser = new Parser<>("pattern");
        parser.setContext(sharedContext);
        Node node = mockNonNullNode();
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        try (MockedConstruction<Compiler> mocked = mockConstruction(Compiler.class, (mock, ctx) -> {
            // Verify that the constructor received the same arguments we passed.
            assertSame(node, ctx.arguments().get(0),
                    "Compiler should receive the supplied Node");
            assertSame(converterMap, ctx.arguments().get(1),
                    "Compiler should receive the supplied converter map");
            when(mock.compile()).thenReturn(mockConverter);
            doNothing().when(mock).setContext(any());
        })) {
            // WHEN
            Converter<Object> result = parser.compile(node, converterMap);
            // THEN – a non‑null Converter must be returned.
            assertNotNull(result, "Parser.compile should return a non‑null Converter");
            assertSame(mockConverter, result,
                    "Returned Converter must be the one produced by Compiler.compile()");
        }
    }

    @Test
    void compile_nullTop_throwsNullPointerException() throws Exception {
        // GIVEN
        Parser<Object> parser = new Parser<>("pattern");
        parser.setContext(sharedContext);
        Map<String, Supplier<DynamicConverter>> emptyMap = new HashMap<>();
        // Mock the Compiler constructor to throw NPE when the first argument is null.
        try (MockedConstruction<Compiler> mocked = mockConstruction(Compiler.class, (mock, ctx) -> {
            if (ctx.arguments().get(0) == null) {
                throw new NullPointerException("top node is null");
            }
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class,
                    () -> parser.compile(null, emptyMap),
                    "Passing a null Node should result in NullPointerException");
        }
    }

    @Test
    void compile_nullConverterMap_throwsNullPointerException() throws Exception {
        // GIVEN
        Parser<Object> parser = new Parser<>("pattern");
        parser.setContext(sharedContext);
        Node node = mockNonNullNode();
        // Mock the Compiler constructor to throw NPE when the second argument is null.
        try (MockedConstruction<Compiler> mocked = mockConstruction(Compiler.class, (mock, ctx) -> {
            if (ctx.arguments().get(1) == null) {
                throw new NullPointerException("converterMap is null");
            }
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class,
                    () -> parser.compile(node, null),
                    "Passing a null converter map should result in NullPointerException");
        }
    }

    @Test
    void compile_contextPropagation_verified() throws Exception {
        // GIVEN – a Parser with a custom Context.
        Parser<Object> parser = new Parser<>("pattern");
        ContextBase customContext = new ContextBase();
        parser.setContext(customContext);
        Node node = mockNonNullNode();
        Map<String, Supplier<DynamicConverter>> emptyMap = new HashMap<>();
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = mock(Converter.class);
        try (MockedConstruction<Compiler> mocked = mockConstruction(Compiler.class, (mock, ctx) -> {
            when(mock.compile()).thenReturn(mockConverter);
            doNothing().when(mock).setContext(any());
        })) {
            // WHEN
            parser.compile(node, emptyMap);
            // THEN – the Compiler must have received the exact same Context instance.
            Compiler created = mocked.constructed().get(0);
            verify(created).setContext(customContext);
        }
    }

    @Test
    void compile_invalidConverterMapSupplier_throwsNullPointerException() throws Exception {
        // GIVEN – a map where the supplier for "replace" is null.
        Map<String, Supplier<DynamicConverter>> badMap = new HashMap<>();
        badMap.put("replace", null);
        Parser<Object> parser = new Parser<>("pattern");
        parser.setContext(sharedContext);
        Node node = mockNonNullNode();
        // The Compiler itself will be mocked; its compile() method will try to
        // use the supplier and therefore we make it throw NPE.
        try (MockedConstruction<Compiler> mocked = mockConstruction(Compiler.class, (mock, ctx) -> {
            when(mock.compile()).thenAnswer(invocation -> {
                @SuppressWarnings("unchecked")
                Map<String, Supplier<DynamicConverter>> map =
                        (Map<String, Supplier<DynamicConverter>>) ctx.arguments().get(1);
                Supplier<DynamicConverter> supplier = map.get("replace");
                // This line will throw NPE because supplier is null.
                return supplier.get();
            });
            doNothing().when(mock).setContext(any());
        })) {
            // WHEN / THEN
            assertThrows(NullPointerException.class,
                    () -> parser.compile(node, badMap),
                    "A null Supplier in the converter map should cause NullPointerException during compilation");
        }
    }
}