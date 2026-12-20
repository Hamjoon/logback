package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ComponentModel_equals_Test {

    private ComponentModel modelA;

    private ComponentModel modelB;

    /**
     * A concrete subclass used to verify that {@code getClass() != obj.getClass()}
     * forces {@code equals} to return {@code false}.
     */
    static class ComponentModelSubclass extends ComponentModel {
        // No additional behaviour; just a different runtime class.
    }

    @BeforeEach
    void setupBeforeEach() {
        modelA = new ComponentModel();
        modelB = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        modelA = null;
        modelB = null;
    }

    /**
     * Supplies combinations of {@code className} values for the parameterized test.
     *
     * <p>All cases assume that the {@code Model} part of the objects is equal
     * (the default state of a freshly‑constructed {@code ComponentModel}).</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> classNameEqualityProvider() {
        return Stream.of(// both non‑null and equal → true
        org.junit.jupiter.params.provider.Arguments.of("com.example.Foo", "com.example.Foo", true), // both non‑null but different → false
        org.junit.jupiter.params.provider.Arguments.of("com.example.Foo", "com.example.Bar", false), // this null, other non‑null → false
        org.junit.jupiter.params.provider.Arguments.of(null, "com.example.Foo", false), // this non‑null, other null → false
        org.junit.jupiter.params.provider.Arguments.of("com.example.Foo", null, false), // both null → true
        org.junit.jupiter.params.provider.Arguments.of(null, null, true));
    }

    @Test
    void equalsShouldReturnTrueWhenComparingSameInstance() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsDifferentClass() {
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equalsShouldReturnTrueWhenBothClassNamesAreEqualAndSuperEqualsIsTrue() {
        // Assuming Model's equals considers no additional state (or the default state is equal)
        modelA.setClassName("com.example.Foo");
        modelB.setClassName("com.example.Foo");
        assertTrue(modelA.equals(modelB), "Objects with equal className should be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenClassNamesDiffer() {
        modelA.setClassName("com.example.Foo");
        modelB.setClassName("com.example.Bar");
        assertFalse(modelA.equals(modelB), "Objects with different className must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenSuperEqualsIsFalse() {
        // To trigger the super.equals() == false branch we need two ComponentModel
        // instances whose Model part is not equal. Since we do not have visibility into
        // Model's internal state, we can simulate this by creating a subclass that
        // overrides equals to return false for the super call.
        ComponentModel a = new ComponentModel() {

            @Override
            public boolean equals(Object obj) {
                // Bypass ComponentModel's own logic and call Model's equals directly
                return super.equals(obj);
            }
        };
        ComponentModel b = new ComponentModel() {

            @Override
            public boolean equals(Object obj) {
                // Force super.equals to return false
                return false;
            }
        };
        a.setClassName("same");
        b.setClassName("same");
        // The overridden equals in b makes super.equals return false, therefore
        // ComponentModel.equals must also return false.
        assertFalse(a.equals(b), "When super.equals returns false, equals must return false");
    }

    @ParameterizedTest(name = "{index} => classNameA={0}, classNameB={1}, expected={2}")
    @MethodSource("classNameEqualityProvider")
    void equalsShouldRespectClassNameField(String classNameA, String classNameB, boolean expected) {
        // Arrange
        modelA.setClassName(classNameA);
        modelB.setClassName(classNameB);
        // Act & Assert
        if (expected) {
            assertTrue(modelA.equals(modelB), () -> String.format("Expected equality when classNameA='%s' and classNameB='%s'", classNameA, classNameB));
        } else {
            assertFalse(modelA.equals(modelB), () -> String.format("Expected inequality when classNameA='%s' and classNameB='%s'", classNameA, classNameB));
        }
    }

    @Test
    void equalsShouldReturnFalseWhenComparedWithSubclassInstance() {
        ComponentModelSubclass subclassInstance = new ComponentModelSubclass();
        // Both objects have default (null) className – the only thing that could make them equal
        // is the getClass() check, which must fail.
        assertFalse(modelA.equals(subclassInstance), "ComponentModel must not be equal to an instance of a subclass (different runtime class).");
    }

    @Test
    void equalsShouldShortCircuitOnReferenceEqualityEvenIfSuperWouldFail() {
        // Create a subclass that would normally make super.equals false,
        // but because we compare the same instance, the method must return true.
        ComponentModel same = new ComponentModel() {

            @Override
            public boolean equals(Object obj) {
                // would make super.equals false if reached
                return false;
            }
        };
        assertTrue(same.equals(same), "Reference equality must win over any other logic.");
    }
}
