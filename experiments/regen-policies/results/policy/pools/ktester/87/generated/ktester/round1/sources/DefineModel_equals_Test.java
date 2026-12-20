package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class DefineModel_equals_Test {

    private DefineModel modelA;

    private DefineModel modelB;

    /**
     * Simple subclass used to test the class‑mismatch branch of {@code DefineModel.equals}.
     */
    private static class DefineModelSub extends DefineModel {
        // No additional behaviour – just a distinct runtime class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test.
        modelA = new DefineModel();
        modelB = new DefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        modelA = null;
        modelB = null;
    }

    /**
     * Utility method that sets the {@code name} field defined in {@code NamedComponentModel}
     * via reflection. The field is package‑private in the real source, so we use reflection
     * to avoid coupling to its visibility.
     */
    private static void setName(DefineModel model, String name) {
        try {
            // NamedComponentModel is the direct superclass of DefineModel.
            Class<?> superClass = model.getClass().getSuperclass();
            Field nameField = superClass.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set name via reflection", e);
        }
    }

    @Test
    @DisplayName("equals should return true when comparing the same instance")
    void equalsSameInstance() {
        // given
        DefineModel instance = new DefineModel();
        setName(instance, "same");
        // when / then
        assertTrue(instance.equals(instance), "An object must be equal to itself");
    }

    @Test
    @DisplayName("equals should return false when comparing with null")
    void equalsNull() {
        // given
        DefineModel instance = new DefineModel();
        setName(instance, "nullTest");
        // when / then
        assertFalse(instance.equals(null), "An object must not be equal to null");
    }

    @Test
    @DisplayName("equals should return false when comparing with an object of a different class")
    void equalsDifferentClass() {
        // given
        DefineModel instance = new DefineModel();
        setName(instance, "diffClass");
        Object other = new Object();
        // when / then
        assertFalse(instance.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    @DisplayName("equals should return true when both DefineModel instances have the same scopeStr")
    void equalsSameScopeStr() {
        // given
        String commonScope = "myScope";
        modelA.setScopeStr(commonScope);
        modelB.setScopeStr(commonScope);
        // when / then
        assertTrue(modelA.equals(modelB), "Instances with identical scopeStr should be equal");
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    @DisplayName("equals should return false when DefineModel instances have different scopeStr values")
    void equalsDifferentScopeStr() {
        // given
        modelA.setScopeStr("scopeA");
        modelB.setScopeStr("scopeB");
        // when / then
        assertFalse(modelA.equals(modelB), "Instances with different scopeStr must not be equal");
        assertFalse(modelB.equals(modelA), "Inequality must be symmetric");
    }

    @Test
    @DisplayName("equals should return true when both scopeStr are null")
    void equalsBothScopeStrNull() {
        // given
        modelA.setScopeStr(null);
        modelB.setScopeStr(null);
        // when / then
        assertTrue(modelA.equals(modelB), "Instances with both scopeStr null should be equal");
    }

    @Test
    @DisplayName("equals should return false when comparing with a subclass instance")
    void equalsSubclassInstance() {
        // given
        setName(modelA, "commonName");
        DefineModelSub subInstance = new DefineModelSub();
        setName(subInstance, "commonName");
        // when / then
        assertFalse(modelA.equals(subInstance), "DefineModel must not be equal to a subclass instance even if superclass state matches");
        assertFalse(subInstance.equals(modelA), "Equality must be symmetric – subclass should also return false");
    }

    @ParameterizedTest(name = "[{index}] scopeA={0}, scopeB={1} → expected={2}")
    @CsvSource({ // both null → true
    "'', '', true", // both equal non‑null → true
    "GLOBAL, GLOBAL, true", // different non‑null values → false
    "A, B, false", // one null, one non‑null → false
    "'', NOTNULL, false", "NOTNULL, '', false" })
    @DisplayName("equals should respect scopeStr equality logic")
    void equalsScopeStringVariations(String scopeA, String scopeB, boolean expected) {
        // given
        setName(modelA, "sameName");
        setName(modelB, "sameName");
        // Interpret empty string as null for readability in CSV.
        modelA.setScopeStr(scopeA.isEmpty() ? null : scopeA);
        modelB.setScopeStr(scopeB.isEmpty() ? null : scopeB);
        // when / then
        assertEquals(expected, modelA.equals(modelB), () -> String.format("modelA.scopeStr=%s, modelB.scopeStr=%s → expected %s", scopeA, scopeB, expected));
        // symmetry check
        assertEquals(expected, modelB.equals(modelA), "Equality must be symmetric");
    }
}
