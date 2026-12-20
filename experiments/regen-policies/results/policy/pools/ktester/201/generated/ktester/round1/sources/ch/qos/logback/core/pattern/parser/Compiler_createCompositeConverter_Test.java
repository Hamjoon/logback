package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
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

@ExtendWith(MockitoExtension.class)
class Compiler_createCompositeConverter_Test {

    private static final String VALID_KEYWORD = "valid";

    private static final String INVALID_KEYWORD = "invalid";

    private static final String MISSING_KEYWORD = "missing";

    private Compiler<Object> compiler;

    private Map<String, Supplier<DynamicConverter>> converterMap;

    private Context context;

    /**
     * Minimal concrete {@link CompositeConverter} used for the successful path.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public String transform(Object event, String in) {
            // simple pass‑through – not used in the tests
            return in;
        }

        @Override
        public void start() {
            // nothing to start
        }

        @Override
        public void stop() {
            // nothing to stop
        }
    }

    /**
     * Very small helper that mimics the original Logback test utility
     * {@code ch.qos.logback.core.status.testUtil.StatusChecker}.
     */
    private static class StatusChecker {

        private final StatusManager statusManager;

        StatusChecker(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        void assertContainsMatchCount(String regex, int expected) {
            long actual = statusManager.getCopyOfStatusList().stream().filter(s -> s.getMessage().matches(regex)).count();
            assertEquals(expected, actual, "Expected " + expected + " status messages matching \"" + regex + "\" but found " + actual);
        }

        void assertContainsMatch(String regex) {
            boolean found = statusManager.getCopyOfStatusList().stream().anyMatch(s -> s.getMessage().matches(regex));
            assertTrue(found, "Expected at least one status message matching \"" + regex + "\"");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a dummy top node – it will never be traversed in these tests
        Node top = new Node(Node.LITERAL, "dummy");
        converterMap = new HashMap<>();
        context = new ContextBase();
        compiler = new Compiler<>(top, converterMap);
        compiler.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear status manager between tests
        context.getStatusManager().clear();
    }

    @Test
    void createCompositeConverter_returnsCompositeWhenSupplierProvidesOne() {
        // arrange
        TestCompositeConverter expected = new TestCompositeConverter();
        Supplier<DynamicConverter> supplier = () -> expected;
        converterMap.put(VALID_KEYWORD, supplier);
        CompositeNode cn = new CompositeNode(VALID_KEYWORD);
        // act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // assert
        assertNotNull(result, "Result should not be null when a proper CompositeConverter is supplied");
        assertSame(expected, result, "Returned instance must be the one supplied by the map");
        // no error should be recorded
        new StatusChecker(context.getStatusManager()).assertContainsMatchCount(".*", 0);
    }

    @Test
    void createCompositeConverter_returnsNullAndLogsErrorWhenSupplierReturnsNonComposite() {
        // arrange: supplier returns a plain DynamicConverter (not a CompositeConverter)
        DynamicConverter<Object> nonComposite = new DynamicConverter<Object>() {

            @Override
            public String convert(Object event) {
                return "";
            }

            @Override
            public void start() {
                // nothing
            }

            @Override
            public void stop() {
                // nothing
            }
        };
        converterMap.put(INVALID_KEYWORD, () -> nonComposite);
        CompositeNode cn = new CompositeNode(INVALID_KEYWORD);
        // act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // assert
        assertNull(result, "Result should be null when the supplied converter cannot be cast to CompositeConverter");
        new StatusChecker(context.getStatusManager()).assertContainsMatch("\\[invalid] is not a valid conversion word|Failed to cast as CompositeConverter");
    }

    @Test
    void createCompositeConverter_returnsNullAndLogsErrorWhenKeywordMissing() {
        // No entry for MISSING_KEYWORD in the map
        CompositeNode cn = new CompositeNode(MISSING_KEYWORD);
        // act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // assert
        assertNull(result, "Result should be null when the keyword is not present in the converter map");
        new StatusChecker(context.getStatusManager()).assertContainsMatch("There is no conversion class registered for composite conversion word \\[missing\\]");
    }

    @Test
    void createCompositeConverter_nullCompositeNode_throwsNullPointerException() {
        // act & assert
        assertThrows(NullPointerException.class, () -> compiler.createCompositeConverter(null), "Passing null should result in a NullPointerException");
    }

//     @Test
//     void createCompositeConverter_nonStringValue_throwsClassCastException() {
//         // arrange: mock a CompositeNode whose getValue() returns an Integer
//         CompositeNode cn = mock(CompositeNode.class);
//         when(cn.getValue()).thenReturn(12345);
//         // act & assert
//         assertThrows(ClassCastException.class, () -> compiler.createCompositeConverter(cn), "A non‑String value should cause a ClassCastException");
//     }

    @Test
    void createCompositeConverter_supplierReturnsNull_returnsNullWithoutError() {
        // arrange: supplier that returns null
        converterMap.put("nullReturn", () -> null);
        CompositeNode cn = new CompositeNode("nullReturn");
        // act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // assert
        assertNull(result, "Result should be null when the supplier returns null");
        // No error status should be added because no exception occurs
        new StatusChecker(context.getStatusManager()).assertContainsMatchCount(".*", 0);
    }

    @Test
    void createCompositeConverter_supplierThrowsUncheckedException_propagatesException() {
        // arrange: supplier that throws IllegalStateException
        Supplier<DynamicConverter> explodingSupplier = () -> {
            throw new IllegalStateException("boom");
        };
        converterMap.put("exploding", explodingSupplier);
        CompositeNode cn = new CompositeNode("exploding");
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> compiler.createCompositeConverter(cn), "Unchecked exception from supplier should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void createCompositeConverter_emptyKeywordWithValidSupplier_returnsComposite() {
        // arrange: supplier for empty string keyword
        TestCompositeConverter expected = new TestCompositeConverter();
        converterMap.put("", () -> expected);
        CompositeNode cn = new CompositeNode("");
        // act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // assert
        assertNotNull(result, "Result should not be null for empty keyword with valid supplier");
        assertSame(expected, result, "Returned instance must match the supplied CompositeConverter");
        new StatusChecker(context.getStatusManager()).assertContainsMatchCount(".*", 0);
    }

    @Test
    void createCompositeConverter_nullConverterMap_throwsNullPointerException() {
        // arrange: construct a Compiler with a null converterMap
        Node top = new Node(Node.LITERAL, "dummy");
        Compiler<Object> compilerWithNullMap = new Compiler<>(top, null);
        compilerWithNullMap.setContext(context);
        CompositeNode cn = new CompositeNode("any");
        // act & assert
        assertThrows(NullPointerException.class, () -> compilerWithNullMap.createCompositeConverter(cn), "Calling with a null converterMap should result in NullPointerException");
    }
}