package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_toString_Test {

    private NamedComponentModel model;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        model = new NamedComponentModel();
        // Initialise all fields that are defined in the class hierarchy.
        setField(model, "name", null);
        setField(model, "className", null);
        setField(model, "tag", null);
        setField(model, "bodyText", null);
    }

    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Utility method to set a field reflectively. It works for private, protected,
     * package‑private and public fields.
     *
     * @param target the object whose field should be modified
     * @param fieldName the name of the field
     * @param value the value to assign
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        NoSuchFieldException nsfe = null;
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                // keep the last exception in case we never find the field
                nsfe = e;
                clazz = clazz.getSuperclass();
            }
        }
        // If we exit the loop the field does not exist in the hierarchy.
        throw nsfe;
    }

    /**
     * Supplies the data for {@link #toString_VariousInputs_ShouldReturnExpectedString}.
     */
    private static Stream<Arguments> provideToStringCases() {
        return Stream.of(// 1. All fields are null – verifies that toString prints the literal "null"
        Arguments.of("All fields null", null, null, null, null, "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]"), // 2. All fields are empty strings – checks that no extra separators or spaces appear
        Arguments.of("All fields empty strings", "", "", "", "", "NamedComponentModel [name=, className=, tag=, bodyText=]"), // 3. Typical non‑null values – already covered by a dedicated test, but kept for completeness
        Arguments.of("Typical non‑null values", "myComp", "MyClass", "myTag", "some text", "NamedComponentModel [name=myComp, className=MyClass, tag=myTag, bodyText=some text]"), // 4. Fields contain special characters (newline, tab, quote, carriage return)
        Arguments.of("Special characters in fields", "Comp\nName", "Class\tName", "Tag\"Quote", "Body\r\nText", "NamedComponentModel [name=Comp\nName, className=Class\tName, tag=Tag\"Quote, bodyText=Body\r\nText]"), // 5. Mixed null and non‑null values – each field is handled independently
        Arguments.of("Mixed null and non‑null values", null, "OnlyClass", "OnlyTag", "OnlyBody", "NamedComponentModel [name=null, className=OnlyClass, tag=OnlyTag, bodyText=OnlyBody]"));
    }

    @Test
    void toString_AllFieldsSet_ShouldReturnExpectedString() throws Exception {
        // given – typical non‑null values
        setField(model, "name", "myName");
        setField(model, "className", "myClass");
        setField(model, "tag", "myTag");
        setField(model, "bodyText", "myBody");
        String expected = "NamedComponentModel [name=myName, className=myClass, tag=myTag, bodyText=myBody]";
        // when
        String actual = model.toString();
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toString_NullFields_ShouldRepresentNullValues() throws Exception {
        // given – all fields already initialised to null in @BeforeEach
        String expected = "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]";
        // when
        String actual = model.toString();
        // then
        assertEquals(expected, actual);
    }

    /**
     * Parameterised test that covers a variety of input combinations,
     * including empty strings, special characters and mixed null / non‑null values.
     *
     * Each argument set contains:
     *   1. a short description (used only for readability)
     *   2. value for {@code name}
     *   3. value for {@code className}
     *   4. value for {@code tag}
     *   5. value for {@code bodyText}
     *   6. the expected {@code toString()} result
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideToStringCases")
    void toString_VariousInputs_ShouldReturnExpectedString(String description, String name, String className, String tag, String bodyText, String expected) throws Exception {
        // given – set the fields according to the current test case
        setField(model, "name", name);
        setField(model, "className", className);
        setField(model, "tag", tag);
        setField(model, "bodyText", bodyText);
        // when
        String actual = model.toString();
        // then
        assertEquals(expected, actual, description);
    }
}
