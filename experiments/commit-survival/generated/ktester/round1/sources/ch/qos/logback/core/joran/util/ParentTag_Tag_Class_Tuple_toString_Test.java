package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ParentTag_Tag_Class_Tuple_toString_Test {

    /**
     * Supplies all test cases described in the JSON specification.
     */
    private static Stream<Arguments> provideToStringCases() {
        // Helper strings for very long inputs
        String longP = "p".repeat(1000);
        String longT = "t".repeat(1000);
        String longC = "c".repeat(1000);
        String longP500 = "p".repeat(500);
        String longT1000 = "t".repeat(1000);
        String longC1000 = "c".repeat(1000);
        String longP500Newline = longP500 + "\n" + longP500;
        return Stream.of(// 1. Typical non‑null values
        Arguments.of("parent", "child", "com.example.MyClass", "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=child, className=com.example.MyClass]"), // 2. All fields are null
        Arguments.of(null, null, null, "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]"), // 3. All fields are empty strings
        Arguments.of("", "", "", "ParentTag_Tag_Class_Tuple [parentTag=, tag=, className=]"), // 4. Special characters (commas, spaces, escaped quotes, dollar sign)
        Arguments.of("parent,tag", " child \"\"", "com.example$Inner", "ParentTag_Tag_Class_Tuple [parentTag=parent,tag, tag= child \"\", className=com.example$Inner]"), // 5. Very long strings (1000 characters each)
        Arguments.of(longP, longT, longC, "ParentTag_Tag_Class_Tuple [parentTag=" + longP + ", tag=" + longT + ", className=" + longC + "]"), // 6. Mixed null – tag is null
        Arguments.of("parent", null, "com.example.MyClass", "ParentTag_Tag_Class_Tuple [parentTag=parent, tag=null, className=com.example.MyClass]"), // 7. Mixed null – only tag is non‑null
        Arguments.of(null, "child", null, "ParentTag_Tag_Class_Tuple [parentTag=null, tag=child, className=null]"), // 8. Empty parentTag, null tag, normal className
        Arguments.of("", null, "Class", "ParentTag_Tag_Class_Tuple [parentTag=, tag=null, className=Class]"), // 9. Escape sequences and Unicode characters
        Arguments.of("line1\nline2", "tab\tend", "ユニコード", "ParentTag_Tag_Class_Tuple [parentTag=line1\nline2, tag=tab\tend, className=ユニコード]"), // 10. Leading and trailing spaces
        Arguments.of("  leading", "trailing  ", "mid", "ParentTag_Tag_Class_Tuple [parentTag=  leading, tag=trailing  , className=mid]"), // 11. Brackets, equals signs and dollar signs
        Arguments.of("[brackets]", "=equals=", "$dollar$", "ParentTag_Tag_Class_Tuple [parentTag=[brackets], tag==equals=, className=$dollar$]"), // 12. parentTag mimics the toString format itself
        Arguments.of("ParentTag_Tag_Class_Tuple [parentTag=foo]", "self", "com.example.Self", "ParentTag_Tag_Class_Tuple [parentTag=ParentTag_Tag_Class_Tuple [parentTag=foo], tag=self, className=com.example.Self]"), // 13. Very long strings with an embedded newline in parentTag
        Arguments.of(longP500Newline, longT1000, longC1000, "ParentTag_Tag_Class_Tuple [parentTag=" + longP500Newline + ", tag=" + longT1000 + ", className=" + longC1000 + "]"));
    }

    @Test
    void toString_shouldReturnFormattedString_whenAllFieldsAreNonNull() {
        // given
        String parentTag = "configuration";
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, className);
        // when
        String result = tuple.toString();
        // then
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=configuration, tag=appender, className=ch.qos.logback.core.ConsoleAppender]";
        assertEquals(expected, result);
    }

    @Test
    void toString_shouldHandleNullValuesGracefully() {
        // given
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(null, null, null);
        // when
        String result = tuple.toString();
        // then
        String expected = "ParentTag_Tag_Class_Tuple [parentTag=null, tag=null, className=null]";
        assertEquals(expected, result);
    }

    /**
     * Executes the {@code toString()} method with a wide range of inputs
     * (nulls, empty strings, special characters, very long strings, etc.)
     * and verifies that the produced representation matches the expected format.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToStringCases")
    void toString_shouldReturnExpectedString(String parentTag, String tag, String className, String expected) {
        // given
        ParentTag_Tag_Class_Tuple tuple = new ParentTag_Tag_Class_Tuple(parentTag, tag, className);
        // when
        String result = tuple.toString();
        // then
        assertEquals(expected, result);
    }
}