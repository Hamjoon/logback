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
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DefineModel_hashCode_Test {

    private DefineModel modelA;

    private DefineModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Default instances used by the non‑parameterised tests.
        modelA = new DefineModel();
        modelB = new DefineModel();
        // Initialise both objects with the same (non‑null) scope string.
        String commonScope = "commonScope";
        modelA.setScopeStr(commonScope);
        modelB.setScopeStr(commonScope);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nullify references to help GC (not strictly necessary but keeps the pattern).
        modelA = null;
        modelB = null;
    }

    /**
     * Provides a matrix of scenarios covering:
     * <ul>
     *   <li>Both {@code name} and {@code scopeStr} equal (including {@code null}).</li>
     *   <li>Different {@code scopeStr} while {@code name} is equal.</li>
     *   <li>Different {@code name} while {@code scopeStr} is equal (or {@code null}).</li>
     * </ul>
     *
     * The last boolean indicates whether the two hash codes are expected
     * to be equal.
     */
    private static Stream<Arguments> hashCodeEqualityProvider() {
        return Stream.of(// 1. Both name and scopeStr are null → equal hash codes
        Arguments.of("null scope, same name", null, "component", null, "component", true), // 2. Same non‑null scopeStr and same name → equal hash codes
        Arguments.of("same non‑null scope, same name", "global", "service", "global", "service", true), // 3. Different scopeStr, same name → different hash codes
        Arguments.of("different scope, same name", "global", "service", "local", "service", false), // 4. Same (null) scopeStr, different name → different hash codes
        Arguments.of("null scope, different name", null, "alpha", null, "beta", false));
    }

    /**
     * Helper that uses reflection to set the {@code name} field declared in
     * {@link NamedComponentModel}. The field is package‑private in the
     * original library, so we make it accessible.
     */
    private static void setSuperName(DefineModel instance, String name) throws Exception {
        // NamedComponentModel is the direct superclass of DefineModel
        Class<?> superClass = instance.getClass().getSuperclass();
        Field nameField = superClass.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(instance, name);
    }

    @Test
    @DisplayName("hashCode() should be equal for objects with identical state")
    void hashCodeEqualityForIdenticalObjects() {
        // GIVEN – modelA and modelB are set up with the same scopeStr (done in @BeforeEach)
        // WHEN
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // THEN
        assertEquals(hashA, hashB, "Hash codes must match when both objects have identical state");
    }

    @Test
    @DisplayName("hashCode() should differ when scopeStr differs")
    void hashCodeDiffersWhenScopeChanges() {
        // GIVEN – change scopeStr only on modelB
        modelB.setScopeStr("differentScope");
        // WHEN
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // THEN
        assertNotEquals(hashA, hashB, "Hash codes should differ when the scopeStr values are not equal");
    }

    @Test
    @DisplayName("hashCode() should be consistent across multiple invocations")
    void hashCodeIsConsistent() {
        // GIVEN – a single model instance with a known scopeStr
        modelA.setScopeStr("stableScope");
        // WHEN
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        int third = modelA.hashCode();
        // THEN
        assertAll(() -> assertEquals(first, second, "First and second hash codes must be equal"), () -> assertEquals(second, third, "Second and third hash codes must be equal"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("hashCodeEqualityProvider")
    @DisplayName("hashCode() equality / inequality matrix")
    void hashCodeEqualityMatrix(String description, String obj1ScopeStr, String obj1Name, String obj2ScopeStr, String obj2Name, boolean expectEqual) throws Exception {
        // GIVEN – two fresh instances with the supplied state
        DefineModel obj1 = new DefineModel();
        DefineModel obj2 = new DefineModel();
        // Set scopeStr via the public setter
        obj1.setScopeStr(obj1ScopeStr);
        obj2.setScopeStr(obj2ScopeStr);
        // Set the superclass 'name' field via reflection
        setSuperName(obj1, obj1Name);
        setSuperName(obj2, obj2Name);
        // WHEN – compute hash codes
        int hash1 = obj1.hashCode();
        int hash2 = obj2.hashCode();
        // THEN – assert according to expectation
        if (expectEqual) {
            assertEquals(hash1, hash2, () -> "Expected equal hash codes for case: " + description);
        } else {
            assertNotEquals(hash1, hash2, () -> "Expected different hash codes for case: " + description);
        }
    }

    /**
     * Verifies that a single instance returns a stable hash code across
     * multiple calls, even when {@code scopeStr} is {@code null}.
     */
    @Test
    @DisplayName("hashCode() stability with null scopeStr")
    void hashCodeStabilityWithNullScope() throws Exception {
        // GIVEN – a model with null scopeStr and a specific name
        DefineModel model = new DefineModel();
        model.setScopeStr(null);
        setSuperName(model, "tracker");
        // WHEN – invoke hashCode several times
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        // THEN – all values must be identical
        assertAll(() -> assertEquals(first, second, "First and second hash codes must be equal"), () -> assertEquals(second, third, "Second and third hash codes must be equal"));
    }
}