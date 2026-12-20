package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ComponentModel_toString_Test {

    private ComponentModel componentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        componentModel = new ComponentModel();
        // Initialise the fields that participate in the toString output.
        componentModel.setClassName("ch.qos.logback.core.ConsoleAppender");
        componentModel.setTag("appender");
        // componentModel.setBodyText("<encoder>...</encoder>"); // optional default
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly necessary but keeps the pattern
        // consistent and makes future extensions easier.
        componentModel = null;
    }

    private static Stream<Arguments> provideTypicalCases() {
        return Stream.of(// All fields non‑null typical values.
        arguments("myTag", "com.example.MyClass", "some body", "ComponentModel [tag=myTag, className=com.example.MyClass, bodyText=some body]", "All fields are non‑null typical values."), // className is null while other fields are non‑null.
        arguments("myTag", null, "body", "ComponentModel [tag=myTag, className=null, bodyText=body]", "className is null while other fields are non‑null."), // tag is null, className and bodyText are non‑null.
        arguments(null, "Cls", "body", "ComponentModel [tag=null, className=Cls, bodyText=body]", "tag is null, className and bodyText are non‑null."), // bodyText is null, the other two fields have values.
        arguments("t", "Cls", null, "ComponentModel [tag=t, className=Cls, bodyText=null]", "bodyText is null, the other two fields have values."), // All three fields are null.
        arguments(null, null, null, "ComponentModel [tag=null, className=null, bodyText=null]", "All three fields are null."), // Fields contain special characters (brackets, double quote, newline).
        arguments("t[1]", "C\"lass", "line1\nline2", "ComponentModel [tag=t[1], className=C\"lass, bodyText=line1\nline2]", "Special characters are preserved."), // All fields are empty strings.
        arguments("", "", "", "ComponentModel [tag=, className=, bodyText=]", "All fields are empty strings."));
    }

    private static Stream<Arguments> provideEdgeCases() {
        // Helper to generate a long string (1000 'a's).
        String longString = "a".repeat(1000);
        return Stream.of(// Very long strings (1000 characters each).
        arguments(longString, longString, longString, "ComponentModel [tag=" + longString + ", className=" + longString + ", bodyText=" + longString + "]", "Very long strings (1000 chars) for all fields."), // Literal string "null" (not a null reference).
        arguments("null", "null", "null", "ComponentModel [tag=null, className=null, bodyText=null]", "All fields contain the literal string \"null\"."), // Leading/trailing spaces and a tab character.
        arguments("  leading", "trailing  ", "\tTabbed", "ComponentModel [tag=  leading, className=trailing  , bodyText=\tTabbed]", "Whitespace (spaces and tab) is preserved."), // Mixed null and empty string values.
        arguments(null, "", null, "ComponentModel [tag=null, className=, bodyText=null]", "Mixed null and empty string values."), // Unicode characters (emoji, CJK) and CRLF sequence.
        arguments("emoji😊", "漢字", "line\r\nbreak", "ComponentModel [tag=emoji😊, className=漢字, bodyText=line\r\nbreak]", "Unicode and control characters are handled."), // Empty string, single space, and multiple spaces.
        arguments("", " ", "   ", "ComponentModel [tag=, className= , bodyText=   ]", "Fields contain empty, single‑space, and multiple‑space strings."));
    }

//     @Test
//     void toString_returnsExpectedRepresentation() {
//         // Initialise with the values from the original scaffold.
//         componentModel.setClassName("ch.qos.logback.core.ConsoleAppender");
//         componentModel.setTag("appender");
//         componentModel.setBodyText("<encoder>...</encoder>");
//         // When
//         String result = componentModel.toString();
//         // Then
//         String expected = "ComponentModel [tag=appender, className=ch.qos.logback.core.ConsoleAppender, bodyText=<encoder>...</encoder>]";
//         assertEquals(expected, result, "toString() should concatenate tag, className and bodyText in the defined format");
//     }

    /**
     * Parameterized test covering the first group of cases.
     */
//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("provideTypicalCases")
//     void toString_typicalCases(String tag, String className, String bodyText, String expected, String description) {
//         // Arrange – set the fields via the public API.
//         componentModel.setClassName(className);
//         componentModel.setTag(tag);
//         componentModel.setBodyText(bodyText);
//         // Act
//         String actual = componentModel.toString();
//         // Assert
//         assertEquals(expected, actual, () -> "Unexpected toString() result for case: " + description);
//     }

    /**
     * Parameterized test covering the second group of edge‑case scenarios.
     */
//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("provideEdgeCases")
//     void toString_edgeCases(String tag, String className, String bodyText, String expected, String description) {
//         // Arrange
//         componentModel.setClassName(className);
//         componentModel.setTag(tag);
//         componentModel.setBodyText(bodyText);
//         // Act
//         String actual = componentModel.toString();
//         // Assert
//         assertEquals(expected, actual, () -> "Unexpected toString() result for case: " + description);
//     }
}