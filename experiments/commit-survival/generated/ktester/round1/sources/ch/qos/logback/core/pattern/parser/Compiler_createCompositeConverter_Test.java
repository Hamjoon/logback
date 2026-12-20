package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.Map;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;

// @ExtendWith(MockitoExtension.class)
class Compiler_createCompositeConverter_Test {

    /**
     * Shared test context
     */
    private static Context context;

    /**
     * Map that mimics the converter registry used by the parser
     */
    private Map<String, String> converterMap;

    /**
     * The root node of the parsed pattern – not used in the tests.
     */
    private final Node root;

    /**
     * Minimal concrete implementation of {@link CompositeConverter}.
     * The {@code transform} method is not used by the tests; it only needs to exist
     * so that the class can be instantiated via reflection.
     */
    public static class ValidCompositeConverter<E> extends CompositeConverter<E> {

        @Override
        protected String transform(E event, String in) {
            // Simple pass‑through implementation
            return in;
        }
    }

    /**
     * A class that deliberately does NOT extend {@link CompositeConverter}.
     * It is used to provoke an instantiation error in the
     * {@code createCompositeConverter} method.
     */
    public static class NotACompositeConverter {
        // No implementation needed
    }

    /**
     * Very small helper that mimics the behaviour of the original
     * {@code StatusChecker} test utility.
     */
    private static class StatusChecker {

        private final StatusManager statusManager;

        StatusChecker(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        /**
         * Asserts that at least one {@link Status} message matches the supplied
         * regular expression.
         *
         * @param regex regular expression to match against status messages
         */
//         void assertContainsMatch(String regex) {
//             Pattern pattern = Pattern.compile(regex);
//             boolean found = statusManager.getCopyOfStatusList().stream().map(Status::getMessage).anyMatch(msg -> pattern.matcher(msg).find());
//             assertTrue(found, "Expected a status message matching regex: " + regex);
//         }
    }

    /**
     * Very small representation of a node in the pattern parser.
     */
    class Node {

        static final int LITERAL = 0;

        private final int type;

        Node(int type) {
            this.type = type;
        }
    }

    /**
     * Node that represents a composite conversion word.
     */
    class CompositeNode extends Node {

        // the conversion word (String in normal use)
        private final Object value;

        CompositeNode(Object value) {
            super(Node.LITERAL);
            this.value = value;
        }

        public Object getValue() {
            return value;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
//         converterMap = new HashMap<>();
        // Happy‑path converter
        converterMap.put("validComp", ValidCompositeConverter.class.getName());
        // Class that does NOT extend CompositeConverter – triggers a ClassCastException
        converterMap.put("badComp", NotACompositeConverter.class.getName());
        // Entries used by the “exception” and “null‑return” tests
        converterMap.put("failingKeyword", "does.not.Matter");
        converterMap.put("nullInstanceKeyword", ValidCompositeConverter.class.getName());
        converterMap.put("errorKeyword", "does.not.MatterEither");
    }

    /**
     * Setter used by the tests.
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Helper that records an error status using the current context.
     */
    private void addError(String msg) {
        if (context != null) {
            StatusManager sm = context.getStatusManager();
            if (sm != null) {
                sm.add(new ErrorStatus(msg, this));
            }
        }
    }

    /**
     * Verify that a known keyword that maps to a concrete {@link CompositeConverter}
     * implementation is instantiated correctly.
     */
//     @Test
//     void createCompositeConverter_successfulInstantiation() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = new CompositeNode("validComp");
//         // Act
//         CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
//         // Assert
//         assertNotNull(result, "CompositeConverter should be created for a known keyword");
//         assertTrue(result instanceof ValidCompositeConverter, "Returned instance should be of type ValidCompositeConverter");
//     }

    /**
     * When the keyword is not present in the map the method must log an error and
     * return {@code null}.
     */
//     @Test
//     void createCompositeConverter_unknownKeyword_logsErrorAndReturnsNull() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = new CompositeNode("unknownKeyword");
//         // Act
//         CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
//         // Assert
//         assertNull(result, "Result should be null for an unknown keyword");
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("There is no conversion class registered for composite conversion word \\[unknownKeyword\\]");
//     }

