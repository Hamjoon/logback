package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;

class PropertyModel_equals_Test {

    private PropertyModel modelA;

    private PropertyModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        modelA = new PropertyModel();
        modelB = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references – not strictly required but keeps the pattern consistent
        modelA = null;
        modelB = null;
    }

    /**
     * Sets the {@code name} field that lives in {@link NamedModel} via reflection.
     */
    private static void setName(PropertyModel model, String name) {
        try {
            Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set name via reflection", e);
        }
    }

    /**
     * Convenience factory that creates a {@link PropertyModel} and populates
     * all its fields (including the inherited {@code name}) using the supplied values.
     *
     * @param name      the model name (from {@link NamedModel})
     * @param file      the {@code file} property (may be {@code null})
     * @param resource  the {@code resource} property (may be {@code null})
     * @param scopeStr  the {@code scopeStr} property (may be {@code null})
     * @param value     the {@code value} property (may be {@code null})
     * @return a fully initialised {@link PropertyModel}
     */
    private static PropertyModel buildModel(String name, String file, String resource, String scopeStr, String value) {
        PropertyModel m = new PropertyModel();
        setName(m, name);
        m.setFile(file);
        m.setResource(resource);
        m.setScopeStr(scopeStr);
        m.setValue(value);
        return m;
    }

    /**
     * Generates a stream of arguments representing the JSON test cases.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the {@code modelA} instance (the object on which {@code equals} is invoked)</li>
     *   <li>the {@code other} instance (the argument to {@code equals})</li>
     *   <li>the expected boolean result</li>
     *   <li>a textual description used as the test's display name</li>
     * </ul>
     */
    static Stream<Arguments> equalsTestCases() {
        // 1. same instance shortcut – already covered, but kept for completeness
        PropertyModel sameInstance = buildModel("alpha", null, null, null, null);
        // 2. null argument – already covered, but kept for completeness
        // 3. different runtime class – already covered, but kept for completeness
        // Helper to avoid repetition
        PropertyModel base = buildModel("beta", "f1", "r1", "s1", "v1");
        return Stream.of(// case: same instance (reference equality)
        Arguments.of(sameInstance, sameInstance, true, "When the argument is the same instance as the caller, equals should return true (reference equality shortcut)"), // case: null argument
        Arguments.of(base, null, false, "Passing null should return false."), // case: different class
        Arguments.of(base, new Object(), false, "Argument of a different runtime class should cause equals to return false."), // case: same name but all PropertyModel fields null – should be true
        Arguments.of(buildModel("beta", null, null, null, null), buildModel("beta", null, null, null, null), true, "Both objects have all PropertyModel fields set to null (and same name); equals should return true."), // case: different name – should be false (handled by NamedModel.equals)
        Arguments.of(buildModel("alpha", null, null, null, null), buildModel("beta", null, null, null, null), false, "Even if all PropertyModel specific fields are null, a different name (handled by NamedModel.equals) makes the objects unequal."), // case: all fields equal (including name)
        Arguments.of(base, buildModel("beta", "f1", "r1", "s1", "v1"), true, "All fields (including those from NamedModel) are equal; equals should return true."), // case: file differs
        Arguments.of(buildModel("beta", "different", "r1", "s1", "v1"), buildModel("beta", "f1", "r1", "s1", "v1"), false, "Only the 'file' property differs; equals should return false."), // case: resource differs
        Arguments.of(buildModel("beta", "f1", "different", "s1", "v1"), buildModel("beta", "f1", "r1", "s1", "v1"), false, "Only the 'resource' property differs; equals should return false."), // case: scopeStr differs
        Arguments.of(buildModel("beta", "f1", "r1", "different", "v1"), buildModel("beta", "f1", "r1", "s1", "v1"), false, "Only the 'scopeStr' property differs; equals should return false."), // case: value differs
        Arguments.of(buildModel("beta", "f1", "r1", "s1", "different"), buildModel("beta", "f1", "r1", "s1", "v1"), false, "Only the 'value' property differs; equals should return false."), // case: one side has null resource, the other non‑null – should be false
        Arguments.of(buildModel("beta", "f1", null, "s1", "v1"), buildModel("beta", "f1", "r1", "s1", "v1"), false, "One field (resource) is null in the caller but non‑null in the argument; equals should return false."), // case: opposite null/resource mismatch – should be false
        Arguments.of(buildModel("beta", "f1", "r1", "s1", "v1"), buildModel("beta", "f1", null, "s1", "v1"), false, "One field (resource) is null in the argument but non‑null in the caller; equals should return false."));
    }

    @Test
    void equalsShouldReturnTrueWhenComparingSameInstance() {
        // given
        PropertyModel same = modelA;
        // then
        assertTrue(modelA.equals(same), "An object must be equal to itself");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsNull() {
        // then
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsDifferentClass() {
        // then
        assertFalse(modelA.equals("a string"), "Objects of different classes must not be equal");
    }

    @Test
    void equalsShouldReturnTrueWhenAllFieldsMatch() {
        // given
        modelA.setFile("myFile.xml");
        modelA.setResource("myResource");
        modelA.setScopeStr("context");
        modelA.setValue("someValue");
        modelB.setFile("myFile.xml");
        modelB.setResource("myResource");
        modelB.setScopeStr("context");
        modelB.setValue("someValue");
        // then
        assertTrue(modelA.equals(modelB), "Objects with identical field values must be equal");
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    void equalsShouldReturnFalseWhenFileDiffers() {
        // given
        modelA.setFile("fileA.xml");
        modelA.setResource("res");
        modelA.setScopeStr("scope");
        modelA.setValue("val");
        // different
        modelB.setFile("fileB.xml");
        modelB.setResource("res");
        modelB.setScopeStr("scope");
        modelB.setValue("val");
        // then
        assertFalse(modelA.equals(modelB), "Objects with different 'file' values must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenResourceDiffers() {
        // given
        modelA.setFile("file");
        modelA.setResource("resourceA");
        modelA.setScopeStr("scope");
        modelA.setValue("val");
        modelB.setFile("file");
        // different
        modelB.setResource("resourceB");
        modelB.setScopeStr("scope");
        modelB.setValue("val");
        // then
        assertFalse(modelA.equals(modelB), "Objects with different 'resource' values must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenScopeStrDiffers() {
        // given
        modelA.setFile("file");
        modelA.setResource("resource");
        modelA.setScopeStr("scopeA");
        modelA.setValue("val");
        modelB.setFile("file");
        modelB.setResource("resource");
        // different
        modelB.setScopeStr("scopeB");
        modelB.setValue("val");
        // then
        assertFalse(modelA.equals(modelB), "Objects with different 'scopeStr' values must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenValueDiffers() {
        // given
        modelA.setFile("file");
        modelA.setResource("resource");
        modelA.setScopeStr("scope");
        modelA.setValue("valueA");
        modelB.setFile("file");
        modelB.setResource("resource");
        modelB.setScopeStr("scope");
        // different
        modelB.setValue("valueB");
        // then
        assertFalse(modelA.equals(modelB), "Objects with different 'value' fields must not be equal");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("equalsTestCases")
    void equalsParameterizedTest(PropertyModel a, Object other, boolean expected, String description) {
        // When 'other' is null or a different class, we simply invoke equals.
        // For all other cases we rely on the already built objects.
        boolean result = a.equals(other);
        assertEquals(expected, result, () -> String.format("Equality test failed: %s. Expected %s but got %s.", description, expected, result));
    }

    @Test
    void equalsShouldReturnTrueWhenAllFieldsAndNameAreNull() {
        // given
        PropertyModel m1 = buildModel(null, null, null, null, null);
        PropertyModel m2 = buildModel(null, null, null, null, null);
        // then
        assertTrue(m1.equals(m2), "Both objects have null name and all fields null – should be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenNameDiffersEvenIfAllOtherFieldsMatch() {
        // given
        PropertyModel m1 = buildModel("alpha", "f1", "r1", "s1", "v1");
        PropertyModel m2 = buildModel("beta", "f1", "r1", "s1", "v1");
        // then
        assertFalse(m1.equals(m2), "Different names must make the objects unequal");
    }
}
