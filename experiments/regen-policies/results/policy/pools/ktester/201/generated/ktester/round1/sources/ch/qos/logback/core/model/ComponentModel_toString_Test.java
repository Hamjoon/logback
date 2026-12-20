package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ComponentModel_toString_Test {

    private ComponentModel componentModel;

    /* 6. Subclass simple name handling */
    static class CustomComponent extends ComponentModel {
        // no extra behaviour
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh instance
        componentModel = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        componentModel = null;
    }

    /* Helper to set private/protected fields (tag, bodyText) via reflection */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // field might be declared directly in the class (e.g., className)
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> standardNonNullProvider() {
        return Stream.of(Arguments.of("mainTag", "org.example.MyClass", "some body text", "ComponentModel [tag=mainTag, className=org.example.MyClass, bodyText=some body text]"), Arguments.of("Tag123", "Class_ABC", "12345", "ComponentModel [tag=Tag123, className=Class_ABC, bodyText=12345]"));
    }

    private static Stream<Arguments> nullFieldProvider() {
        return Stream.of(// all null
        Arguments.of(null, null, null, "ComponentModel [tag=null, className=null, bodyText=null]"), // only tag non‑null
        Arguments.of("myTag", null, null, "ComponentModel [tag=myTag, className=null, bodyText=null]"), // only className non‑null
        Arguments.of(null, "MyClass", null, "ComponentModel [tag=null, className=MyClass, bodyText=null]"), // only bodyText non‑null
        Arguments.of(null, null, "body", "ComponentModel [tag=null, className=null, bodyText=body]"));
    }

    private static Stream<Arguments> emptyStringProvider() {
        return Stream.of(// all empty
        Arguments.of("", "", "", "ComponentModel [tag=, className=, bodyText=]"), // mix of empty and non‑empty
        Arguments.of("", "NonEmpty", "", "ComponentModel [tag=, className=NonEmpty, bodyText=]"));
    }

    private static Stream<Arguments> specialCharsProvider() {
        return Stream.of(// whitespace, tabs, newlines, symbols
        Arguments.of(" \t\n", "<>?*&", " line1\nline2\r\n", "ComponentModel [tag= \t\n, className=<>?*&, bodyText= line1\nline2\r\n]"), // Unicode characters
        Arguments.of("😀", "𝔘𝔫𝔦𝔠𝔬𝔡𝔢", "©®™", "ComponentModel [tag=😀, className=𝔘𝔫𝔦𝔠𝔬𝔡𝔢, bodyText=©®™]"));
    }

    @Test
    void toString_ShouldContainAllFields_WhenClassNameIsSet() {
        // given
        String expectedClassName = "com.example.Foo";
        componentModel.setClassName(expectedClassName);
        // tag and bodyText remain their default values (null)
        // when
        String result = componentModel.toString();
        // then
        String expected = "ComponentModel [tag=null, className=" + expectedClassName + ", bodyText=null]";
        assertEquals(expected, result);
    }

    @Test
    void toString_ShouldHandleNullFieldsGracefully() {
        // given
        // No fields are set; all remain null
        // when
        String result = componentModel.toString();
        // then
        String expected = "ComponentModel [tag=null, className=null, bodyText=null]";
        assertEquals(expected, result);
    }

    /* 1. Standard non‑null values */
    @ParameterizedTest(name = "{index}: tag={0}, className={1}, bodyText={2}")
    @MethodSource("standardNonNullProvider")
    void toString_StandardNonNullValues(String tag, String className, String bodyText, String expected) {
        setField(componentModel, "tag", tag);
        componentModel.setClassName(className);
        setField(componentModel, "bodyText", bodyText);
        assertEquals(expected, componentModel.toString());
    }

    /* 2. Null field handling */
    @ParameterizedTest(name = "{index}: tag={0}, className={1}, bodyText={2}")
    @MethodSource("nullFieldProvider")
    void toString_NullFieldHandling(String tag, String className, String bodyText, String expected) {
        setField(componentModel, "tag", tag);
        componentModel.setClassName(className);
        setField(componentModel, "bodyText", bodyText);
        assertEquals(expected, componentModel.toString());
    }

    /* 3. Empty string values */
    @ParameterizedTest(name = "{index}: empty strings")
    @MethodSource("emptyStringProvider")
    void toString_EmptyStringValues(String tag, String className, String bodyText, String expected) {
        setField(componentModel, "tag", tag);
        componentModel.setClassName(className);
        setField(componentModel, "bodyText", bodyText);
        assertEquals(expected, componentModel.toString());
    }

    /* 4. Special characters and whitespace */
    @ParameterizedTest(name = "{index}: special chars")
    @MethodSource("specialCharsProvider")
    void toString_SpecialCharsAndWhitespace(String tag, String className, String bodyText, String expected) {
        setField(componentModel, "tag", tag);
        componentModel.setClassName(className);
        setField(componentModel, "bodyText", bodyText);
        assertEquals(expected, componentModel.toString());
    }

    /* 5. Very long strings (10 000 characters each) */
    @Test
    void toString_VeryLongStrings() {
        String tag = "a".repeat(10_000);
        String className = "b".repeat(10_000);
        String bodyText = "c".repeat(10_000);
        setField(componentModel, "tag", tag);
        componentModel.setClassName(className);
        setField(componentModel, "bodyText", bodyText);
        String expected = "ComponentModel [tag=" + tag + ", className=" + className + ", bodyText=" + bodyText + "]";
        assertEquals(expected, componentModel.toString());
    }

    @Test
    void toString_SubclassSimpleNameHandling() {
        CustomComponent custom = new CustomComponent();
        setField(custom, "tag", "subTag");
        custom.setClassName("SubClass");
        setField(custom, "bodyText", "subBody");
        String expected = "CustomComponent [tag=subTag, className=SubClass, bodyText=subBody]";
        assertEquals(expected, custom.toString());
    }

    /* 7. Delimiter characters in fields */
    @Test
    void toString_DelimiterCharactersInFields() {
        setField(componentModel, "tag", "tag,with,commas");
        componentModel.setClassName("class[Name]");
        setField(componentModel, "bodyText", "body=text");
        String expected = "ComponentModel [tag=tag,with,commas, className=class[Name], bodyText=body=text]";
        assertEquals(expected, componentModel.toString());
    }

    /* 8. Whitespace and delimiter mixture */
    @Test
    void toString_WhitespaceAndDelimiterMixture() {
        setField(componentModel, "tag", " \t, ");
        componentModel.setClassName("\nclass\n");
        setField(componentModel, "bodyText", "line1\r\n,line2");
        String expected = "ComponentModel [tag= \t, , className=\nclass\n, bodyText=line1\r\n,line2]";
        assertEquals(expected, componentModel.toString());
    }
}