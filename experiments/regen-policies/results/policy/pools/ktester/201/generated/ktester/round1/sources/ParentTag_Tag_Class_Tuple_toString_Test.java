package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParentTag_Tag_Class_Tuple_toString_Test {

    /**
     * Supplies the different input combinations described in the JSON test cases.
     */
    private static Stream<Arguments> provideToStringScenarios() {
        return Stream.of(// Standard case with non‑null, non‑empty strings for all fields.
        Arguments.of("parent", "child", "com.example.MyClass", "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=child, className=com.example.MyClass]", "Standard case with non‑null, non‑empty strings for all fields."), // All fields are empty strings – verifies that the method correctly concatenates empty values.
        Arguments.of("", "", "", "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]", "All fields are empty strings – verifies that the method correctly concatenates empty values."), // All fields are null – checks that string concatenation yields the literal \"null\" for each null field.
        Arguments.of(null, null, null, "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]", "All fields are null – checks that string concatenation yields the literal \"null\" for each null field."), // Fields contain whitespace and escape characters (newline, tab, carriage return) to ensure they are preserved.
        Arguments.of("parent\nTag", "child\tTag", "com.example.MyClass\r\n", "ParentTag_Tag_Class_Tuple [parentTag=parent\nTag, tag=child\tTag, className=com.example.MyClass\r\n]", "Fields contain whitespace and escape characters (newline, tab, carriage return) to ensure they are preserved in the output."), // Fields contain quotes and backslashes – verifies that they are not altered or escaped by the toString implementation.
        Arguments.of("parent\"Quote\"", "'single'", "class\\with\\backslashes", "ParentTag_Tag_Class_Tuple [parentTag=parent\"Quote\", tag='single', className=class\\with\\backslashes]", "Fields contain quotes and backslashes – verifies that they are not altered or escaped by the toString implementation."));
    }

    @Test
    @DisplayName("toString() returns correctly formatted string for non‑null fields")
    void toStringReturnsCorrectRepresentation() {
        // given
        String parentTag = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.Appender";
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, className);
        // when
        String result = tuple.toString();
        // then
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=configuration, tag=appender, className=ch.qos.logback.core.Appender]";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() handles null values gracefully")
    void toStringHandlesNullValues() {
        // given
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);
        // when
        String result = tuple.toString();
        // then
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals(expected, result);
    }

    /**
     * Parameterized test that covers all JSON‑driven scenarios.
     * Each argument set corresponds to a distinct description from the supplied test data.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideToStringScenarios")
    @DisplayName("toString() produces expected representation for various field values")
    void toStringProducesExpectedRepresentation(String parentTag, String tag, String className, String expected, String description) {
        // given
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, className);
        // when
        String result = tuple.toString();
        // then
        assertEquals(expected, result, description);
    }
}