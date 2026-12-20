package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_getIntegerTokenConverter_Test {

    /**
     * Shared Logback context used by all test instances.
     */
    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for each test guarantees isolation.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the context reference – helps the GC and mirrors
        // typical clean‑up patterns found in Logback tests.
        context = null;
    }

    /**
     * Helper that injects a converter chain into a {@link FileNamePattern}
     * instance via reflection.
     */
    private static void injectHeadConverter(FileNamePattern fnp, Converter<Object> head) {
        try {
            Field field = FileNamePattern.class.getDeclaredField("headTokenConverter");
            field.setAccessible(true);
            field.set(fnp, head);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject headTokenConverter", e);
        }
    }

    /**
     * Data provider for the low‑level tests.
     */
    private static Stream<Arguments> integerTokenConverterScenarios() {
        return Stream.of(// group: headTokenConverter is null
        Arguments.of("headTokenConverter is null", null, null, "When the FileNamePattern instance has no headTokenConverter (field is null), " + "getIntegerTokenConverter() should return null because the while loop never executes."), // group: headTokenConverter is an IntegerTokenConverter
        Arguments.of("headTokenConverter is an IntegerTokenConverter", mock(IntegerTokenConverter.class), null, "When the headTokenConverter itself implements IntegerTokenConverter, the method should " + "detect it on the first iteration and return it immediately."), // group: headTokenConverter chain contains IntegerTokenConverter later
        Arguments.of("headTokenConverter chain contains IntegerTokenConverter later", // first (non‑integer)
        mock(Converter.class), mock(IntegerTokenConverter.class), "When the first token converter is not an IntegerTokenConverter but its next token " + "converter is, the loop should continue to the next element, find the IntegerTokenConverter " + "and return it."), // group: headTokenConverter chain has multiple IntegerTokenConverters
        Arguments.of("headTokenConverter chain has multiple IntegerTokenConverters", // first integer
        mock(IntegerTokenConverter.class), // second integer
        mock(IntegerTokenConverter.class), "If several IntegerTokenConverter objects are linked, the method must return the first " + "encountered (the head), proving that it does not continue searching after a match."), // group: headTokenConverter chain has no IntegerTokenConverter
        Arguments.of("headTokenConverter chain has no IntegerTokenConverter", // first non‑integer
        mock(Converter.class), // second non‑integer
        mock(Converter.class), "When none of the linked converters in the chain are instances of IntegerTokenConverter, " + "the loop exhausts the list and the method returns null."));
    }

    /**
     * When the pattern contains an integer token (%i) the method must return
     * a non‑null {@link IntegerTokenConverter}.
     */
    @Test
    void shouldReturnIntegerTokenConverterWhenPatternContainsIntegerToken() {
        // GIVEN a pattern that includes the integer token
        FileNamePattern fileNamePattern = new FileNamePattern("%i foo", context);
        // WHEN we ask for the integer token converter
        IntegerTokenConverter itc = fileNamePattern.getIntegerTokenConverter();
        // THEN it should be present and of the expected type
        assertNotNull(itc, "IntegerTokenConverter should be found in the converter chain");
        assertTrue(itc instanceof IntegerTokenConverter, "Returned object must be an instance of IntegerTokenConverter");
    }

    /**
     * When the pattern does not contain any integer token the method must return
     * {@code null}.
     */
    @Test
    void shouldReturnNullWhenPatternHasNoIntegerToken() {
        // GIVEN a pattern without the integer token
        FileNamePattern fileNamePattern = new FileNamePattern("foo-%d{yyyy.MM.dd}.log", context);
        // WHEN we request the integer token converter
        IntegerTokenConverter itc = fileNamePattern.getIntegerTokenConverter();
        // THEN no converter should be found
        assertNull(itc, "IntegerTokenConverter should be null when pattern lacks %i");
    }

    /**
     * If the pattern contains several integer tokens, the method must return the
     * first one encountered in the linked list.
     */
    @Test
    void shouldReturnFirstIntegerTokenConverterWhenMultipleExist() {
        // GIVEN a pattern with two integer tokens; the first appears before the second
        FileNamePattern fileNamePattern = new FileNamePattern("%i-%i.log", context);
        // WHEN we retrieve the integer token converter
        IntegerTokenConverter firstItc = fileNamePattern.getIntegerTokenConverter();
        // THEN the returned converter must be non‑null
        assertNotNull(firstItc, "First IntegerTokenConverter should be found");
        // Walk the remainder of the chain to verify that another IntegerTokenConverter exists
        boolean secondFound = false;
        // start after the first integer token
        Converter<Object> cursor = firstItc.getNext();
        while (cursor != null) {
            if (cursor instanceof IntegerTokenConverter) {
                secondFound = true;
                break;
            }
            cursor = cursor.getNext();
        }
        assertTrue(secondFound, "A second IntegerTokenConverter should be present later in the chain (the pattern contains two %i tokens).");
    }

    /**
     * Executes the scenarios defined in {@link #integerTokenConverterScenarios()}.
     *
     * @param description human‑readable description (used only for readability)
     * @param first       the head of the chain (may be {@code null})
     * @param second      the second element in the chain (may be {@code null})
     * @param expectation textual description of the expected behaviour
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("integerTokenConverterScenarios")
    void lowLevelTraversalTests(String description, Converter<Object> first, Converter<Object> second, String expectation) {
        // GIVEN a FileNamePattern instance with a manually crafted converter chain
        FileNamePattern fnp = new FileNamePattern("", context);
        // Build the chain: first -> second -> null
        if (first != null) {
            if (second != null) {
                // configure getNext() for the first mock
                when(first.getNext()).thenReturn(second);
                // configure getNext() for the second mock (it should be the tail)
                when(second.getNext()).thenReturn(null);
            } else {
                when(first.getNext()).thenReturn(null);
            }
        }
        // Inject the chain into the instance
        injectHeadConverter(fnp, first);
        // WHEN we invoke the method under test
        IntegerTokenConverter result = fnp.getIntegerTokenConverter();
        // THEN verify the outcome according to the scenario description
        if (first == null) {
            // No head at all → expect null
            assertNull(result, "Expected null when headTokenConverter is null");
        } else if (first instanceof IntegerTokenConverter) {
            // Head itself is an IntegerTokenConverter → should be returned unchanged
            assertSame(first, result, "Expected the head IntegerTokenConverter to be returned directly");
        } else if (second instanceof IntegerTokenConverter) {
            // First is non‑integer, second is integer → should return second
            assertSame(second, result, "Expected the second IntegerTokenConverter to be returned");
        } else {
            // No IntegerTokenConverter in the chain → expect null
            assertNull(result, "Expected null when no IntegerTokenConverter exists in the chain");
        }
    }
}
