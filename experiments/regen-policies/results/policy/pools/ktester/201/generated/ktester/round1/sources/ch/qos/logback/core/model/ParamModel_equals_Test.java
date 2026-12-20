package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ParamModel_equals_Test {

    /**
     * Creates a {@link ParamModel} instance with the supplied {@code name}
     * and {@code value}. The {@code name} field belongs to the superclass
     * {@link NamedModel} and is set via reflection.
     *
     * @param name  the name to assign to the underlying {@code NamedModel}
     * @param value the value for the {@code ParamModel}
     * @return a fully initialised {@code ParamModel}
     */
    private static ParamModel createParamModel(String name, String value) {
        ParamModel model = new ParamModel();
        // ---- set the protected/private 'name' field of NamedModel ------------
        try {
            Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set name via reflection", e);
        }
        // ---- set the ParamModel specific 'value' field --------------------
        if (value != null) {
            model.setValue(value);
        }
        // if value is null we simply leave the default (null)
        return model;
    }

    /**
     * Supplies arguments for {@link #equals_valueScenarios(ParamModel, ParamModel, boolean, String)}.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>first {@link ParamModel}</li>
     *   <li>second {@link ParamModel}</li>
     *   <li>expected result of {@code first.equals(second)}</li>
     *   <li>description for the assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> valueScenarioProvider() {
        // common name for all scenarios (ensures super.equals() succeeds)
        final String commonName = "sameName";
        return Stream.of(// Both non‑null and equal
        Arguments.of(createParamModel(commonName, "sameValue"), createParamModel(commonName, "sameValue"), true, "Both non‑null and equal values should be considered equal"), // Both non‑null but different
        Arguments.of(createParamModel(commonName, "valueOne"), createParamModel(commonName, "valueTwo"), false, "Different non‑null values must make the objects unequal"), // Both null
        Arguments.of(createParamModel(commonName, null), createParamModel(commonName, null), true, "Both null values should be considered equal"), // One null, one non‑null
        Arguments.of(createParamModel(commonName, null), createParamModel(commonName, "nonNull"), false, "A null value paired with a non‑null value must be unequal"));
    }

    @Test
    void equals_sameReference_returnsTrue() {
        // given
        ParamModel param = new ParamModel();
        // when / then
        assertTrue(param.equals(param), "An object must be equal to itself (reference equality)");
    }

    @Test
    void equals_nullObject_returnsFalse() {
        // given
        ParamModel param = new ParamModel();
        // when / then
        assertFalse(param.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        // given
        ParamModel param = new ParamModel();
        Object other = "some string";
        // when / then
        assertFalse(param.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equals_differentValue_returnsFalse() {
        // given
        ParamModel first = new ParamModel();
        first.setValue("firstValue");
        ParamModel second = new ParamModel();
        // different value
        second.setValue("secondValue");
        // when / then
        assertFalse(first.equals(second), "ParamModels with different values must not be equal");
    }

    @Test
    void equals_sameValue_returnsTrue() {
        // given
        ParamModel first = new ParamModel();
        first.setValue("commonValue");
        ParamModel second = new ParamModel();
        // same value
        second.setValue("commonValue");
        // when / then
        assertTrue(first.equals(second), "ParamModels with the same value must be equal");
        // Symmetry check
        assertTrue(second.equals(first), "Equality must be symmetric");
    }

    @Test
    void equals_bothValuesNull_returnsTrue() {
        // given
        // value defaults to null
        ParamModel first = new ParamModel();
        // value defaults to null
        ParamModel second = new ParamModel();
        // when / then
        assertTrue(first.equals(second), "ParamModels with both values null must be equal");
    }

    @Test
    void equals_superEqualityFailure_returnsFalse() {
        // given: same value but different names (superclass field)
        ParamModel first = createParamModel("nameA", "val");
        ParamModel second = createParamModel("nameB", "val");
        // when / then
        assertFalse(first.equals(second), "Equality must fail when superclass (NamedModel) fields differ");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("valueScenarioProvider")
    void equals_valueScenarios(ParamModel first, ParamModel second, boolean expected, String description) {
        // when
        boolean actual = first.equals(second);
        // then
        assertEquals(expected, actual, description);
        // Additionally verify symmetry when expected is true
        if (expected) {
            assertTrue(second.equals(first), "Equality must be symmetric when result is true");
        }
    }
}
