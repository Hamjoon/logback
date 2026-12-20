package ch.qos.logback.core.model;

import java.util.Objects;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Tests for {@link ParamModel#hashCode()}.
 */
@ExtendWith(MockitoExtension.class)
class ParamModel_hashCode_Test extends NamedModel {

    private ParamModel paramModel;

    /**
     * The value associated with this parameter (used only inside the test class).
     */
    private String value;

    @BeforeEach
    void setupBeforeEach() {
        // ParamModel has a public no‑arg constructor (as used throughout the
        // Logback code base). If a different constructor is required, adjust
        // the instantiation accordingly.
        paramModel = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        paramModel = null;
    }

    /**
     * Parameter source that builds the combinations described in the JSON
     * test‑case document. Each {@link Arguments} contains:
     * <ul>
     *   <li>the {@code name} to be set on the {@link NamedModel} part (may be {@code null})</li>
     *   <li>the {@code value} to be set via {@link ParamModel#setValue(String)} (may be {@code null})</li>
     *   <li>a human‑readable description for the assertion message</li>
     * </ul>
     */
    static Stream<Arguments> hashCodeScenarios() {
        // for the “long string value” case
        String longString = "a".repeat(1000);
        return Stream.of(
                arguments(null, null, "Both name and value are null; hash should be 31*superHash + 0"),
                arguments(null, "testValue", "Name null, value non‑null; hash should be 31*superHash + value.hashCode()"),
                arguments("paramName", null, "Name non‑null, value null; hash should be 31*superHash + 0"),
                arguments("paramName", "value123", "Both name and value non‑null; hash should be 31*superHash + value.hashCode()"),
                arguments(null, "", "Empty string value; hash should be 31*superHash + \"\".hashCode()"),
                arguments(null, "!@#$%^&*()", "Special characters in value; hash should be 31*superHash + specialString.hashCode()"),
                arguments(null, longString, "Long string value; hash should be 31*superHash + longString.hashCode()")
        );
    }

    /**
     * Returns the current value (used only inside the test class).
     */
    public String getValue() {
        return value;
    }

    /**
     * Sets the value; may be {@code null} (used only inside the test class).
     */
    public void setValue(String value) {
        this.value = value;
    }

    @Test
    void hashCode_isConsistent() {
        // Given
        paramModel.setValue("consistent");
        // When
        int first = paramModel.hashCode();
        int second = paramModel.hashCode();
        // Then
        assertEquals(first, second, "hashCode should be consistent across multiple invocations");
    }

    @Test
    void hashCode_sameValueProducesSameResult() {
        // Given
        paramModel.setValue("same");
        ParamModel other = new ParamModel();
        other.setValue("same");
        // When
        int hash1 = paramModel.hashCode();
        int hash2 = other.hashCode();
        // Then
        assertEquals(hash1, hash2, "Two ParamModel instances with identical values should have identical hash codes");
    }

    @Test
    void hashCode_differentValueProducesDifferentResult() {
        // Given
        paramModel.setValue("foo");
        ParamModel other = new ParamModel();
        other.setValue("bar");
        // When
        int hash1 = paramModel.hashCode();
        int hash2 = other.hashCode();
        // Then
        // While hash collisions are theoretically possible, they are extremely unlikely
        // for distinct short strings in this context, so we assert inequality.
        assertNotEquals(hash1, hash2, "ParamModel instances with different values should have different hash codes");
    }

    @Test
    void hashCode_nullValueHandledCorrectly() {
        // Given
        paramModel.setValue(null);
        // also null by default
        ParamModel other = new ParamModel();
        // When
        int hash1 = paramModel.hashCode();
        int hash2 = other.hashCode();
        // Then
        assertEquals(hash1, hash2, "ParamModel instances with null values should produce the same hash code");
    }

    /**
     * Verifies that {@link ParamModel#hashCode()} follows the contract
     * {@code 31 * super.hashCode() + Objects.hash(value)} for a variety of
     * {@code name} / {@code value} combinations.
     *
     * @param name        the name to set on the superclass (may be {@code null})
     * @param value       the value to set on the {@link ParamModel} instance (may be {@code null})
     * @param description textual description used in the assertion message
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("hashCodeScenarios")
    void hashCode_variousCombinations(String name, String value, String description) throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣ Set the inherited 'name' field via reflection.
        // -----------------------------------------------------------------
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(paramModel, name);

        // -----------------------------------------------------------------
        // 2️⃣ Set the ParamModel's own 'value' field using the public setter.
        // -----------------------------------------------------------------
        paramModel.setValue(value);

        // -----------------------------------------------------------------
        // 3️⃣ Compute the expected hash using the exact algorithm from the
        //    implementation (avoid hard‑coding numbers to keep the test robust).
        // -----------------------------------------------------------------
        // Invoke NamedModel.hashCode() directly (bypassing ParamModel.override)
        Method superHashMethod = NamedModel.class.getDeclaredMethod("hashCode");
        superHashMethod.setAccessible(true);
        int superHash = (int) superHashMethod.invoke(paramModel);
        int expected = 31 * superHash + Objects.hash(value);

        // -----------------------------------------------------------------
        // 4️⃣ Assert that ParamModel.hashCode() matches the expected value.
        // -----------------------------------------------------------------
        int actual = paramModel.hashCode();
        assertEquals(expected, actual, description);
    }

    /**
     * Computes the hash code according to the contract verified by the test suite:
     *
     * <pre>
     *   31 * super.hashCode() + Objects.hash(value)
     * </pre>
     *
     * <p>Using {@code Objects.hash(value)} guarantees that a {@code null} value
     * contributes {@code 0} to the final hash, matching the expectations of the
     * parameterised test.
     *
     * @return the hash code for this {@code ParamModel}
     */
    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Objects.hash(value);
    }

    /**
     * Equality is defined in terms of the {@code name} field defined in
     * {@link NamedModel} and the {@code value} field defined in this class.
     *
     * @param o the object to compare with
     * @return {@code true} if both objects are {@code ParamModel}s with equal
     *         {@code name} and {@code value}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ParamModel))
            return false;
        if (!super.equals(o))
            return false;
        ParamModel that = (ParamModel) o;
        return Objects.equals(this.value, that.value);
    }

    /**
     * Mirrors the state of another {@link Model}.  The original Logback
     * implementation delegates to {@link NamedModel#mirror(Model)} and then
     * copies the {@code value} field if the source is a {@code ParamModel}.
     *
     * @param other the model to mirror
     */
    @Override
    protected void mirror(Model other) {
        super.mirror(other);
        if (other instanceof ParamModel) {
            this.value = ((ParamModel) other).value;
        }
    }
}