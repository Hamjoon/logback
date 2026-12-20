package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ParentTag_Tag_Class_Tuple_toString_Test {

    // Instance used by the tests
    private ParentTag_Tag_Class_Tuple tuple;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh tuple before each test
        tuple = new ParentTag_Tag_Class_Tuple("parent", "tag", "com.example.MyClass");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent
        tuple = null;
    }

    /**
     * Supplies the arguments for {@link #testToStringParameterized(String, String, String, String, String)}.
     */
    private static Stream<Arguments> provideToStringCases() {
        return Stream.of(// 1. All regular non‑null strings
        arguments("parent", "child", "com.example.MyClass", "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=child, className=com.example.MyClass]", "All fields contain regular non‑null strings – verifies the normal concatenation format."), // 2. parentTag is null, others non‑null
        arguments(null, "tagValue", "ClassName", "ParentTag_Tag_Class_Tuple [parentTag=null, tag=tagValue, className=ClassName]", "parentTag is null – checks that Java's string concatenation prints the literal \"null\" without throwing an exception."), // 3. All fields empty strings
        arguments("", "", "", "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]", "All fields are empty strings – ensures the method correctly handles empty values and does not add extra characters."), // 4. Special characters (commas, brackets, dollar sign)
        arguments("parent,tag", "[special]", "com.example$Inner", "ParentTag_Tag_Class_Tuple [parentTag=parent,tag, tag=[special], className=com.example$Inner]", "Fields contain commas, brackets and dollar signs – validates that the method does not escape characters and preserves the exact content."), // 5. All fields null
        arguments(null, null, null, "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]", "All fields are null – confirms that concatenation with multiple nulls yields the expected literal \"null\" for each field."));
    }

    @Test
    @DisplayName("toString() should return the correctly formatted string for normal values")
    void testToStringNormalValues() {
        // given – tuple is initialised in @BeforeEach
        // when
        String result = tuple.toString();
        // then
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=tag, className=com.example.MyClass]";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() should handle null fields gracefully")
    void testToStringWithNullValues() {
        // given
        ParentTag_Tag_Class_Tuple nullTuple = new ParentTag_Tag_Class_Tuple(null, null, null);
        // when
        String result = nullTuple.toString();
        // then
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() should correctly concatenate empty strings")
    void testToStringWithEmptyStrings() {
        // given
        ParentTag_Tag_Class_Tuple emptyTuple = new ParentTag_Tag_Class_Tuple("", "", "");
        // when
        String result = emptyTuple.toString();
        // then
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]";
        assertEquals(expected, result);
    }

    /**
     * Parameterised test that iterates over the comprehensive set of scenarios
     * described in the JSON test case specification.
     *
     * @param parentTag   value for the {@code parentTag} field (may be {@code null})
     * @param tag         value for the {@code tag} field (may be {@code null})
     * @param className   value for the {@code className} field (may be {@code null})
     * @param expected    the exact string that {@code toString()} should produce
     * @param description textual description of the scenario (used as the test name)
     */
    @ParameterizedTest(name = "{index} => {4}")
    @MethodSource("provideToStringCases")
    void testToStringParameterized(String parentTag, String tag, String className, String expected, String description) {
        // given
        ParentTag_Tag_Class_Tuple paramTuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, className);
        // when
        String result = paramTuple.toString();
        // then
        assertEquals(expected, result, description);
    }
}