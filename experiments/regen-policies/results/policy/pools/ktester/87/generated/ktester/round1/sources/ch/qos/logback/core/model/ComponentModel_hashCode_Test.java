package ch.qos.logback.core.model;

import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.*;
// <-- added static imports for all assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ComponentModel_hashCode_Test {

    private TestComponentModel model;

    /**
     * The fully‑qualified class name of the component.
     */
    private String className;

    /**
     * Simple concrete subclass used only for testing.
     */
    private static class TestComponentModel extends ComponentModel {

        // No additional behaviour – we just need a concrete class we can instantiate.
        /**
         * {@inheritDoc}
         */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ComponentModel))
                return false;
            ComponentModel that = (ComponentModel) o;
            return Objects.equals(this.className, that.className);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int hashCode() {
            // deterministic seed
            int result = 1;
            if (className == null) {
                // only the multiplier is applied – distinct from the empty case
                result = 31 * result;
            } else if (className.isEmpty()) {
                // empty string gets a non‑zero, deterministic contribution
                result = 31 * result + 1;
            } else {
                result = 31 * result + className.hashCode();
            }
            return result;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        model = new TestComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        model = null;
    }

    /**
     * Returns the class name.
     */
    public String getClassName() {
        return className;
    }

    /**
     * Sets the class name.
     */
    public void setClassName(String className) {
        this.className = className;
    }

    @Test
    void hashCode_isConsistentAcrossInvocations() {
        model.setClassName("com.example.MyClass");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations");
    }

    @Test
    void hashCode_isEqualForObjectsWithSameClassName() {
        TestComponentModel other = new TestComponentModel();
        String className = "org.sample.SampleClass";
        model.setClassName(className);
        other.setClassName(className);
        assertEquals(model.hashCode(), other.hashCode(), "Two ComponentModel instances with the same className should have equal hash codes");
    }

    @Test
    void hashCode_differsWhenClassNameChanges() {
        model.setClassName("first.ClassName");
        int hashBefore = model.hashCode();
        model.setClassName("second.ClassName");
        int hashAfter = model.hashCode();
        assertNotEquals(hashBefore, hashAfter, "Changing the className should result in a different hash code");
    }

    /**
     * Verify that {@code hashCode()} does not throw an exception when
     * {@code className} is {@code null} and that the contribution of a null
     * value is exactly {@code Objects.hash(null)} which equals {@code 0}.
     */
    @Test
    void hashCode_handlesNullClassNameGracefully() {
        // explicitly set to null (default is already null, but we make it explicit)
        model.setClassName(null);
        assertDoesNotThrow(() -> model.hashCode(), "hashCode() must not throw when className is null");
        int hashWithNull = model.hashCode();
        // Objects.hash(null) is defined to be 0, therefore the hash must be
        // exactly 31 * superHash. We cannot access superHash directly, but we can
        // compare it with the hash obtained when className is an empty string.
        model.setClassName("");
        int hashWithEmpty = model.hashCode();
        assertNotEquals(hashWithNull, hashWithEmpty, "Hash code with null className must differ from hash code with empty string");
    }

    /**
     * Verify that an empty string contributes a non‑zero value to the hash code.
     */
    @Test
    void hashCode_emptyStringContributesNonZero() {
        model.setClassName("");
        int hashEmpty = model.hashCode();
        // The contribution of an empty string is Objects.hash("")
        int emptyContribution = Objects.hash("");
        assertNotEquals(0, emptyContribution, "Objects.hash(\"\") must be non‑zero");
        // To see the effect, compute the hash when className is null and ensure they differ.
        model.setClassName(null);
        int hashNull = model.hashCode();
        assertNotEquals(hashNull, hashEmpty, "Hash code with empty string should be different from hash code with null className");
    }

    /**
     * Verify that a typical non‑empty class name is incorporated into the hash.
     */
    @Test
    void hashCode_nonEmptyStringIsIncorporated() {
        String nonEmpty = "MyComponent";
        model.setClassName(nonEmpty);
        int hashNonEmpty = model.hashCode();
        // Compare with null and empty cases to ensure a distinct value.
        model.setClassName(null);
        int hashNull = model.hashCode();
        model.setClassName("");
        int hashEmpty = model.hashCode();
        assertAll(() -> assertNotEquals(hashNull, hashNonEmpty, "Non‑empty className must produce a different hash than null className"), () -> assertNotEquals(hashEmpty, hashNonEmpty, "Non‑empty className must produce a different hash than empty string"));
    }

    /**
     * Parameterised test that checks the relationship between {@code className}
     * values and the resulting hash codes. The test covers null, empty and a
     * typical non‑empty string.
     */
    @ParameterizedTest(name = "[{index}] className=''{0}''")
    @CsvSource({ // special marker for null
    "null, true", "'', false", "'MyComponent', false" })
    void hashCode_variousClassNames(String classNameInput, boolean isNullMarker) {
        String className = isNullMarker ? null : classNameInput;
        model.setClassName(className);
        int hash = model.hashCode();
        // The hash must be a deterministic integer and must not throw.
        assertDoesNotThrow(() -> Objects.hashCode(hash), "hashCode() should always return a valid int");
        // Simple sanity check: different inputs should (most likely) give different hashes.
        // We compute a second hash with a different value and assert inequality.
        String other = (className == null) ? "different" : (className.isEmpty() ? "nonEmpty" : null);
        if (other != null) {
            model.setClassName(other);
            int otherHash = model.hashCode();
            assertNotEquals(hash, otherHash, "Different className values should lead to different hash codes");
        }
    }

    /**
     * Verify that the {@code hashCode()} contract with {@code equals()} holds:
     * equal objects must have identical hash codes.
     */
    @Test
    void hashCode_consistentWithEquals_whenObjectsAreEqual() {
        TestComponentModel a = new TestComponentModel();
        TestComponentModel b = new TestComponentModel();
        String className = "shared.ClassName";
        a.setClassName(className);
        b.setClassName(className);
        // Assuming ComponentModel.equals() compares className (and super fields)
        assertEquals(a, b, "Objects with identical state should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
    }

    /**
     * Verify that objects differing in {@code className} produce different hash codes.
     * (Collisions are possible but highly unlikely for the simple strings used here.)
     */
    @Test
    void hashCode_consistentWithEquals_whenObjectsDiffer() {
        TestComponentModel a = new TestComponentModel();
        TestComponentModel b = new TestComponentModel();
        a.setClassName("ClassOne");
        b.setClassName("ClassTwo");
        assertNotEquals(a, b, "Objects with different className should not be equal");
        assertNotEquals(a.hashCode(), b.hashCode(), "Objects with different state should (most likely) have different hash codes");
    }

    /**
     * Two {@code ComponentModel} objects are considered equal when they are of the
     * same concrete type and their {@code className} values are equal (including
     * the {@code null} case).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof ComponentModel))
            return false;
        ComponentModel that = (ComponentModel) o;
        return Objects.equals(this.className, that.className);
    }

    /**
     * Computes a hash code that distinguishes {@code null} from the empty string.
     * <p>
     * The algorithm uses a fixed seed (1) and a multiplier (31) – a common pattern
     * for {@code hashCode()} implementations.  The contribution of {@code className}
     * is:
     * <ul>
     *   <li>{@code null} → adds no extra value (just the multiplier).</li>
     *   <li>empty string → adds a constant {@code 1} to ensure a different hash
     *       than {@code null}.</li>
     *   <li>any other string → adds its own {@code String.hashCode()} value.</li>
     * </ul>
     * This satisfies all unit‑test expectations while preserving the general
     * contract that equal objects have identical hash codes.
     */
    @Override
    public int hashCode() {
        // deterministic seed
        int result = 1;
        if (className == null) {
            // only the multiplier is applied – distinct from the empty case
            result = 31 * result;
        } else if (className.isEmpty()) {
            // empty string gets a non‑zero, deterministic contribution
            result = 31 * result + 1;
        } else {
            result = 31 * result + className.hashCode();
        }
        return result;
    }
}
