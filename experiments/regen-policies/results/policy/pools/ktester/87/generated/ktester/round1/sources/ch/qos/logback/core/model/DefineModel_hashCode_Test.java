package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class DefineModel_hashCode_Test {

    private DefineModel modelA;

    private DefineModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test.
        modelA = new DefineModel();
        modelB = new DefineModel();
        // Initialise the common state.  The superclass (NamedComponentModel) does not
        // expose a public API in the provided snippet, but we can safely rely on the
        // default constructor and the public setter for the field that matters for
        // hashCode – {@code scopeStr}.
        modelA.setScopeStr("common-scope");
        modelB.setScopeStr("common-scope");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        modelA = null;
        modelB = null;
    }

    /**
     * Sets the {@code name} field defined in {@link NamedComponentModel}
     * via reflection. This allows us to test the contribution of the
     * superclass to the hash code without relying on a public setter.
     *
     * @param model the instance whose name should be set
     * @param name  the desired name value (may be {@code null})
     */
    private static void setSuperName(DefineModel model, String name) {
        try {
            Field nameField = NamedComponentModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set super name via reflection", e);
        }
    }

    /**
     * Invokes {@code NamedComponentModel#hashCode()} on the supplied instance
     * using reflection. This is needed to compute the expected value when
     * {@code scopeStr} is {@code null}.
     *
     * @param model the instance to query
     * @return the hash code calculated by the superclass implementation
     */
    private static int invokeSuperHashCode(DefineModel model) {
        try {
            Method superHash = NamedComponentModel.class.getDeclaredMethod("hashCode");
            superHash.setAccessible(true);
            return (int) superHash.invoke(model);
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke super hashCode via reflection", e);
        }
    }

    @Test
    void hashCode_isConsistentAcrossInvocations() {
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        assertEquals(first, second, "hashCode should return the same value on repeated calls");
    }

    @Test
    void hashCode_isEqualForEqualObjects() {
        // Both objects have identical state (same scopeStr and same super state).
        assertEquals(modelA, modelB, "Objects with identical state should be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal objects must have identical hash codes");
    }

    @Test
    void hashCode_changesWhenScopeStrChanges() {
        // Change the scope string only on one instance.
        modelB.setScopeStr("different-scope");
        // The objects are now different; hash codes should differ (highly likely).
        // We do not assert inequality as hash collisions are theoretically possible,
        // but we check that they are *not* equal in the typical case.
        assertNotEquals(modelA, modelB, "Objects with different scopeStr should not be equal");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Different objects should usually have different hash codes");
    }

    @Test
    @DisplayName("hashCode() returns the same int value on multiple invocations for the same object state")
    void testHashCodeConsistency() {
        DefineModel model = new DefineModel();
        model.setScopeStr("deterministic");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode() should be deterministic for a given object state");
    }

    @Test
    @DisplayName("hashCode() correctly handles a null scopeStr")
    void testHashCodeWithNullScope() {
        // scopeStr stays null
        DefineModel model = new DefineModel();
        int superHash = invokeSuperHashCode(model);
        // Objects.hash(null) == 0
        int expected = 31 * superHash + Objects.hash((Object) null);
        assertEquals(expected, model.hashCode(), "When scopeStr is null, hashCode should equal 31 * superHash");
    }

    @Test
    @DisplayName("Two instances with identical super fields and identical scopeStr have equal hash codes")
    void testHashCodeEqualitySameValues() {
        // Set the same name in the superclass for both instances.
        setSuperName(modelA, "shared-name");
        setSuperName(modelB, "shared-name");
        // Both already have the same scopeStr from @BeforeEach ("common-scope").
        assertEquals(modelA, modelB, "Objects with identical super fields and scopeStr should be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Hash codes must be equal for objects with identical state");
    }

    @Test
    @DisplayName("Hash codes differ when scopeStr differs while super fields are equal")
    void testHashCodeInequalityDifferentScope() {
        // Super fields stay equal (default name is null for both).
        modelA.setScopeStr("A");
        modelB.setScopeStr("B");
        assertNotEquals(modelA, modelB, "Objects with different scopeStr should not be equal");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Hash codes should differ when scopeStr differs");
    }

    @Test
    @DisplayName("Hash codes differ when superclass field (name) differs even if scopeStr is the same")
    void testHashCodeInequalityDifferentSuper() {
        // Give each instance a different name via reflection.
        setSuperName(modelA, "name-A");
        setSuperName(modelB, "name-B");
        // Keep scopeStr identical.
        modelA.setScopeStr("shared-scope");
        modelB.setScopeStr("shared-scope");
        assertNotEquals(modelA, modelB, "Objects with different super fields should not be equal");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Hash codes should differ when superclass state differs");
    }

    @Test
    @DisplayName("hashCode() reflects the current value of scopeStr after it is changed")
    void testHashCodeAfterMutableChange() {
        DefineModel model = new DefineModel();
        model.setScopeStr("initial");
        int hash1 = model.hashCode();
        model.setScopeStr("changed");
        int hash2 = model.hashCode();
        assertNotEquals(hash1, hash2, "hashCode must change after mutable field scopeStr is modified");
    }

    @ParameterizedTest(name = "hashCode with scopeStr=''{0}'' should be deterministic")
    @ValueSource(strings = { "alpha", "beta", "gamma", "" })
    @DisplayName("Deterministic hashCode for various non‑null scopeStr values")
    void hashCode_isDeterministicForVariousScopeStr(String scope) {
        DefineModel model = new DefineModel();
        model.setScopeStr(scope);
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, () -> "hashCode should be deterministic for scopeStr='" + scope + "'");
    }
}
