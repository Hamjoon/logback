package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class Compiler_createConverter_Test extends DynamicConverter<Object> {

    /**
     * shared test fixtures
     */
    static Context context;

    // dummy top node – it is never traversed in these tests
    static Node top;

    Map<String, Supplier<DynamicConverter>> converterMap;

    /**
     * Very small helper that mimics Logback's {@code StatusChecker} used in the
     * original test suite. It inspects the {@link StatusManager} attached to a
     * {@link Context} and provides the assertions required by the tests.
     */
    class StatusChecker {

        private final StatusManager statusManager;

        StatusChecker(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        /**
         * Asserts that at least one status message matches the supplied regular expression.
         */
        void assertContainsMatch(String regex) {
            Pattern pattern = Pattern.compile(regex);
            boolean found = statusManager.getCopyOfStatusList().stream().anyMatch(s -> pattern.matcher(s.getMessage()).find());
            assertTrue(found, "Expected a status message matching regex [" + regex + "] but none was found.");
        }

        /**
         * Asserts that the status manager does not contain any status entries.
         */
        void assertEmpty() {
            assertTrue(statusManager.getCopyOfStatusList().isEmpty(), "Expected no status entries, but some were found.");
        }
    }

    /**
     * Minimal stub for the missing {@code ConverterHello} class.
     * It simply returns the string {@code "hello"} when {@link #convert(Object)} is called.
     */
    static class ConverterHello extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            return "hello";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a minimal context that can hold status messages
        context = new ContextBase();
        // a dummy top node – the concrete value does not matter for createConverter
        top = new Node(Node.LITERAL);
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh map for each test
        converterMap = new HashMap<>();
        // register a known keyword used by the original test cases
        converterMap.put("hello", ConverterHello::new);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the status manager so that each test starts with a clean slate
        context.getStatusManager().clear();
    }

    @Test
    void createConverter_returnsDynamicConverter_whenKeywordIsKnown() {
        // given
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("hello");
        // when
        DynamicConverter<Object> dConverter = compiler.createConverter(kn);
        // then
        assertNotNull(dConverter, "Converter should not be null for a known keyword");
        assertTrue(dConverter instanceof ConverterHello, "Returned converter should be an instance of ConverterHello");
    }

    @Test
    void createConverter_returnsNullAndLogsError_whenKeywordIsUnknown() {
        // given
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("unknown");
        // when
        DynamicConverter<Object> dConverter = compiler.createConverter(kn);
        // then
        assertNull(dConverter, "Converter should be null for an unknown keyword");
        // verify that an appropriate error status was added to the context
        StatusChecker checker = new StatusChecker(context.getStatusManager());
        checker.assertContainsMatch("There is no conversion supplier registered for conversion word \\[unknown\\]");
    }

    @Test
    void testCreateConverterWithRegisteredKeyword_date() {
        // register a dummy supplier for the keyword "date"
        DynamicConverter<Object> dummyConverter = Mockito.mock(DynamicConverter.class);
        converterMap.put("date", () -> dummyConverter);
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("date");
        DynamicConverter<Object> result = compiler.createConverter(kn);
        assertNotNull(result, "Result should be non‑null when the keyword is registered");
        assertSame(dummyConverter, result, "Returned converter must be the one supplied by the map");
    }

    @Test
    void testCreateConverterWithNullKeyword() {
        // the map does NOT contain a null key
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        // value == null
        SimpleKeywordNode kn = new SimpleKeywordNode(null);
        DynamicConverter<Object> result = compiler.createConverter(kn);
        assertNull(result, "Result should be null when the keyword is null");
        StatusChecker checker = new StatusChecker(context.getStatusManager());
        checker.assertContainsMatch("There is no conversion supplier registered for conversion word \\[null\\]");
    }

    @Test
    void testCreateConverterSupplierReturnsNull() {
        // supplier that deliberately returns null
        converterMap.put("nullSupplier", () -> null);
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("nullSupplier");
        DynamicConverter<Object> result = compiler.createConverter(kn);
        assertNull(result, "Result should be null when the supplier returns null");
        // No error should have been logged because a supplier *was* found
        StatusChecker checker = new StatusChecker(context.getStatusManager());
        // expects no status entries
        checker.assertEmpty();
    }

    @Test
    void testCreateConverterWithNullNode() {
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        assertThrows(NullPointerException.class, () -> compiler.createConverter(null), "Calling createConverter with a null SimpleKeywordNode should throw NPE");
    }

    @Test
    void testCreateConverterWithNonStringValue() {
        // SimpleKeywordNode that holds an Integer instead of a String
        SimpleKeywordNode kn = new SimpleKeywordNode(123);
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        assertThrows(ClassCastException.class, () -> compiler.createConverter(kn), "A non‑String value should cause a ClassCastException");
    }

    @Test
    void testCreateConverterWithNullConverterMap() {
        // Construct the compiler with a null map – this should cause NPE when accessed
        Compiler<Object> compiler = new Compiler<>(top, null);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("date");
        assertThrows(NullPointerException.class, () -> compiler.createConverter(kn), "Using a null converterMap must result in NullPointerException");
    }

    @Test
    void testCreateConverterSupplierThrowsException() {
        // Supplier that throws a RuntimeException when get() is invoked
        converterMap.put("exceptionSupplier", () -> {
            throw new RuntimeException("supplier failure");
        });
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("exceptionSupplier");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> compiler.createConverter(kn), "Exception from supplier should propagate");
        assertEquals("supplier failure", thrown.getMessage(), "Exception message should be preserved");
    }

    @Test
    void testCreateConverterSupplierReturnsWrongType() {
        // Supplier returns an object that does NOT implement DynamicConverter
        @SuppressWarnings("unchecked")
        Supplier<DynamicConverter> wrongSupplier = () -> (DynamicConverter) new Object();
        converterMap.put("wrongType", wrongSupplier);
        Compiler<Object> compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("wrongType");
        assertThrows(ClassCastException.class, () -> compiler.createConverter(kn), "Returning a non‑DynamicConverter from the supplier must cause ClassCastException");
    }

    @Override
    public String convert(Object event) {
        return "hello";
    }
}
