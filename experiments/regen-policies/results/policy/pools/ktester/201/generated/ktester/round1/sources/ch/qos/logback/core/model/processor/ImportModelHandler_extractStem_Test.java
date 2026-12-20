package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_extractStem_Test {

    private Context context;

    private ImportModelHandler importModelHandler;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and ImportModelHandler before each test.
        context = new ContextBase();
        importModelHandler = new ImportModelHandler(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        importModelHandler = null;
        context = null;
    }

    /**
     * Supplies all test cases for {@link #testExtractStem(String, String)}.
     *
     * @return a stream of arguments: {@code className}, {@code expectedResult}
     */
    private static Stream<Arguments> provideExtractStemCases() {
        return Stream.of(// Null input – should return null.
        arguments(null, null), // Empty string – no dot, therefore null.
        arguments("", null), // No dot at all – null.
        arguments("MyClass", null), // Standard fully‑qualified name.
        arguments("com.example.MyClass", "MyClass"), // Multiple package levels.
        arguments("org.example.subpkg.InnerClass", "InnerClass"), // Dot at the beginning (no package) – still returns the part after the dot.
        arguments(".MyClass", "MyClass"), // Trailing dot – nothing after the last dot.
        arguments("com.example.", null), // Single dot only.
        arguments(".", null), // Two trailing dots – last dot is at the end.
        arguments("com.example..", null), // Unicode characters in package name – only the suffix matters.
        arguments("com.例子.Class", "Class"));
    }

    @Test
    void testExtractStem_NullInput() {
        assertNull(importModelHandler.extractStem(null));
    }

    @Test
    void testExtractStem_EmptyString() {
        assertNull(importModelHandler.extractStem(""));
    }

    @Test
    void testExtractStem_TrailingDot() {
        assertNull(importModelHandler.extractStem("bla."));
    }

    @Test
    void testExtractStem_SimpleClassName() {
        assertEquals("Foo", importModelHandler.extractStem("bla.Foo"));
    }

    @Test
    void testExtractStem_FullyQualifiedClassName() {
        assertEquals("Foo", importModelHandler.extractStem("com.titi.bla.Foo"));
    }

    @Test
    void testExtractStem_NoPackage() {
        // No dot at all – method should return null according to its contract.
        assertNull(importModelHandler.extractStem("Foo"));
    }

    @Test
    void testExtractStem_MultipleDots() {
        // Only the part after the last dot matters.
        assertEquals("Bar", importModelHandler.extractStem("org.example.Foo.Bar"));
    }

    /**
     * Parameterized test that covers every scenario described in the JSON test
     * specification. The {@code expected} value may be {@code null}; in that case
     * we assert that the method returns {@code null}.
     *
     * @param className the input to {@code extractStem}
     * @param expected  the expected result (may be {@code null})
     */
    @ParameterizedTest(name = "[{index}] extractStem({0}) => {1}")
    @MethodSource("provideExtractStemCases")
    void testExtractStem(String className, String expected) {
        String actual = importModelHandler.extractStem(className);
        if (expected == null) {
            assertNull(actual, () -> "Expected null for input \"" + className + "\" but got \"" + actual + "\"");
        } else {
            assertEquals(expected, actual, () -> "Expected \"" + expected + "\" for input \"" + className + "\" but got \"" + actual + "\"");
        }
    }
}
