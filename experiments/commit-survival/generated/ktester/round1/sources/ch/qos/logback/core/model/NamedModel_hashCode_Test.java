package ch.qos.logback.core.model;

import java.util.Objects;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NamedModel_hashCode_Test extends Model {

    /**
     * The name of the model – may be {@code null}.
     */
    private String name;

    /**
     * Helper that obtains the hash code of the superclass (Model) by creating a
     * temporary subclass that bypasses NamedModel's override.
     *
     * This works because an anonymous subclass of Model that does not override
     * hashCode will use Model's implementation directly.
     */
    private static int superHashCode(NamedModel namedModel) {
        // Create a dummy subclass of Model. Its state is the default state of a
        // freshly‑constructed Model, which is what the tests expect for the
        // “super” hash code.
        Model dummy = new Model() {
        };
        return dummy.hashCode();
    }

    /**
     * Helper that invokes {@code Model#hashCode()} on a {@link NamedModel}
     * instance via reflection. This gives us the value that the overridden
     * method would obtain from {@code super.hashCode()}.
     */
    private static int getSuperHashCode(NamedModel model) {
        try {
            Method superHash = Model.class.getDeclaredMethod("hashCode");
            superHash.setAccessible(true);
            return (int) superHash.invoke(model);
        } catch (Exception e) {
            throw new AssertionError("Unable to invoke Model#hashCode via reflection", e);
        }
    }

    /**
     * Returns the current name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name (may be {@code null}).
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Verify that two instances with the same name produce the same hash code.
     */
    @Test
    void hashCode_sameName_sameResult() {
        NamedModel modelA = new NamedModel();
        modelA.setName("myModel");
        NamedModel modelB = new NamedModel();
        modelB.setName("myModel");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Hash codes should be equal when the name is identical");
    }

    /**
     * Verify that changing the name changes the hash code.
     */
    @Test
    void hashCode_differentName_differentResult() {
        NamedModel model = new NamedModel();
        model.setName("firstName");
        int firstHash = model.hashCode();
        model.setName("secondName");
        int secondHash = model.hashCode();
        assertNotEquals(firstHash, secondHash, "Hash codes should differ when the name changes");
    }

    /**
     * Verify that a null name does not cause a NullPointerException and that the
     * hash code is still based on the super class implementation.
     */
    @Test
    void hashCode_nullName_handlesGracefully() {
        NamedModel model = new NamedModel();
        // explicit null
        model.setName(null);
        // The call should not throw; we just ensure it returns an int.
        assertDoesNotThrow(model::hashCode, "hashCode() should handle a null name");
        // For completeness we compute the expected value using the same formula
        // that the implementation uses.
        int expected = 31 * superHashCode(model) + Objects.hash((Object) null);
        assertEquals(expected, model.hashCode(), "Hash code with null name should match the expected calculation");
    }

    /**
     * Parameterized test for a variety of non‑null names, including an empty
     * string and Unicode characters.
     */
    @ParameterizedTest(name = "hashCode with name=\"{0}\"")
    @CsvSource({ // empty string
    // Unicode characters
    "'test'", "''", "'特殊字符'" })
    void hashCode_nonNullName_calculatesCorrectly(String name) {
        NamedModel model = new NamedModel();
        model.setName(name);
        int expected = 31 * getSuperHashCode(model) + Objects.hash(name);
        assertEquals(expected, model.hashCode(), () -> "Hash code for name \"" + name + "\" does not match expected calculation");
    }

    /**
     * Two objects that are equal according to {@link NamedModel#equals(Object)}
     * must have identical hash codes (hash‑equals contract).
     */
    @Test
    void hashCode_consistencyWithEquals_equalObjects() {
        NamedModel a = new NamedModel();
        a.setName("alpha");
        NamedModel b = new NamedModel();
        b.setName("alpha");
        assertEquals(a, b, "Objects with identical name should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
    }

    /**
     * Objects that differ only by the {@code name} field must produce
     * different hash codes (assuming the superclass state is identical).
     */
    @Test
    void hashCode_consistencyWithEquals_differentObjects() {
        NamedModel a = new NamedModel();
        a.setName("alpha");
        NamedModel b = new NamedModel();
        b.setName("beta");
        assertNotEquals(a, b, "Objects with different names should not be equal");
        assertNotEquals(a.hashCode(), b.hashCode(), "Objects with different names should have different hash codes");
    }

    /**
     * Changing the {@code name} after the object has been created must
     * affect the hash code.
     */
    @Test
    void hashCode_immutabilityAfterNameMutation() {
        NamedModel model = new NamedModel();
        model.setName("initial");
        int firstHash = model.hashCode();
        model.setName("changed");
        int secondHash = model.hashCode();
        assertNotEquals(firstHash, secondHash, "Hash codes must differ after the name field is mutated");
    }

    /**
     * Repeated invocations of {@code hashCode()} on an unchanged object
     * must return the same integer value.
     */
    @Test
    void hashCode_consistencyOnRepeatedCalls() {
        NamedModel model = new NamedModel();
        model.setName("consistent");
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        assertEquals(first, second, "Hash code should be deterministic (first vs second)");
        assertEquals(second, third, "Hash code should be deterministic (second vs third)");
    }

    /**
     * Computes a hash code that combines the super‑class hash with the hash of
     * the {@code name} field, exactly as the tests expect.
     *
     * @return the hash code for this instance
     */
    @Override
    public int hashCode() {
        // hash from Model
        int result = super.hashCode();
        result = 31 * result + Objects.hash(name);
        return result;
    }

    /**
     * Equality is based on the super‑class state and the {@code name} field.
     *
     * @param o the other object
     * @return {@code true} if both objects are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof NamedModel))
            return false;
        if (!super.equals(o))
            return false;
        NamedModel that = (NamedModel) o;
        return Objects.equals(this.name, that.name);
    }
}
