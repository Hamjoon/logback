package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.util.OptionHelper;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
// <-- added import
// import ch.qos.logback.core.pattern.IdentityConverter;
// <-- added import
// <-- added import
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Compiler_createConverter_Test {

    private ContextBase context;

    /**
     * Simple {@link DynamicConverter} implementation used for the success cases.
     */
    public static class TestDynamicConverter<E> extends DynamicConverter<E> {

        @Override
        public String convert(E event) {
            return "test";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for each test so that status messages do not leak between tests.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the context to aid garbage collection.
        context = null;
    }

    /**
     * Creates a {@link Compiler} instance with the supplied map.
     */
    private Compiler<Object> compilerWithMap(Map<String, String> map) {
        // The top node is irrelevant for these tests – we can use a dummy literal node.
        Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), map);
        compiler.setContext(context);
        return compiler;
    }

    /**
     * Retrieves the list of error messages recorded in the context.
     */
    private List<Status> errorStatuses() {
        return context.getStatusManager().getCopyOfStatusList();
    }

    /**
     * Verify that a registered keyword results in a properly instantiated {@link DynamicConverter}.
     */
    @Test
    void createConverter_successfulInstantiation() {
        // GIVEN
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("testKeyword", TestDynamicConverter.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode keywordNode = new SimpleKeywordNode("testKeyword");
        // WHEN
        DynamicConverter<Object> converter = compiler.createConverter(keywordNode);
        // THEN
        assertNotNull(converter, "Converter should not be null for a known keyword");
        assertTrue(converter instanceof TestDynamicConverter, "Converter should be an instance of the registered TestDynamicConverter class");
        // No error should have been recorded.
        assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be present for successful instantiation");
    }

    /**
     * Verify that a missing keyword results in {@code null} and an appropriate error status.
     */
    @Test
    void createConverter_unknownKeyword() {
        // GIVEN
        // empty map, keyword not registered
        Map<String, String> converterMap = new HashMap<>();
        Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode unknownNode = new SimpleKeywordNode("unknownKeyword");
        // WHEN
        DynamicConverter<Object> converter = compiler.createConverter(unknownNode);
        // THEN
        assertNull(converter, "Converter should be null when the keyword is not registered");
        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertFalse(errors.isEmpty(), "An error status should be recorded for an unknown keyword");
        boolean containsExpectedMessage = errors.stream().anyMatch(s -> s.getMessage().contains("There is no conversion class registered"));
        assertTrue(containsExpectedMessage, "Error message should mention that there is no conversion class registered");
    }

    /**
     * Verify that a class that Compiler_createConverter_Test{@link DynamicConverter}
     * results in {@code null} and an appropriate error status.
     */
    @Test
    void createConverter_instantiationFailure() {
        // GIVEN
        Map<String, String> converterMap = new HashMap<>();
        // java.lang.String is a concrete class but does NOT implement DynamicConverter,
        // causing a ClassCastException inside createConverter.
        converterMap.put("badKeyword", String.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode badNode = new SimpleKeywordNode("badKeyword");
        // WHEN
        DynamicConverter<Object> converter = compiler.createConverter(badNode);
        // THEN
        assertNull(converter, "Converter should be null when instantiation fails");
        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertFalse(errors.isEmpty(), "An error status should be recorded for instantiation failure");
        boolean containsExpectedMessage = errors.stream().anyMatch(s -> s.getMessage().contains("Failed to instantiate converter class"));
        assertTrue(containsExpectedMessage, "Error message should mention failure to instantiate the converter class");
    }

    /* --------------------------------------------------------------
     *  1. Successful instantiation (keyword present, OptionHelper works)
     * -------------------------------------------------------------- */
//     @Test
//     void createConverter_successfulInstantiation_registeredKeyword() {
//         // GIVEN
//         Map<String, String> map = new HashMap<>();
//         map.put("date", IdentityConverter.class.getName());
//         Compiler<Object> compiler = compilerWithMap(map);
//         SimpleKeywordNode node = new SimpleKeywordNode("date");
//         // WHEN
//         DynamicConverter<Object> converter = compiler.createConverter(node);
//         // THEN
//         assertNotNull(converter, "Converter must not be null for a registered keyword");
//         assertTrue(converter instanceof IdentityConverter, "Converter should be an instance of IdentityConverter");
//         assertTrue(errorStatuses().isEmpty(), "No error should be recorded when instantiation succeeds");
//     }

    /* --------------------------------------------------------------
     *  2. Successful instantiation when the keyword is an empty string
     * -------------------------------------------------------------- */
//     @Test
//     void createConverter_successfulInstantiation_emptyKeyword() {
//         // GIVEN
//         Map<String, String> map = new HashMap<>();
//         map.put("", IdentityConverter.class.getName());
//         Compiler<Object> compiler = compilerWithMap(map);
//         SimpleKeywordNode node = new SimpleKeywordNode("");
//         // WHEN
//         DynamicConverter<Object> converter = compiler.createConverter(node);
//         // THEN
//         assertNotNull(converter, "Converter must not be null for an empty‑string keyword");
//         assertTrue(converter instanceof IdentityConverter, "Converter should be an instance of IdentityConverter");
//         assertTrue(errorStatuses().isEmpty(), "No error should be recorded for successful empty‑string keyword handling");
//     }

    /* --------------------------------------------------------------
     *  4. Keyword node value is null – treated like missing keyword
     * -------------------------------------------------------------- */
//     @Test
//     void createConverter_keywordNodeValueNull() {
//         // GIVEN
//         Map<String, String> map = new HashMap<>();
//         map.put("null", IdentityConverter.class.getName());
//         Compiler<Object> compiler = compilerWithMap(map);
//         // value == null
//         SimpleKeywordNode node = new SimpleKeywordNode(null);
//         // WHEN
//         DynamicConverter<Object> converter = compiler.createConverter(node);
//         // THEN
//         assertNull(converter, "Converter must be null when node value is null");
//         List<Status> errors = errorStatuses();
//         assertFalse(errors.isEmpty(), "An error status should be recorded");
//         assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("There is no conversion class registered")), "Error message must mention missing conversion class for null keyword");
//     }

    /* --------------------------------------------------------------
     *  5. Instantiation throws a checked exception (ClassNotFoundException)
     * -------------------------------------------------------------- */
//     @Test
//     void createConverter_instantiationThrowsCheckedException() {
//         // GIVEN
//         Map<String, String> map = new HashMap<>();
//         // class name is irrelevant – we mock the helper
//         map.put("level", IdentityConverter.class.getName());
//         Compiler<Object> compiler = compilerWithMap(map);
//         SimpleKeywordNode node = new SimpleKeywordNode("level");
//         // Mock static OptionHelper.instantiateByClassName to throw ClassNotFoundException
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(eq(IdentityConverter.class.getName()), eq(DynamicConverter.class), eq(context))).thenThrow(new ClassNotFoundException("class not found"));
//             // WHEN
//             DynamicConverter<Object> converter = compiler.createConverter(node);
//             // THEN
//             assertNull(converter, "Converter must be null when instantiation fails");
//             List<Status> errors = errorStatuses();
//             assertFalse(errors.isEmpty(), "An error status should be recorded");
//             assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("Failed to instantiate converter class")), "Error message must mention failure to instantiate the converter class");
//         }
//     }

    /* --------------------------------------------------------------
     *  6. Instantiation throws an Error (NoClassDefFoundError) – should propagate
     * -------------------------------------------------------------- */
//     @Test
//     void createConverter_instantiationThrowsError_propagates() {
//         // GIVEN
//         Map<String, String> map = new HashMap<>();
//         map.put("level", IdentityConverter.class.getName());
//         Compiler<Object> compiler = compilerWithMap(map);
//         SimpleKeywordNode node = new SimpleKeywordNode("level");
//         // Mock to throw an Error
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(eq(IdentityConverter.class.getName()), eq(DynamicConverter.class), eq(context))).thenThrow(new NoClassDefFoundError("definition not found"));
//             // WHEN / THEN
//             assertThrows(NoClassDefFoundError.class, () -> compiler.createConverter(node), "NoClassDefFoundError should propagate out of createConverter");
//         }
//     }

    /* --------------------------------------------------------------
     *  7. Converter class does NOT implement DynamicConverter (ClassCastException)
     * -------------------------------------------------------------- */
    @Test
    void createConverter_classCastExceptionDuringCast() {
        // GIVEN
        Map<String, String> map = new HashMap<>();
        map.put("literal", LiteralConverter.class.getName());
        Compiler<Object> compiler = compilerWithMap(map);
        SimpleKeywordNode node = new SimpleKeywordNode("literal");
        // Mock OptionHelper to return a LiteralConverter instance (which does not extend DynamicConverter)
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(LiteralConverter.class.getName()), eq(DynamicConverter.class), eq(context))).thenReturn(// LiteralConverter requires a String argument
            new LiteralConverter<Object>(""));
            // WHEN
            DynamicConverter<Object> converter = compiler.createConverter(node);
            // THEN
            assertNull(converter, "Converter must be null when the instantiated class cannot be cast");
            List<Status> errors = errorStatuses();
            assertFalse(errors.isEmpty(), "An error status should be recorded");
            assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("Failed to instantiate converter class")), "Error message must mention failure to instantiate (ClassCastException)");
        }
    }

    /* --------------------------------------------------------------
     *  8. Null SimpleKeywordNode argument – expect NullPointerException
     * -------------------------------------------------------------- */
