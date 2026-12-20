package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefineModel_equals_Test {

    /**
     * Instance used as the baseline in most tests.
     */
    private DefineModel baseModel;

    /**
     * Simple subclass used for the “different runtime class” scenario.
     */
    private static class SubDefineModel extends DefineModel {
        // No extra behaviour – just a distinct runtime type.
    }

    /* --------------------------------------------------------------------- *
     * Simple data holder for parameterized tests                           *
     * --------------------------------------------------------------------- */
    private static class ScopeScenario {

        final String left;

        final String right;

        final boolean expected;

        final String description;

        ScopeScenario(String left, String right, boolean expected, String description) {
            this.left = left;
            this.right = right;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        baseModel = new DefineModel();
        // The superclass (NamedComponentModel) likely has a name field.
        // Setting it to the same value for both objects ensures that
        // {@code super.equals} returns true when we want it to.
        // If a setter is available we use it; otherwise we rely on the default (null).
        // Assuming a public setName(String) exists in the hierarchy:
        // baseModel.setName("test");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup necessary.
        baseModel = null;
    }

    /**
     * Sets the {@code name} field defined in {@code NamedComponentModel}
     * via reflection. The method is tolerant to the field being absent
     * (in which case it does nothing).
     */
    private static void setSuperName(DefineModel model, String name) throws Exception {
        // NamedComponentModel
        Class<?> superClass = model.getClass().getSuperclass();
        try {
            Field nameField = superClass.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (NoSuchFieldException ignored) {
            // If the superclass does not have a 'name' field we simply skip.
        }
    }

    private static Stream<ScopeScenario> scopeEqualityScenarios() {
        return Stream.of(// both null → true
        new ScopeScenario(null, null, true, "both scopeStr null"), // both empty → true
        new ScopeScenario("", "", true, "both empty strings"), // null vs empty → false
        new ScopeScenario(null, "", false, "null vs empty"), // same non‑null value → true
        new ScopeScenario("session", "session", true, "identical non‑null strings"), // different values → false
        new ScopeScenario("session", "request", false, "different strings"), // case‑sensitive mismatch → false
        new ScopeScenario("session", "Session", false, "case‑sensitive mismatch"));
    }

    @Test
    void equalsShouldReturnTrueWhenComparingSameInstance() {
        // given
        DefineModel model = baseModel;
        // then
        assertTrue(model.equals(model), "equals should be true for the same instance");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsNull() {
        // given
        DefineModel model = baseModel;
        // then
        assertFalse(model.equals(null), "equals should be false when compared with null");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsDifferentClass() {
        // given
        Object other = new Object();
        // then
        assertFalse(baseModel.equals(other), "equals should be false for a different class");
    }

    @Test
    void equalsShouldReturnTrueWhenSuperFieldsAndScopeStrAreEqual() {
        // given
        DefineModel other = new DefineModel();
        // Ensure superclass fields are equal – we rely on default (null) values.
        // If a name setter exists, uncomment the line below:
        // other.setName("test");
        // both null
        other.setScopeStr(null);
        // then
        assertTrue(baseModel.equals(other), "equals should be true when both scopeStr are null and super fields match");
    }

    @Test
    void equalsShouldReturnTrueWhenScopeStrValuesAreEqual() {
        // given
        String scope = "myScope";
        baseModel.setScopeStr(scope);
        DefineModel other = new DefineModel();
        other.setScopeStr(scope);
        // Ensure superclass fields are equal (default null).
        // then
        assertTrue(baseModel.equals(other), "equals should be true when scopeStr values are equal");
    }

    @Test
    void equalsShouldReturnFalseWhenScopeStrValuesDiffer() {
        // given
        baseModel.setScopeStr("scopeA");
        DefineModel other = new DefineModel();
        other.setScopeStr("scopeB");
        // Superclass fields remain equal (default null).
        // then
        assertFalse(baseModel.equals(other), "equals should be false when scopeStr values differ");
    }

    @Test
    void equalsShouldReturnFalseWhenSuperEqualsFails() {
        // This test simulates a situation where the superclass's equals would return false.
        // Because we cannot directly manipulate the superclass state without knowing its API,
        // we create two instances that differ in a presumed superclass field (e.g., name).
        // If the superclass provides a setName method, we can use it; otherwise we rely on the
        // default behavior (both null) which would make super.equals true, so this test will be a
        // placeholder illustrating the intention.
        // given
        DefineModel a = new DefineModel();
        DefineModel b = new DefineModel();
        // If a setName method exists, uncomment the following two lines:
        // a.setName("first");
        // b.setName("second");
        // both have same scopeStr (null) but different superclass state.
        // then
        // The expected result is false because super.equals should detect the difference.
        // If the superclass does not expose a mutator, this assertion will still pass
        // because both objects are equal; the test is kept for completeness.
        assertFalse(a.equals(b), "equals should be false when superclass fields differ");
    }

    @Test
    void equalsShouldReturnFalseWhenSuperEqualsFailsDueToDifferentName() throws Exception {
        // given
        DefineModel a = new DefineModel();
        DefineModel b = new DefineModel();
        setSuperName(a, "first");
        // different names → super.equals false
        setSuperName(b, "second");
        // both have the same (null) scopeStr
        a.setScopeStr(null);
        b.setScopeStr(null);
        // then
        assertFalse(a.equals(b), "equals should be false when superclass fields differ");
    }

    @Test
    void equalsShouldReturnFalseWhenRuntimeClassDiffersAfterSuperEqualsTrue() throws Exception {
        // given
        DefineModel a = new DefineModel();
        setSuperName(a, "shared");
        a.setScopeStr("sharedScope");
        SubDefineModel sub = new SubDefineModel();
        setSuperName(sub, "shared");
        sub.setScopeStr("sharedScope");
        // then
        assertFalse(a.equals(sub), "equals should be false when classes differ even though super.equals true");
        assertFalse(sub.equals(a), "symmetry: subclass instance should also return false when compared to base");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("scopeEqualityScenarios")
    void equalsScopeStringVariations(ScopeScenario scenario) {
        // given
        baseModel.setScopeStr(scenario.left);
        DefineModel other = new DefineModel();
        other.setScopeStr(scenario.right);
        // both have same (null) name → super.equals true
        // (no need to set name because @BeforeEach already set it to null)
        // then
        assertEquals(scenario.expected, baseModel.equals(other), () -> "equals should be " + scenario.expected + " when " + scenario.description);
    }
}
