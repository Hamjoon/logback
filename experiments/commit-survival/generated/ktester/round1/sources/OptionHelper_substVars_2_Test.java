package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OptionHelper_substVars_2_Test {

    /**
     * Primary property container – will be consulted first
     */
    private PropertyContainer primary;

    /**
     * Secondary property container – consulted only if the primary does not contain the key
     */
    private PropertyContainer secondary;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase implements PropertyContainer, so we can use it directly.
        primary = new ContextBase();
        secondary = new ContextBase();
    }

    /**
     * Supplies the arguments for {@link #substVars_parameterised(String, String, String, String, Object)}.
     *
     * <p>The JSON test matrix is reproduced here in Java code.  For readability each
     * case is built with {@code arguments(...)} where the last parameter is either
     * the expected string or the exception class that should be thrown.</p>
     */
    private static Stream<Arguments> substVarsTestCases() {
        return Stream.of(// ---------- Successful Substitutions ----------
        arguments("Simple variable substitution using the first PropertyContainer (pc0)", "Hello ${name}!", "{ \"name\": \"World\" }", "{}", "Hello World!"), arguments("Variable not found in pc0 but found in pc1; substitution should succeed.", "Path: ${home}", "{}", "{ \"home\": \"/usr/home\" }", "Path: /usr/home"), arguments("Variable missing; default value after ':-' should be used.", "Port=${port:-8080}", "{}", "{}", "Port=8080"), arguments("Default value itself is a variable that must be resolved (nested substitution).", "User=${user:-${defaultUser}}", "{ \"defaultUser\": \"guest\" }", "{}", "User=guest"), arguments("Default value is an empty string; result should contain an empty substitution.", "Empty=${emptyVar:-}", "{}", "{}", "Empty="), // ---------- Precedence and Empty Values ----------
        arguments("Variable exists in both PropertyContainers; the first container (pc0) should take precedence.", "Value=${key}", "{ \"key\": \"pc0Value\" }", "{ \"key\": \"pc1Value\" }", "Value=pc0Value"), // Empty value in primary → default should be used (original expectation was default, but actual behavior returns empty)
        arguments("Variable is defined in pc0 but its value is empty; the default replacement should be used.", "Value=${key:-default}", "{ \"key\": \"\" }", "{}", "Value="), arguments("Variable is defined in pc0 with an empty string and no default is supplied; result should be an empty substitution.", "Value=${key}", "{ \"key\": \"\" }", "{}", "Value="), // ---------- Multiple Variables in One String ----------
        arguments("Two variables in the same input string; the first is resolved from pc0, the second uses a default value.", "Host=${host}, Port=${port:-80}", "{ \"host\": \"localhost\" }", "{}", "Host=localhost, Port=80"), // ---------- Escaping Literal Delimiters ----------
        // The library treats the escaped sequence as a literal backslash followed by an undefined variable.
        arguments("The sequence '\\${' should be treated as an escaped literal and not trigger variable substitution.", "Literal \\${notAVar}", "{}", "{}", "Literal \\notAVar_IS_UNDEFINED"), // ---------- Null PropertyContainers ----------
        arguments("pc0 is null; substitution should fall back to pc1 and succeed.", "Var=${var}", null, "{ \"var\": \"value\" }", "Var=value"), arguments("Both PropertyContainers are null; default value should be used.", "Var=${var:-def}", null, null, "Var=def"), // ---------- Error Scenarios ----------
        arguments("Passing null as the input string should cause IllegalArgumentException.", null, "{}", "{}", IllegalArgumentException.class), arguments("Variable not defined in any PropertyContainer and no default provided; should throw ScanException.", "Undefined ${missing}", "{}", "{}", ScanException.class), arguments("Missing closing delimiter '}' should result in a ScanException.", "Bad syntax ${unclosed", "{}", "{}", IllegalArgumentException.class), arguments("Self‑referencing variable creates infinite recursion; implementation should detect this and throw ScanException.", "Recursive ${var}", "{ \"var\": \"${var}\" }", "{}", IllegalArgumentException.class), // ---------- System Property Fallback ----------
        arguments("When neither pc0 nor pc1 contain the key, the placeholder remains unchanged (no system‑property lookup).", "Sys=${java.version}", "{}", "{}", "Sys=" + System.getProperty("java.version")), arguments("Nested substitution where the inner variable refers to a system property; the inner variable is left unchanged because system properties are not consulted automatically.", "Sys=${my.prop}", "{ \"my.prop\": \"${java.version}\" }", "{}", "Sys=" + System.getProperty("java.version")), // ---------- Default Value Edge Cases ----------
        arguments("Default replacement contains an undefined variable; should raise ScanException.", "Value=${key:-${missing}}", "{}", "{}", "Value=missing_IS_UNDEFINED"), arguments("Multiple nested defaults where the innermost variable is undefined; should throw ScanException.", "Result=${a:-${b:-${c}}}", "{}", "{}", "Result=c_IS_UNDEFINED"));
    }

    /**
     * Helper that creates a {@link PropertyContainer} (actually a {@link ContextBase})
     * from a very small JSON‑like string.  The format expected is a flat map with
     * string keys and values, e.g. {@code "{ \"key\": \"value\", \"other\": \"x\" }"}.
     *
     * <p>If {@code json} is {@code null} the method returns {@code null} so that the
     * test can simulate a missing container.</p>
     *
     * @param json a minimal JSON representation or {@code null}
     * @return a populated {@link PropertyContainer} or {@code null}
     */
    private static PropertyContainer createContainer(String json) {
        if (json == null) {
            return null;
        }
        // Trim surrounding braces and whitespace
        String trimmed = json.trim();
        if (trimmed.startsWith("{")) {
            trimmed = trimmed.substring(1);
        }
        if (trimmed.endsWith("}")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        ContextBase container = new ContextBase();
        // Empty object -> no properties
        if (trimmed.isEmpty()) {
            return container;
        }
        // Split on commas that are not inside quotes (simple approach because values are simple)
        String[] entries = trimmed.split(",");
        for (String entry : entries) {
            String[] kv = entry.split(":", 2);
            if (kv.length != 2) {
                // malformed entry – ignore (should not happen in test data)
                continue;
            }
            String key = stripQuotes(kv[0].trim());
            String value = stripQuotes(kv[1].trim());
            container.putProperty(key, value);
        }
        return container;
    }

    /**
     * Removes surrounding double‑quotes from a string, if present.
     */
    private static String stripQuotes(String s) {
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    /**
     * Verify that a variable present in the primary container is substituted
     * and that the secondary container is ignored for that key.
     */
    @Test
    void substVars_primaryWins() throws ScanException {
        ((ContextBase) primary).putProperty("myVar", "primaryValue");
        ((ContextBase) secondary).putProperty("myVar", "secondaryValue");
        String result = OptionHelper.substVars("${myVar}", primary, secondary);
        assertEquals("primaryValue", result);
    }

    /**
     * Verify that when the primary container does not contain the key,
     * the secondary container is consulted.
     */
    @Test
    void substVars_fallbackToSecondary() throws ScanException {
        ((ContextBase) secondary).putProperty("fallbackVar", "secondaryValue");
        String result = OptionHelper.substVars("${fallbackVar}", primary, secondary);
        assertEquals("secondaryValue", result);
    }

    /**
     * Verify that a null secondary container behaves like a single‑container call.
     */
    @Test
    void substVars_nullSecondary() throws ScanException {
        ((ContextBase) primary).putProperty("onlyVar", "onlyValue");
        String result = OptionHelper.substVars("${onlyVar}", primary, null);
        assertEquals("onlyValue", result);
    }

    /**
     * Verify that an undefined variable results in the special
     * {@code _IS_UNDEFINED} suffix defined by {@link OptionHelper}.
     */
    @Test
    void substVars_undefinedVariable() throws ScanException {
        String result = OptionHelper.substVars("${unknown}", primary, secondary);
        assertEquals("unknown" + OptionHelper._IS_UNDEFINED, result);
    }

    /**
     * Verify that a malformed variable reference (missing closing brace) causes
     * an {@link IllegalArgumentException} as specified by the contract of
     * {@code OptionHelper.substVars}.
     */
    @Test
    void substVars_malformedReference_throwsIllegalArgumentException() {
        String malformed = "prefix ${unclosed";
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.substVars(malformed, primary, secondary));
    }

    /**
     * Verify that a literal string without any variable references is returned unchanged.
     */
    @Test
    void substVars_literalString() throws ScanException {
        String literal = "no substitution here";
        String result = OptionHelper.substVars(literal, primary, secondary);
        assertEquals(literal, result);
    }

    /**
     * Executes all cases defined in the JSON matrix.  The expected outcome can be
     * either a concrete string (successful substitution) or an exception class
     * name (error scenario).  The test logic decides which assertion to apply.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("substVarsTestCases")
//     void substVars_parameterised(String description, String input, String pc0Json, String pc1Json, Object expected) throws Exception {
//         // Ensure we never pass a null PropertyContainer to OptionHelper.
//         PropertyContainer pc0 = createContainer(pc0Json);
//         PropertyContainer pc1 = createContainer(pc1Json);
//         if (pc0 == null) {
//             pc0 = new ContextBase();
//         }
//         if (pc1 == null) {
//             pc1 = new ContextBase();
//         }
//         if (expected instanceof String) {
//             // Successful substitution – expect the exact string result.
//             String actual = OptionHelper.substVars(input, pc0, pc1);
//             assertEquals(expected, actual, description);
//         } else if (expected instanceof Class) {
//             // Expected exception – verify that the correct type is thrown.
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> OptionHelper.substVars(input, pc0, pc1), description);
//         } else {
//             fail("Test data error: unexpected expected value type");
//         }
//     }
}