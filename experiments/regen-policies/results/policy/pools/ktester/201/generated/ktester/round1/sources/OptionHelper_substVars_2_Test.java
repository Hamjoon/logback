package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class OptionHelper_substVars_2_Test {

    @Mock
    PropertyContainer // primary container
    pc0;

    @Mock
    PropertyContainer // secondary container
    pc1;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mocks before each test to avoid cross‑test interference.
        reset(pc0, pc1);
    }

    /**
     * Provides a {@link Stream} of arguments for the parameterised test.
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>description – used as the test name</li>
     *   <li>input string</li>
     *   <li>map for pc0 (null means the container itself is null)</li>
     *   <li>map for pc1 (null means the container itself is null)</li>
     *   <li>expected result (String) – ignored when an exception is expected</li>
     *   <li>expected exception class (or {@code null} if no exception)</li>
     * </ul>
     */
    private static Stream<Arguments> substitutionCases() {
        return Stream.of(// Basic substitution
        Arguments.of("Basic substitution – primary container", "Hello ${user}!", mapOf("user", "John"), null, "Hello John!", null), Arguments.of("Basic substitution – secondary container", "Path: ${HOME}", null, mapOf("HOME", "/home/jane"), "Path: /home/jane", null), // Default replacement (:- syntax)
        Arguments.of("Default replacement – missing key", "${missingKey:-defaultValue}", null, null, "defaultValue", null), Arguments.of("Default replacement – key present", "${existingKey:-ignored}", mapOf("existingKey", "found"), null, "found", null), // Undefined variable handling
        Arguments.of("Undefined variable – left unchanged", "${undefined}", null, null, "${undefined}", null), Arguments.of("Undefined variable with empty default", "${undefined:-}", null, null, "", null), // Nested variable substitution
        Arguments.of("Nested variable substitution", "Value is ${outer${inner}}", mapOf("inner", "Key", "outerKey", "Result"), null, "Value is Result", null), // Escape sequences and literal delimiters
        Arguments.of("Escaped delimiter – simple", "Literal \\${notAVar}", null, null, "Literal ${notAVar}", null), Arguments.of("Escaped delimiter – mixed", "Mix ${var}\\${escaped}", mapOf("var", "V"), null, "Mix V${escaped}", null), // Null and empty inputs
        Arguments.of("Null input – IllegalArgumentException", null, null, null, null, IllegalArgumentException.class), Arguments.of("Empty input – returns empty", "", null, null, "", null), // ScanException scenarios
        Arguments.of("Unclosed placeholder – ScanException", "${unclosed", null, null, null, ScanException.class), Arguments.of("Malformed default replacement – ScanException", "${bad:-${nested}}", null, null, null, ScanException.class), // Precedence between property containers
        Arguments.of("Container precedence – pc0 wins", "Value ${key}", mapOf("key", "pc0Value"), mapOf("key", "pc1Value"), "Value pc0Value", null), // Multiple variables in one string
        Arguments.of("Multiple variables", "User=${user}, Home=${HOME}", mapOf("user", "John"), mapOf("HOME", "/home/jane"), "User=John, Home=/home/jane", null), // Defined key with empty value overrides default
        Arguments.of("Empty value overrides default", "${emptyKey:-defaultValue}", mapOf("emptyKey", ""), null, "", null), // Default syntax without hyphen is not recognized
        Arguments.of("Single ':' does not trigger default", "${missingKey:defaultValue}", null, null, "${missingKey:defaultValue}", null), // Escaped delimiter preceded by a literal backslash
        Arguments.of("Literal backslash before escaped delimiter", "Path \\\\${dir}", mapOf("dir", "folder"), null, "Path \\folder", null), // Key containing whitespace is not trimmed
        Arguments.of("Whitespace inside key – no match", "Value ${  key } end", mapOf("key", "found"), null, "Value ${  key } end", null), // Default replacement containing special characters
        Arguments.of("Special characters in default", "${missingKey:-!@#$%^&*()}", null, null, "!@#$%^&*()", null), // Nested default that resolves to another variable
        Arguments.of("Nested default resolves to variable", "${missingKey:-${fallbackKey}}", mapOf("fallbackKey", "resolved"), null, "resolved", null), // Both containers null but default is used
        Arguments.of("Both containers null – default used", "${anyKey:-fallback}", null, null, "fallback", null), // Variable name with underscore and digits
        Arguments.of("Underscore and digits in key", "Version ${app_1_0}", mapOf("app_1_0", "2.5"), null, "Version 2.5", null), // Circular reference detection
        Arguments.of("Circular reference – ScanException", "${key1}", mapOf("key1", "${key2}"), mapOf("key2", "${key1}"), null, ScanException.class));
    }

    /**
     * Helper to create a {@link Map} from an even number of key/value arguments.
     */
    private static Map<String, String> mapOf(String... entries) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put(entries[i], entries[i + 1]);
        }
        return map;
    }

    @Test
    void literalStringIsReturnedUnchanged() throws ScanException {
        String input = "plain text without placeholders";
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals(input, result);
    }

    @Test
    void substitutionFromPrimaryContainer() throws ScanException {
        String input = "Hello ${user}!";
        when(pc0.getProperty("user")).thenReturn("Alice");
        // secondary container is not consulted for this key
        when(pc1.getProperty(anyString())).thenReturn(null);
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("Hello Alice!", result);
        verify(pc0).getProperty("user");
        verifyNoMoreInteractions(pc0, pc1);
    }

    @Test
    void substitutionFallsBackToSecondaryContainer() throws ScanException {
        String input = "Welcome to ${city}";
        // primary returns null → fallback to secondary
        when(pc0.getProperty("city")).thenReturn(null);
        when(pc1.getProperty("city")).thenReturn("Paris");
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("Welcome to Paris", result);
        verify(pc0).getProperty("city");
        verify(pc1).getProperty("city");
    }

    @Test
    void undefinedVariableYieldsSpecialSuffix() throws ScanException {
        String input = "${unknown}";
        // both containers return null → undefined
        when(pc0.getProperty("unknown")).thenReturn(null);
        when(pc1.getProperty("unknown")).thenReturn(null);
        String result = OptionHelper.substVars(input, pc0, pc1);
        assertEquals("unknown" + OptionHelper._IS_UNDEFINED, result);
    }

    @Test
    void missingClosingBraceThrowsIllegalArgumentException() {
        String malformed = "Start ${var";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, pc0, pc1));
        assertNotNull(thrown.getMessage());
    }

    @Test
    void nullInputReturnsNull() throws ScanException {
        assertNull(OptionHelper.substVars(null, pc0, pc1));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("substitutionCases")
    void testSubstVarsParameterized(String description, String input, Map<String, String> pc0Map, Map<String, String> pc1Map, String expectedResult, Class<? extends Throwable> expectedException) throws Exception {
        // Build mock containers (or keep null) according to the supplied maps
        PropertyContainer pc0 = pc0Map != null ? mock(PropertyContainer.class) : null;
        PropertyContainer pc1 = pc1Map != null ? mock(PropertyContainer.class) : null;
        if (pc0 != null) {
            when(pc0.getProperty(anyString())).thenAnswer(invocation -> {
                String key = invocation.getArgument(0);
                return pc0Map.get(key);
            });
        }
        if (pc1 != null) {
            when(pc1.getProperty(anyString())).thenAnswer(invocation -> {
                String key = invocation.getArgument(0);
                return pc1Map.get(key);
            });
        }
        if (expectedException != null) {
            // Verify that the expected exception type is thrown.
            assertThrows(expectedException, () -> OptionHelper.substVars(input, pc0, pc1), "Expected exception was not thrown for case: " + description);
        } else {
            // Normal successful substitution.
            String actual = OptionHelper.substVars(input, pc0, pc1);
            assertEquals(expectedResult, actual, "Unexpected substitution result for case: " + description);
        }
    }
}
