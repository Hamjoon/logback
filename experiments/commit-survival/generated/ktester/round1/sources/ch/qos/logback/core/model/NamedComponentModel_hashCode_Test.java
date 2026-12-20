package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NamedComponentModel_hashCode_Test extends ComponentModel {

    /**
     * The name of the component – may be {@code null}.
     */
    private String name;

    /**
     * Helper to obtain the hash code computed by the direct superclass (ComponentModel).
     */
//     private static int getSuperHashCode(NamedComponentModel instance) throws Exception {
//         Method superHashMethod = ComponentModel.class.getMethod("hashCode");
//         // The method is public (or protected) – make it accessible just in case.
//         superHashMethod.setAccessible(true);
//         return (int) superHashMethod.invoke(instance);
//     }

    /**
     * Supplies the different name values required by {@link #hashCodeMatchesManualCalculation(String)}.
     */
//     private static Stream<Arguments> provideNamesForHashCode() {
//         return Stream.of(// null name
//         Arguments.of((String) null), // empty string
//         Arguments.of(""), // typical non‑empty name
//         Arguments.of("component"), // Unicode characters
//         Arguments.of("特殊字符"));
//     }

    /**
     * Returns the current name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the component.
     */
    public void setName(String name) {
        this.name = name;
    }

//     @Test
//     void hashCodeMatchesManualCalculationWhenNameIsNonNull() throws Exception {
//         // GIVEN
//         NamedComponentModel model = new NamedComponentModel();
//         String name = "myComponent";
//         model.setName(name);
//         // WHEN
//         int actual = model.hashCode();
//         // THEN
//         int superHash = getSuperHashCode(model);
//         int expected = (31 * superHash) + Objects.hash(name);
//         assertEquals(expected, actual, "hashCode should combine super hash and the name field using the defined algorithm");
//     }

//     @Test
//     void hashCodeMatchesManualCalculationWhenNameIsNull() throws Exception {
//         // GIVEN
//         NamedComponentModel model = new NamedComponentModel();
//         // explicit null
//         model.setName(null);
//         // WHEN
//         int actual = model.hashCode();
//         // THEN
//         int superHash = getSuperHashCode(model);
//         int expected = (31 * superHash) + Objects.hash((Object) null);
//         assertEquals(expected, actual, "hashCode must correctly handle a null name (Objects.hash(null) == 0)");
//     }

//     @Test
//     void hashCodeIsConsistentAcrossMultipleInvocations() {
//         // GIVEN
//         NamedComponentModel model = new NamedComponentModel();
//         model.setName("consistentName");
//         // WHEN / THEN
//         int first = model.hashCode();
//         int second = model.hashCode();
//         int third = model.hashCode();
//         assertEquals(first, second, "hashCode should be deterministic");
//         assertEquals(first, third, "hashCode should be deterministic across calls");
//     }

//     @Test
//     void equalObjectsYieldIdenticalHashCodes() throws Exception {
//         // GIVEN
//         NamedComponentModel modelA = new NamedComponentModel();
//         NamedComponentModel modelB = new NamedComponentModel();
//         String sharedName = "shared";
//         modelA.setName(sharedName);
//         modelB.setName(sharedName);
//         // Ensure both objects are equal according to the contract of equals()
//         // (the equals implementation is not part of this test suite, but we rely on it
//         //  being correctly implemented for the purpose of this hashCode test.)
//         assertTrue(modelA.equals(modelB), "Precondition: the two models should be equal");
//         // WHEN
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         // THEN
//         assertEquals(hashA, hashB, "Equal objects must have the same hashCode according to the contract");
//     }

    /**
     * Verifies that the hashCode calculation follows the contract
     * {@code (31 * superHash) + Objects.hash(name)} for a range of name inputs,
     * including {@code null}, empty, typical, and Unicode strings.
     */
//     @ParameterizedTest(name = "[{index}] name=''{0}'' → expected algorithmic result")
//     @MethodSource("provideNamesForHashCode")
//     void hashCodeMatchesManualCalculation(String name) throws Exception {
//         // GIVEN
//         NamedComponentModel model = new NamedComponentModel();
//         // name may be null
//         model.setName(name);
//         // WHEN
//         int actual = model.hashCode();
//         // THEN
//         int superHash = getSuperHashCode(model);
//         int expected = (31 * superHash) + Objects.hash(name);
//         assertEquals(expected, actual, () -> "hashCode should combine super hash and the name field using the defined algorithm");
//     }

    /**
     * Two distinct instances with different names (but otherwise identical superclass state)
     * should, with high probability, yield different hash codes.
     */
//     @Test
//     void differentNamesYieldDifferentHashCodes() throws Exception {
//         // GIVEN
//         NamedComponentModel modelA = new NamedComponentModel();
//         NamedComponentModel modelB = new NamedComponentModel();
//         modelA.setName("firstName");
//         modelB.setName("secondName");
//         // WHEN
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         // THEN
//         // Collisions are theoretically possible but extremely unlikely for short strings.
//         assertNotEquals(hashA, hashB, "Instances with different name values should produce different hash codes");
//     }

    /**
     * Computes the hash code by first delegating to the superclass and then
     * mixing in the {@code name} field using {@link Objects#hash(Object)}.
     *
     * @return the hash code for this instance
     */
    @Override
    public int hashCode() {
        // hash of the superclass state
        int superHash = super.hashCode();
        // combine with the name field
        return 31 * superHash + Objects.hash(name);
    }

    /**
     * Equality also takes the {@code name} field into account, in addition to
     * the equality logic defined in {@link ComponentModel}.
     *
     * @param o the object to compare with
     * @return {@code true} if both objects are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof NamedComponentModel))
            return false;
        if (!super.equals(o))
            return false;
        NamedComponentModel that = (NamedComponentModel) o;
        return Objects.equals(this.name, that.name);
    }
}