package ch.qos.logback.core.model.processor;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImportModelHandler_extractStem_Test {

    /**
     * Shared Context instance for all tests.
     */
    private static Context sharedContext;

    /**
     * Instance of the class under test.
     */
    private ImportModelHandler handler;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context that can be reused across all test cases.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler before each test to avoid state leakage.
        handler = new ImportModelHandler(sharedContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references; not strictly required but keeps the pattern clear.
        handler = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the shared context.
        sharedContext = null;
    }

    /**
     * Supplies the arguments for {@link #testExtractStem(String, String)}.
     *
     * <p>Each {@link Arguments} entry corresponds to one test case from the
     * specification JSON. The comments describe the purpose of the case.</p>
     *
     * @return a stream of arguments (input, expected output)
     */
    private static Stream<Arguments> extractStemArguments() {
        return Stream.of(// Null input – first null‑check branch.
        Arguments.of((String) null, null), // No dot in the string – second branch returns null.
        Arguments.of("MyClass", null), // Ends with a dot – third branch returns null.
        Arguments.of("com.example.", null), // Typical fully‑qualified name.
        Arguments.of("com.example.MyClass", "MyClass"), // Multiple dots – only the part after the final dot is returned.
        Arguments.of("org.example.subpkg.ClassName", "ClassName"), // Dot at the beginning – substring after the dot is returned.
        Arguments.of(".HiddenClass", "HiddenClass"), // Single dot only – third branch (dot at end) returns null.
        Arguments.of(".", null), // Empty string – no dot, returns null.
        Arguments.of("", null), // Only dots – last dot at end, returns null.
        Arguments.of("...", null), // Dot at both beginning and end – last dot at end, returns null.
        Arguments.of(".Class.", null), // Consecutive dots in package part – ignore empty segment, return after last dot.
        Arguments.of("com..example.Class", "Class"), // Another consecutive‑dot scenario.
        Arguments.of("com.example..Class", "Class"), // Simple name consisting only of digits.
        Arguments.of("com.example.123", "123"), // Leading space before package – dot logic unaffected.
        Arguments.of(" com.example.Class", "Class"));
    }

    @Test
    void testExtractStem_nullAndEdgeCases() {
        // Null input should yield null.
        assertNull(handler.extractStem(null));
        // Empty string and a trailing dot are considered invalid.
        assertNull(handler.extractStem(""));
        assertNull(handler.extractStem("bla."));
    }

    @Test
    void testExtractStem_validClassNames() {
        // Simple class name after a single dot.
        assertEquals("Foo", handler.extractStem("bla.Foo"));
        // Fully‑qualified class name with multiple package levels.
        assertEquals("Foo", handler.extractStem("com.titi.bla.Foo"));
        // Another example to ensure consistency.
        assertEquals("Bar", handler.extractStem("org.example.Bar"));
    }

    /**
     * Parameterized test that covers every scenario from the supplied JSON.
     *
     * @param className the input string passed to {@code extractStem}
     * @param expected  the expected return value (may be {@code null})
     */
    @ParameterizedTest(name = "[{index}] extractStem({0}) ⇒ {1}")
    @MethodSource("extractStemArguments")
    void testExtractStem(String className, String expected) {
        // Act
        String actual = handler.extractStem(className);
        // Assert
        assertEquals(expected, actual, () -> "extractStem(\"" + className + "\") should return " + expected);
    }
}
