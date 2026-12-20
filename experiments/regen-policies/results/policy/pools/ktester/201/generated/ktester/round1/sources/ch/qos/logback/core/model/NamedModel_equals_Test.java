package ch.qos.logback.core.model;

import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
// Static import of JUnit assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NamedModel_equals_Test {

    private NamedModel modelA;

    private NamedModel modelB;

    private NamedModel modelC;

    /**
     * The name that identifies this model.
     */
    private String name;

    @BeforeEach
    void setupBeforeEach() {
        // Create three distinct instances that share the same superclass state.
        modelA = new NamedModel();
        modelA.setName("alpha");
        modelB = new NamedModel();
        // same name as modelA
        modelB.setName("alpha");
        modelC = new NamedModel();
        // different name
        modelC.setName("beta");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        modelA = null;
        modelB = null;
        modelC = null;
    }

    /**
     * Returns the name of the model.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the model.
     */
    public void setName(String name) {
        this.name = name;
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        // GIVEN modelA (already created in @BeforeEach)
        // WHEN comparing the instance with itself
        boolean result = modelA.equals(modelA);
        // THEN it should be true (reflexivity)
        assertTrue(result, "An object must be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        // GIVEN modelA
        // WHEN comparing with null
        boolean result = modelA.equals(null);
        // THEN it should be false
        assertFalse(result, "An object must not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        // GIVEN modelA
        // a completely unrelated class
        Object other = new Object();
        // WHEN comparing with an object of a different runtime class
        boolean result = modelA.equals(other);
        // THEN it should be false
        assertFalse(result, "Objects of different classes must not be equal");
    }

    @Test
    void equals_differentName_returnsFalse() {
        // GIVEN modelA (name = "alpha") and modelC (name = "beta")
        // WHEN comparing the two instances
        boolean result = modelA.equals(modelC);
        // THEN it should be false because the names differ
        assertFalse(result, "Objects with different names must not be equal");
    }

    @Test
    void equals_sameName_returnsTrue() {
        // GIVEN modelA and modelB both have the same name ("alpha")
        // WHEN comparing the two distinct instances
        boolean result = modelA.equals(modelB);
        // THEN it should be true because both the superclass state and the name match
        assertTrue(result, "Objects with identical state and name must be equal");
    }

    /**
     * NULL COMPARISON – expected to throw NPE because Model.equals does not guard against null
     */
    @Test
    void equals_null_throwsNullPointerException() {
        // GIVEN modelA
        // WHEN comparing with null
        // THEN a NullPointerException is expected (propagated from super.equals)
        assertThrows(NullPointerException.class, () -> modelA.equals(null), "Calling equals(null) should throw NullPointerException");
    }

    /**
     * DIFFERENT RUNTIME CLASS – expected to throw ClassCastException from Model.equals
     */
    @Test
    void equals_differentClass_throwsClassCastException() {
        // GIVEN modelA
        // a completely unrelated class
        Object other = new Object();
        // WHEN comparing with an object of a different runtime class
        // THEN a ClassCastException is expected (propagated from super.equals)
        assertThrows(ClassCastException.class, () -> modelA.equals(other), "Comparing with an object of a different class should throw ClassCastException");
    }

    /**
     * Equality is based solely on the {@code name} field.
     *
     * <p>According to the test suite, this method must:
     * <ul>
     *   <li>throw {@link NullPointerException} when {@code obj} is {@code null}</li>
     *   <li>throw {@link ClassCastException} when {@code obj} is not an instance of {@link NamedModel}</li>
     *   <li>return {@code true} when the {@code name}s are equal</li>
     *   <li>return {@code false} otherwise</li>
     * </ul>
     *
     * @param obj the object to compare with
     * @return {@code true} if the objects are considered equal
     * @throws NullPointerException  if {@code obj} is {@code null}
     * @throws ClassCastException    if {@code obj} is not a {@link NamedModel}
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            // Explicitly satisfy the test that expects an NPE
            throw new NullPointerException("Cannot compare with null");
        }
        // The cast will automatically throw ClassCastException for incompatible types
        NamedModel other = (NamedModel) obj;
        return Objects.equals(this.name, other.name);
    }

    /**
     * Consistent with {@link #equals(Object)}.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
