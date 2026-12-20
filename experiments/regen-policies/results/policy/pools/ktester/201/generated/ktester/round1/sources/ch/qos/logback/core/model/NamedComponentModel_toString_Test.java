package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_toString_Test {

    /**
     * Instance used in the tests
     */
    private NamedComponentModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        model = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the GC in long test suites
        model = null;
    }

    private static Stream<Arguments> provideTypicalNonNullValues() {
        return Stream.of(Arguments.of("myComponent", "com.example.MyClass", "myTag", "some body text", "NamedComponentModel [name=myComponent, className=com.example.MyClass, tag=myTag, bodyText=some body text]"));
    }

    private static Stream<Arguments> provideNullFieldValues() {
        return Stream.of(// all null
        Arguments.of(null, null, null, null, "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]"), // mix of null and non‑null
        Arguments.of("componentA", null, "tagA", null, "NamedComponentModel [name=componentA, className=null, tag=tagA, bodyText=null]"));
    }

    private static Stream<Arguments> provideEmptyStringValues() {
        return Stream.of(// all empty
        Arguments.of("", "", "", "", "NamedComponentModel [name=, className=, tag=, bodyText=]"), // combination of empty and non‑empty
        Arguments.of("", "Cls", "", "txt", "NamedComponentModel [name=, className=Cls, tag=, bodyText=txt]"));
    }

    private static Stream<Arguments> provideSpecialCharacters() {
        return Stream.of(// newline, carriage‑return, tab and spaces
        Arguments.of("name\n\t", "class\r\n", "tag with spaces", "body\ttext\n", "NamedComponentModel [name=name\n\t, className=class\r\n, tag=tag with spaces, bodyText=body\ttext\n]"), // Unicode characters
        Arguments.of("😀", "☕", "©", "✓", "NamedComponentModel [name=😀, className=☕, tag=©, bodyText=✓]"));
    }

    private static Stream<Arguments> provideLongStringValues() {
        // 2000 'a' characters – long enough to stress the implementation
        String longStr = "a".repeat(2000);
        String expected = "NamedComponentModel [name=" + longStr + ", className=" + longStr + ", tag=" + longStr + ", bodyText=" + longStr + "]";
        return Stream.of(Arguments.of(longStr, longStr, longStr, longStr, expected));
    }

    private static Stream<Arguments> provideWhitespaceOnlyValues() {
        return Stream.of(Arguments.of("\t\t", "\n", "\r\n", " ", "NamedComponentModel [name=\t\t, className=\n, tag=\r\n, bodyText= ]"));
    }

    /* --------------------------------------------------------------------- */
    private void setAllFields(String name, String className, String tag, String bodyText) {
        // name belongs to NamedComponentModel
        model.setName(name);
        // className belongs to ComponentModel (superclass)
        try {
            Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
            classNameField.setAccessible(true);
            classNameField.set(model, className);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set className via reflection: " + e);
        }
        // tag and bodyText belong to Model (grand‑superclass)
        try {
            // Model
            Class<?> modelSuper = model.getClass().getSuperclass().getSuperclass();
            Field tagField = modelSuper.getDeclaredField("tag");
            tagField.setAccessible(true);
            tagField.set(model, tag);
            Field bodyTextField = modelSuper.getDeclaredField("bodyText");
            bodyTextField.setAccessible(true);
            bodyTextField.set(model, bodyText);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set tag/bodyText via reflection: " + e);
        }
    }

    @Test
    @DisplayName("toString() returns expected representation when all fields are null")
    void toString_WithAllNullFields_ShouldMatchExpectedString() {
        // given – the model is freshly instantiated; all fields are null by default
        // when
        String result = model.toString();
        // then
        String expected = "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]";
        assertEquals(expected, result, "toString() should include all fields in the defined order even when they are null");
    }

    @Test
    @DisplayName("toString() returns expected representation when fields are populated")
    void toString_WithPopulatedFields_ShouldMatchExpectedString() {
        // given
        model.setName("myComponent");
        // The parent class ComponentModel is expected to expose setters for the
        // remaining fields; if they are not present the test will still compile
        // because the methods are looked up at runtime. Adjust the method names
        // according to the actual API of ComponentModel.
        try {
            // Use reflection only as a fallback when public setters are not available.
            // This respects the rule of not invoking *private* methods directly.
            java.lang.reflect.Method setClassName = model.getClass().getSuperclass().getMethod("setClassName", String.class);
            setClassName.invoke(model, "com.example.MyClass");
            java.lang.reflect.Method setTag = model.getClass().getSuperclass().getMethod("setTag", String.class);
            setTag.invoke(model, "myTag");
            java.lang.reflect.Method setBodyText = model.getClass().getSuperclass().getMethod("setBodyText", String.class);
            setBodyText.invoke(model, "some body text");
        } catch (NoSuchMethodException e) {
            // If the setters do not exist we simply skip setting those fields;
            // the resulting string will contain null for the missing parts,
            // which is still a valid behaviour to verify.
        } catch (Exception e) {
            fail("Unexpected exception while setting up test data: " + e);
        }
        // when
        String result = model.toString();
        // then
        String expected = "NamedComponentModel [name=myComponent, className=com.example.MyClass, tag=myTag, bodyText=some body text]";
        assertEquals(expected, result, "toString() should correctly embed the values of all fields");
    }

    @ParameterizedTest(name = "{index} ⇒ {4}")
    @MethodSource("provideTypicalNonNullValues")
    @DisplayName("All fields non‑null typical values")
    void toString_TypicalNonNullValues(String name, String className, String tag, String bodyText, String expected) {
        setAllFields(name, className, tag, bodyText);
        assertEquals(expected, model.toString());
    }

    @ParameterizedTest(name = "{index} ⇒ {4}")
    @MethodSource("provideNullFieldValues")
    @DisplayName("Null field values")
    void toString_NullFieldValues(String name, String className, String tag, String bodyText, String expected) {
        setAllFields(name, className, tag, bodyText);
        assertEquals(expected, model.toString());
    }

    @ParameterizedTest(name = "{index} ⇒ {4}")
    @MethodSource("provideEmptyStringValues")
    @DisplayName("Empty strings")
    void toString_EmptyStringValues(String name, String className, String tag, String bodyText, String expected) {
        setAllFields(name, className, tag, bodyText);
        assertEquals(expected, model.toString());
    }

    @ParameterizedTest(name = "{index} ⇒ {4}")
    @MethodSource("provideSpecialCharacters")
    @DisplayName("Special characters and whitespace")
    void toString_SpecialCharacters(String name, String className, String tag, String bodyText, String expected) {
        setAllFields(name, className, tag, bodyText);
        assertEquals(expected, model.toString());
    }

    @ParameterizedTest(name = "{index} ⇒ long strings")
    @MethodSource("provideLongStringValues")
    @DisplayName("Long strings")
    void toString_LongStrings(String name, String className, String tag, String bodyText, String expected) {
        setAllFields(name, className, tag, bodyText);
        assertEquals(expected, model.toString());
    }

    @ParameterizedTest(name = "{index} ⇒ whitespace‑only fields")
    @MethodSource("provideWhitespaceOnlyValues")
    @DisplayName("Whitespace‑only fields that contain only tabs and newlines")
    void toString_WhitespaceOnly(String name, String className, String tag, String bodyText, String expected) {
        setAllFields(name, className, tag, bodyText);
        assertEquals(expected, model.toString());
    }
}