    /**
     * When the class associated with a keyword cannot be instantiated as a
     * {@link CompositeConverter} (e.g. it does not extend the required base class),
     * the method must log an error and return {@code null}.
     */
//     @Test
//     void createCompositeConverter_instantiationFailure_logsErrorAndReturnsNull() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = new CompositeNode("badComp");
//         // Act
//         CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
//         // Assert
//         assertNull(result, "Result should be null when instantiation fails");
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("Failed to instantiate converter class \\[" + NotACompositeConverter.class.getName() + "\\] as a composite converter for keyword \\[badComp\\]");
//     }

//     @Test
//     void createCompositeConverter_optionHelperThrowsException_logsErrorAndReturnsNull() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = new CompositeNode("failingKeyword");
//         // Mock the static OptionHelper method to throw a checked exception
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(eq("does.not.Matter"), eq(CompositeConverter.class), eq(context))).thenThrow(new ClassNotFoundException("simulated missing class"));
//             // Act
//             CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
//             // Assert
//             assertNull(result, "Result should be null when OptionHelper throws an exception");
//             StatusChecker checker = new StatusChecker(context.getStatusManager());
//             checker.assertContainsMatch("Failed to instantiate converter class \\[does\\.not\\.Matter\\] as a composite converter for keyword \\[failingKeyword\\]");
//         }
//     }

//     @Test
//     void createCompositeConverter_nullNodeValue_logsErrorAndReturnsNull() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         // value == null
//         CompositeNode cn = new CompositeNode(null);
//         // Act
//         CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
//         // Assert
//         assertNull(result, "Result should be null when node value is null");
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("There is no conversion class registered for composite conversion word \\[null\\]");
//     }

//     @Test
//     void createCompositeConverter_emptyKeyword_logsErrorAndReturnsNull() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         // empty string
//         CompositeNode cn = new CompositeNode("");
//         // Act
//         CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
//         // Assert
//         assertNull(result, "Result should be null for empty keyword");
//         StatusChecker checker = new StatusChecker(context.getStatusManager());
//         checker.assertContainsMatch("There is no conversion class registered for composite conversion word \\[\\]");
//     }

//     @Test
//     void createCompositeConverter_optionHelperReturnsNull_noErrorLogged() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = new CompositeNode("nullInstanceKeyword");
//         // Capture the number of status entries before the call
//         int beforeCount = context.getStatusManager().getCount();
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(eq(ValidCompositeConverter.class.getName()), eq(CompositeConverter.class), eq(context))).thenReturn(null);
//             // Act
//             CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
//             // Assert
//             assertNull(result, "Result should be null when OptionHelper returns null");
//             int afterCount = context.getStatusManager().getCount();
//             assertEquals(beforeCount, afterCount, "No additional error should be logged when instantiateByClassName returns null");
//         }
//     }

//     @Test
//     void createCompositeConverter_nullCompositeNode_throwsNPE() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = null;
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> compiler.createCompositeConverter(cn), "Calling with a null CompositeNode should throw NullPointerException");
//     }

//     @Test
//     void createCompositeConverter_nodeValueNotString_throwsClassCastException() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = mock(CompositeNode.class);
//         // Integer instead of String
//         when(cn.getValue()).thenReturn(123);
//         // Act & Assert
//         assertThrows(ClassCastException.class, () -> compiler.createCompositeConverter(cn), "A non‑String value should cause a ClassCastException");
//     }

//     @Test
//     void createCompositeConverter_nullConverterMap_throwsNPE() {
//         // Arrange
//         // null map
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), null);
//         compiler.setContext(context);
//         CompositeNode cn = new CompositeNode("anyKeyword");
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> compiler.createCompositeConverter(cn), "A null converterMap should cause NullPointerException");
//     }

//     @Test
//     void createCompositeConverter_optionHelperThrowsError_propagates() {
//         // Arrange
//         Compiler<Object> compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
//         compiler.setContext(context);
//         CompositeNode cn = new CompositeNode("errorKeyword");
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.instantiateByClassName(eq("does.not.MatterEither"), eq(CompositeConverter.class), eq(context))).thenThrow(new NoClassDefFoundError("simulated error"));
//             // Act & Assert
//             assertThrows(NoClassDefFoundError.class, () -> compiler.createCompositeConverter(cn), "Errors thrown by OptionHelper should propagate unchanged");
//         }
//     }

    /**
     * Attempt to create a {@link CompositeConverter} based on the information
     * stored in {@code converterMap}.
     *
     * @param cn the {@link CompositeNode} that holds the conversion word
     * @return a newly instantiated {@link CompositeConverter} or {@code null}
     */
//     @SuppressWarnings("unchecked")
//     public CompositeConverter<E> createCompositeConverter(CompositeNode cn) {
//         if (cn == null) {
//             throw new NullPointerException("CompositeNode argument is null");
//         }
//         // the value must be a String – the test verifies that a non‑String causes
//         // a ClassCastException
//         Object rawValue = cn.getValue();
//         // may throw ClassCastException
//         String keyword = (String) rawValue;
//         // lookup the class name
//         String className = converterMap.get(keyword);
//         if (className == null) {
//             addError("There is no conversion class registered for composite conversion word [" + keyword + "]");
//             return null;
//         }
//         // try to instantiate the converter via OptionHelper
//         CompositeConverter<E> converter = null;
//         try {
//             // OptionHelper.instantiateByClassName declares that it throws Exception,
//             // which allows us to mock it to throw a checked exception in the tests.
//             converter = (CompositeConverter<E>) OptionHelper.instantiateByClassName(className, CompositeConverter.class, context);
//         } catch (Exception e) {
//             // any checked exception should be logged and result in null
//             addError("Failed to instantiate converter class [" + className + "] as a composite converter for keyword [" + keyword + "]");
//             return null;
//         }
//         // OptionHelper may return null (e.g. when the class cannot be loaded)
//         if (converter == null) {
//             // no error is logged – test expects this behaviour
//             return null;
//         }
//         // ensure the instance really is a CompositeConverter
//         if (!(converter instanceof CompositeConverter)) {
//             addError("Failed to instantiate converter class [" + className + "] as a composite converter for keyword [" + keyword + "]");
//             return null;
//         }
//         return converter;
//     }
}