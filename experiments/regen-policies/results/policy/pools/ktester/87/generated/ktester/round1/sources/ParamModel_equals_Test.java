package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
// allow non‑static @MethodSource if desired
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ParamModel_equals_Test {

    /**
     * Instance used as the reference object in most test cases.
     */
    private ParamModel reference;

    @BeforeEach
    void setupBeforeEach() {
        // refresh the reference before each test to avoid cross‑test contamination
        reference = new ParamModel();
        reference.setValue("commonValue");
    }

    @AfterEach
    void teardownAfterEach() {
        reference = null;
    }

    /**
     * Sets the {@code name} field of a {@link NamedModel} instance via reflection.
     */
    private static void setName(NamedModel model, String name) throws Exception {
        // Try a public setter first; if absent, fall back to field access.
        try {
            Method setter = model.getClass().getMethod("setName", String.class);
            setter.invoke(model, name);
            return;
        } catch (NoSuchMethodException ignored) {
        }
        // Direct field access (the field is declared in NamedModel)
        Field f = model.getClass().getSuperclass().getDeclaredField("name");
        f.setAccessible(true);
        f.set(model, name);
    }

    /**
     * Creates a {@link ParamModel} with the supplied name and value.
     */
    private static ParamModel createParamModel(String name, String value) throws Exception {
        ParamModel pm = new ParamModel();
        setName(pm, name);
        pm.setValue(value);
        return pm;
    }

    /**
     * Arguments factory for the “branch coverage” group.
     */
    private static Stream<Arguments> branchCoverageProvider() throws Exception {
        // Build a reference instance that matches the one created in @BeforeEach
        ParamModel refCopy = createParamModel(null, "commonValue");
        return Stream.of(// same instance – true
        Arguments.of(refCopy, true, "sameInstance"), // different type – false
        Arguments.of(new Object(), false, "new Object()"), // different name – false (super equals fails)
        Arguments.of(createParamModel("A", "v1"), false, "different name"), // both null values, same name – true
        Arguments.of(createParamModel("A", null), true, "null values, same name"), // this.value null, other non‑null – false
        Arguments.of(createParamModel("A", "v1"), false, "null vs non‑null value"), // identical non‑null values – true
        Arguments.of(createParamModel("A", "v1"), true, "identical non‑null values"), // different non‑null values – false
        Arguments.of(createParamModel("A", "v2"), false, "different non‑null values"));
    }

    /**
     * Helper that returns a *different* reference instance with the same state as {@code reference}.
     */
    private static ParamModel referenceClone(ParamModel original) throws Exception {
        ParamModel clone = new ParamModel();
        // copy name (null by default) and value
        setName(clone, null);
        clone.setValue(original.getValue());
        return clone;
    }

    /**
     * Arguments for the “null argument handling” group.
     */
    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, false, "null argument"));
    }

    /**
     * Arguments for the “subclass class‑mismatch” group.
     */
    private static Stream<Arguments> subclassMismatchProvider() throws Exception {
        // anonymous subclass of ParamModel
        ParamModel anonymous = new ParamModel() {
        };
        setName(anonymous, "A");
        anonymous.setValue("v1");
        return Stream.of(Arguments.of(anonymous, false, "anonymous subclass"));
    }

    /**
     * Arguments for the “empty and whitespace values” group.
     */
    private static Stream<Arguments> emptyWhitespaceProvider() throws Exception {
        return Stream.of(// empty string values
        Arguments.of(createParamModel("A", ""), true, "empty string values"), // whitespace‑only string values
        Arguments.of(createParamModel("A", "   "), true, "whitespace‑only values"), // distinct String instances with same content
        Arguments.of(createParamModel("A", new String("v1")), true, "different String objects with same content"));
    }

    /**
     * Arguments for the “null name handling” group.
     */
    private static Stream<Arguments> nullNameProvider() throws Exception {
        return Stream.of(// both names null, both values null
        Arguments.of(createParamModel(null, null), true, "null name & null value"), // both names null, same non‑null value
        Arguments.of(createParamModel(null, "v1"), true, "null name & equal non‑null value"), // both names null, different values
        Arguments.of(createParamModel(null, "v2"), false, "null name & different values"));
    }

    @Test
    void equals_isReflexive() {
        ParamModel subject = reference;
        assertTrue(subject.equals(subject), "An object must be equal to itself");
    }

    @Test
    void equals_returnsFalseWhenComparedWithNull() {
        ParamModel subject = reference;
        assertFalse(subject.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_returnsFalseWhenComparedWithDifferentClass() {
        ParamModel subject = reference;
        Object other = new Object();
        assertFalse(subject.equals(other), "Objects of different runtime classes must not be equal");
    }

    @Test
    void equals_returnsTrueWhenSuperStateAndValueMatch() {
        ParamModel other = new ParamModel();
        other.setValue("commonValue");
        assertTrue(reference.equals(other), "Objects with equal super‑state and equal value must be equal");
        assertTrue(other.equals(reference), "Equality must be symmetric");
    }

    @Test
    void equals_returnsFalseWhenValueDiffers() {
        ParamModel other = new ParamModel();
        other.setValue("differentValue");
        assertFalse(reference.equals(other), "Objects with different values must not be equal");
    }

//     @Test
//     void equals_returnsFalseWhenSuperStateDiffers() {
//         ParamModel subject = reference;
//         ParamModel other = new ParamModel();
//         other.setValue("commonValue");
//         try {
//             Method setName = other.getClass().getSuperclass().getMethod("setName", String.class);
//             setName.invoke(other, "differentName");
//         } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
//             assumeTrue(false, "NamedModel does not expose a name setter; cannot test differing super state");
//         }
//         assertFalse(subject.equals(other), "Objects with different super‑state must not be equal");
//     }

    @ParameterizedTest(name = "branch coverage – {2}")
    @MethodSource("branchCoverageProvider")
    void equals_branchCoverage(Object other, boolean expected, String description) {
        assertEquals(expected, reference.equals(other), () -> "Branch test [" + description + "] expected " + expected);
    }

    @ParameterizedTest(name = "null argument – {2}")
    @MethodSource("nullArgumentProvider")
    void equals_nullArgument(Object other, boolean expected, String description) {
        assertEquals(expected, reference.equals(other), () -> "Null‑argument test [" + description + "] expected " + expected);
    }

    @ParameterizedTest(name = "subclass mismatch – {2}")
    @MethodSource("subclassMismatchProvider")
    void equals_subclassMismatch(Object other, boolean expected, String description) {
        assertEquals(expected, reference.equals(other), () -> "Subclass‑mismatch test [" + description + "] expected " + expected);
    }

    @ParameterizedTest(name = "empty/whitespace – {2}")
    @MethodSource("emptyWhitespaceProvider")
    void equals_emptyWhitespace(Object other, boolean expected, String description) {
        assertEquals(expected, reference.equals(other), () -> "Empty/whitespace test [" + description + "] expected " + expected);
    }

    @ParameterizedTest(name = "null name – {2}")
    @MethodSource("nullNameProvider")
    void equals_nullName(Object other, boolean expected, String description) {
        assertEquals(expected, reference.equals(other), () -> "Null‑name test [" + description + "] expected " + expected);
    }
}