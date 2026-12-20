package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ParamModel_hashCode_Test {

    private ParamModel modelA;

    private ParamModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test
        modelA = new ParamModel();
        modelB = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        modelA = null;
        modelB = null;
    }

    /**
     * Helper that sets the {@code name} (inherited from {@link NamedModel})
     * and the {@code value} on a {@link ParamModel}.  The {@code name}
     * setter is not part of the public API in the snippet we received, so we
     * use reflection to stay safe.
     */
    private void configure(ParamModel model, String name, String value) {
        // set name (may be null)
        if (name != null) {
            try {
                // try a public setter first
                Method setName = model.getClass().getSuperclass().getMethod("setName", String.class);
                setName.invoke(model, name);
            } catch (NoSuchMethodException e) {
                // fallback to direct field access
                try {
                    Field nameField = model.getClass().getSuperclass().getDeclaredField("name");
                    nameField.setAccessible(true);
                    nameField.set(model, name);
                } catch (Exception ex) {
                    throw new RuntimeException("Unable to set name via reflection", ex);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to invoke setName", e);
            }
        }
        // set value (may be null)
        model.setValue(value);
    }

    private static Stream<Arguments> provideModelPairCases() {
        return Stream.of(// Group: ParamModel.hashCode() behavior
        Arguments.of(null, null, null, null, true, "Both name and value are null → identical hash codes"), Arguments.of("test", "alpha", "test", "alpha", true, "Identical non‑null name and value → identical hash codes"), Arguments.of("test", "alpha", "test", "beta", false, "Same name, different value → hash codes differ"), Arguments.of("first", "shared", "second", "shared", false, "Different name, same value → hash codes differ"), // Single‑model deterministic case is handled by the deterministic test
        Arguments.of(null, "nonNull", null, null, false, "Null value vs non‑null value (name null) → hash codes differ"), // Group: ParamModel.hashCode() additional cases
        Arguments.of("alpha", null, "alpha", null, true, "Same non‑null name, both values null → identical hash codes"), Arguments.of("alpha", null, "beta", null, false, "Different names, both values null → hash codes differ"), Arguments.of("gamma", "", "gamma", null, false, "Empty string vs null value → hash codes differ"), Arguments.of("delta", "", "delta", "", true, "Identical empty string values → hash codes equal"), Arguments.of("epsilon", "αβγ", "epsilon", "αβγ", true, "Identical Unicode strings → hash codes equal"), Arguments.of("zeta", "αβγ", "zeta", "δεζ", false, "Different Unicode strings → hash codes differ"));
    }

    private static Stream<Arguments> provideDeterministicCases() {
        // 1000‑character string
        String longString = "a".repeat(1000);
        return Stream.of(// Deterministic single‑model cases
        Arguments.of("constant", null, "Deterministic: same object with null value returns same hash on repeated calls"), Arguments.of("theta", longString, "Deterministic: same object with long string value returns same hash on repeated calls"));
    }

    @Test
    void hashCode_sameValueAndSameSuperState_shouldBeEqual() {
        // given
        String sharedValue = "testValue";
        modelA.setValue(sharedValue);
        modelB.setValue(sharedValue);
        // when
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // then
        assertEquals(hashA, hashB, "hashCode should be equal for two objects with identical state");
    }

    @Test
    void hashCode_differentValue_shouldUsuallyDiffer() {
        // given
        modelA.setValue("valueOne");
        modelB.setValue("valueTwo");
        // when
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // then
        // While hash collisions are theoretically possible, they are extremely unlikely
        // for distinct string values in this context.
        assertNotEquals(hashA, hashB, "hashCode should differ when the 'value' field differs");
    }

    @Test
    void hashCode_changesWhenValueIsModified() {
        // given
        modelA.setValue("initial");
        int initialHash = modelA.hashCode();
        // when
        modelA.setValue("modified");
        int modifiedHash = modelA.hashCode();
        // then
        assertNotEquals(initialHash, modifiedHash, "hashCode should change after modifying the 'value' field");
    }

    /**
     * Parameterised test that compares the hash codes of two distinct
     * {@link ParamModel} instances.
     *
     * @param nameA        name of the first model (null = not set)
     * @param valueA       value of the first model (null = not set)
     * @param nameB        name of the second model
     * @param valueB       value of the second model
     * @param expectEqual  true if the hash codes are expected to be equal
     * @param description  textual description used for the assertion message
     */
    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("provideModelPairCases")
    void hashCode_pairComparison(String nameA, String valueA, String nameB, String valueB, boolean expectEqual, String description) {
        configure(modelA, nameA, valueA);
        configure(modelB, nameB, valueB);
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        if (expectEqual) {
            assertEquals(hashA, hashB, description);
        } else {
            assertNotEquals(hashA, hashB, description);
        }
    }

    /**
     * Parameterised test that verifies deterministic behaviour: repeated
     * calls on the same instance must return the same int.
     *
     * @param name        name of the model (null = not set)
     * @param value       value of the model (null = not set)
     * @param description description for the assertion message
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideDeterministicCases")
    void hashCode_deterministic(String name, String value, String description) {
        configure(modelA, name, value);
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        assertEquals(first, second, description);
    }
}
