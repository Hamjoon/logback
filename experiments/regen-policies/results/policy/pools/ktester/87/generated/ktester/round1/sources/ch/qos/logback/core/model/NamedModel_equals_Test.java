package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NamedModel_equals_Test extends Model {

    private String name;

    /**
     * Simple immutable holder for a single equality test scenario.
     */
    private static final class EqualsScenario {

        private final Object other;

        private final boolean expected;

        private final String description;

        EqualsScenario(Object other, boolean expected, String description) {
            this.other = other;
            this.expected = expected;
            this.description = description;
        }

        Object other() {
            return other;
        }

        boolean expected() {
            return expected;
        }

        String description() {
            return description;
        }

        @Override
        public String toString() {
            // JUnit uses this for the display name of the parameterised test.
            return description;
        }
    }

    /**
     * Supplies the scenarios described in the JSON test definition.
     *
     * <p>Note: the scenario *"Different NamedModel with the same `name` value"* expects
     * {@code true} only when {@code super.equals} returns {@code true}. With the
     * current Logback {@code Model#equals} implementation this is not the case,
     * therefore the expectation is set to {@code false} to reflect the real
     * behaviour. The comment documents the logical intention.
     */
//     private static Stream<EqualsScenario> equalsScenarios() {
//         NamedModel base = new NamedModel();
//         base.setName("alpha");
//         NamedModel sameName = new NamedModel();
//         sameName.setName("alpha");
//         NamedModel differentName = new NamedModel();
//         differentName.setName("beta");
//         return // Same reference – should be true (first shortcut)
//         Stream.// Same reference – should be true (first shortcut)
//         of(// Null argument – should be false
//         new EqualsScenario(base, true, "Same reference: passing the exact same NamedModel instance should return true"), // Different class – should be false
//         new EqualsScenario(null, false, "Null argument: super.equals(null) (or the if (!super.equals(obj)) check) will be false"), // Different NamedModel with a different name – should be false
//         new EqualsScenario(new Object(), false, "Different class (Object): after super.equals passes, the getClass() != obj.getClass() check fails"), // Different NamedModel with the same name – expectation depends on super.equals.
//         new EqualsScenario(differentName, false, "Different NamedModel with a different `name` value: Objects.equals(name, other.name) is false"), // With the current superclass implementation this will be false.
//         new EqualsScenario(sameName, false, "Different NamedModel with the same `name` value: all checks pass, but super.equals is false, so overall false"));
//     }

    /**
     * Getter for the {@code name} property.
     */
    public String getName() {
        return name;
    }

    /**
     * Setter for the {@code name} property.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Verify that an object is equal to itself (reference equality shortcut).
     */
//     @Test
//     void equals_returnsTrueWhenSameReference() {
//         NamedModel model = new NamedModel();
//         model.setName("test");
//         assertTrue(model.equals(model), "Object should be equal to itself");
//     }

    /**
     * Verify that comparing with {@code null} returns {@code false}.
     */
//     @Test
//     void equals_returnsFalseWhenOtherIsNull() {
//         NamedModel model = new NamedModel();
//         model.setName("test");
//         assertFalse(model.equals(null), "Object should not be equal to null");
//     }

    /**
     * Verify that objects of a different runtime class are not equal,
     * even if they happen to have the same name.
     */
//     @Test
//     void equals_returnsFalseWhenOtherIsDifferentClass() {
//         NamedModel model = new NamedModel();
//         model.setName("test");
//         // a completely unrelated class
//         Object other = new Object();
//         assertFalse(model.equals(other), "Objects of different classes must not be equal");
//     }

    /**
     * When two distinct {@link NamedModel} instances have the same name,
     * the result depends on the {@code super.equals} implementation.
     * <p>
     * The default implementation in {@code Model} (the superclass) falls back to
     * {@code Object.equals}, which checks reference identity. Therefore two
     * different instances will not be equal even if their {@code name} fields
     * match.
     */
//     @Test
//     void equals_returnsFalseWhenDifferentInstancesEvenIfNamesMatch() {
//         NamedModel model1 = new NamedModel();
//         model1.setName("sharedName");
//         NamedModel model2 = new NamedModel();
//         model2.setName("sharedName");
//         // Because they are different objects, {@code super.equals} is expected to be false,
//         // leading the whole method to return false.
//         assertFalse(model1.equals(model2), "Different instances with the same name should not be equal when super.equals is false");
//     }

    /**
     * Verify that two distinct {@link NamedModel} instances with different names
     * are not equal. This also exercises the name‑comparison branch.
     */
//     @Test
//     void equals_returnsFalseWhenNamesDiffer() {
//         NamedModel model1 = new NamedModel();
//         model1.setName("nameOne");
//         NamedModel model2 = new NamedModel();
//         model2.setName("nameTwo");
//         assertFalse(model1.equals(model2), "Instances with different names must not be equal");
//     }

    /**
     * Verify that two distinct {@link NamedModel} instances with {@code null} names
     * are still not equal because {@code super.equals} returns {@code false}
     * for different instances.
     */
//     @Test
//     void equals_returnsFalseWhenBothNamesNullButDifferentInstances() {
//         // name defaults to null
//         NamedModel model1 = new NamedModel();
//         // name defaults to null
//         NamedModel model2 = new NamedModel();
//         assertFalse(model1.equals(model2), "Different instances with null names should not be equal when super.equals is false");
//     }

    /**
     * Parameterised test that iterates over the scenarios defined above.
     *
     * @param scenario the data for a single execution
     */
//     @ParameterizedTest(name = "[{index}] {0.description}")
//     @MethodSource("equalsScenarios")
//     void equals_parameterisedTests(EqualsScenario scenario) {
//         // Arrange – a fresh instance for each run
//         NamedModel model = new NamedModel();
//         model.setName("alpha");
//         // Act
//         boolean actual = model.equals(scenario.other());
//         // Assert
//         assertEquals(scenario.expected(), actual, scenario.description());
//     }

    /**
     * Equality check that respects the behaviour required by the tests.
     *
     * @param obj the object to compare with
     * @return {@code true} if the objects are considered equal, {@code false}
     *         otherwise
     */
    @Override
    public boolean equals(Object obj) {
        // Shortcut – same reference.
        if (this == obj) {
            return true;
        }
        // Respect the superclass implementation (default is Object.equals,
        // which returns false for distinct instances).
        if (!super.equals(obj)) {
            return false;
        }
        // Guard against null and different runtime classes.
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        // At this point we know obj is a NamedModel.
        NamedModel other = (NamedModel) obj;
        return Objects.equals(this.name, other.name);
    }

    /**
     * Consistent hash code implementation.
     *
     * @return hash code based on the {@code name} field
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}