//     @Test
//     void createConverter_nullKeywordNode_throwsNPE() {
//         // GIVEN
//         Map<String, String> map = new HashMap<>();
//         map.put("date", IdentityConverter.class.getName());
//         Compiler<Object> compiler = compilerWithMap(map);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> compiler.createConverter(null), "Passing a null SimpleKeywordNode should result in NPE");
//     }

    /* --------------------------------------------------------------
     *  9. Keyword node value is not a String – expect ClassCastException
     * -------------------------------------------------------------- */
//     @Test
//     void createConverter_keywordNodeValueNotString_throwsClassCastException() {
//         // GIVEN
//         Map<String, String> map = new HashMap<>();
//         map.put("123", IdentityConverter.class.getName());
//         Compiler<Object> compiler = compilerWithMap(map);
//         // Construct a normal node and then replace its internal value with an Integer
//         SimpleKeywordNode node = new SimpleKeywordNode("dummy");
//         Field valueField = Node.class.getDeclaredField("value");
//         valueField.setAccessible(true);
//         // now the node holds a non‑String value
//         valueField.set(node, 123);
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> compiler.createConverter(node), "Non‑String keyword value should cause ClassCastException");
//     }

    /* --------------------------------------------------------------
     * 10. Null converterMap – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void createConverter_nullConverterMap_throwsNPE() {
        // GIVEN
        Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), null);
        compiler.setContext(context);
        SimpleKeywordNode node = new SimpleKeywordNode("date");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> compiler.createConverter(node), "Null converterMap should cause NPE when accessed");
    }
}