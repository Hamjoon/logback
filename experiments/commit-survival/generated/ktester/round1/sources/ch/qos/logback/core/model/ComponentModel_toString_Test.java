package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ComponentModel_toString_Test {

    private ComponentModel componentModel;

    /**
     * A concrete named subclass used for the subclass‑related test cases.
     */
    private static class MyComponent extends ComponentModel {
        // No additional behaviour – we only need a distinct runtime type.
    }

    @BeforeEach
    void setupBeforeEach() {
        componentModel = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference – not strictly required but keeps the pattern clear.
        componentModel = null;
    }

    /**
     * Supplies the arguments for {@link #toString_ShouldComposeCorrectly}.
     */
    private static Stream<Arguments> provideToStringScenarios() {
        return Stream.of(// basic concatenation – all non‑null
        Arguments.of("myTag", "com.example.MyClass", "some body", "ComponentModel [tag=myTag, className=com.example.MyClass, bodyText=some body]"), // tag null, others non‑null
        Arguments.of(null, "MyClass", "body", "ComponentModel [tag=null, className=MyClass, bodyText=body]"), // className and bodyText null
        Arguments.of("tag", null, null, "ComponentModel [tag=tag, className=null, bodyText=null]"), // all null
        Arguments.of(null, null, null, "ComponentModel [tag=null, className=null, bodyText=null]"), // empty strings for all fields
        Arguments.of("", "", "", "ComponentModel [tag=, className=, bodyText=]"), // special characters
        Arguments.of("a,b", "C[1]", "text]", "ComponentModel [tag=a,b, className=C[1], bodyText=text]]"), // partial null – only className null
        Arguments.of("t", null, "b", "ComponentModel [tag=t, className=null, bodyText=b]"), // partial null – only bodyText null
        Arguments.of("t", "c", null, "ComponentModel [tag=t, className=c, bodyText=null]"), // Unicode handling
        Arguments.of("标签", "クラス", "текст", "ComponentModel [tag=标签, className=クラス, bodyText=текст]"));
    }

//     @Test
//     void toString_ShouldIncludeAllFields_WithNonNullValues() {
//         // given
//         String expectedTag = "myTag";
//         String expectedClassName = "my.package.MyClass";
//         String expectedBody = "some body text";
//         componentModel.setTag(expectedTag);
//         componentModel.setClassName(expectedClassName);
//         // corrected method name
//         componentModel.setBodyText(expectedBody);
//         // when
//         String result = componentModel.toString();
//         // then
//         String expected = "ComponentModel [tag=" + expectedTag + ", className=" + expectedClassName + ", bodyText=" + expectedBody + "]";
//         assertEquals(expected, result);
//     }

    @Test
    void toString_ShouldHandleNullValuesGracefully() {
        // given – leave tag, className and bodyText as null (the default state)
        // when
        String result = componentModel.toString();
        // then
        String expected = "ComponentModel [tag=null, className=null, bodyText=null]";
        assertEquals(expected, result);
    }

    /**
     * Covers:
     * <ul>
     *   <li>basic concatenation with all non‑null values</li>
     *   <li>single or multiple null fields</li>
     *   <li>empty strings</li>
     *   <li>special characters</li>
     *   <li>Unicode characters</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] tag={0}, className={1}, bodyText={2}")
//     @MethodSource("provideToStringScenarios")
//     void toString_ShouldComposeCorrectly(String tag, String className, String bodyText, String expected) {
//         // given – configure the instance using the public setters
//         componentModel.setTag(tag);
//         componentModel.setClassName(className);
//         // corrected method name
//         componentModel.setBodyText(bodyText);
//         // when
//         String result = componentModel.toString();
//         // then
//         assertEquals(expected, result);
//     }

    /**
     * Verifies that {@code getClass().getSimpleName()} reflects the runtime
     * subclass name rather than the base class name.
     */
//     @Test
//     void toString_ShouldUseSubclassSimpleName_WhenInstanceIsSubclass() {
//         // given – a named subclass with non‑null fields
//         ComponentModel subclassInstance = new MyComponent();
//         subclassInstance.setTag("subTag");
//         subclassInstance.setClassName("SubClass");
//         // corrected method name
//         subclassInstance.setBodyText("sub body");
//         // when
//         String result = subclassInstance.toString();
//         // then – the simple name must be the subclass name ("MyComponent")
//         String expected = "MyComponent [tag=subTag, className=SubClass, bodyText=sub body]";
//         assertEquals(expected, result);
//     }

    /**
     * Same subclass as above but with all fields left {@code null}.
     */
    @Test
    void toString_ShouldHandleAllNullFields_InSubclass() {
        // given – subclass instance with default (null) state
        ComponentModel subclassInstance = new MyComponent();
        // when
        String result = subclassInstance.toString();
        // then
        String expected = "MyComponent [tag=null, className=null, bodyText=null]";
        assertEquals(expected, result);
    }
}