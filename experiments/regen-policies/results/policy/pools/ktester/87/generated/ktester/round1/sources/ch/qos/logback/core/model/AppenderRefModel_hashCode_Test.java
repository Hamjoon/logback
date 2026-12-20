package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class AppenderRefModel_hashCode_Test extends NamedModel {

    /**
     * The name of the appender this model refers to.
     */
    private String ref;

    /**
     * Returns the value that {@code super.hashCode()} would produce for the given
     * {@link AppenderRefModel} instance. The method uses reflection to invoke the
     * {@code hashCode()} implementation declared in {@link Model}, bypassing the
     * overriding implementation in {@link AppenderRefModel}.
     */
    private static int getSuperHash(AppenderRefModel model) throws Exception {
        var superHashMethod = Model.class.getDeclaredMethod("hashCode");
        superHashMethod.setAccessible(true);
        return (int) superHashMethod.invoke(model);
    }

    /**
     * Supplies a range of {@code ref} values covering the groups described in the
     * JSON test‑case specification.
     */
//     private static Stream<Arguments> provideRefValues() {
//         return Stream.of(// null handling
//         Arguments.of((String) null), // regular non‑null string
//         Arguments.of("myAppender"), // empty string
//         Arguments.of(""), // whitespace only
//         Arguments.of("   "), // long alphanumeric
//         Arguments.of("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"), // Unicode characters
//         Arguments.of("προσωπικό"));
//     }

    /**
     * Returns the current {@code ref} value.
     */
    public String getRef() {
        return ref;
    }

    /**
     * Sets the {@code ref} value.
     */
    public void setRef(String ref) {
        this.ref = ref;
    }

//     @Test
//     void hashCode_isConsistentAcrossMultipleInvocations() {
//         AppenderRefModel model = new AppenderRefModel();
//         model.setRef("consistentRef");
//         int first = model.hashCode();
//         int second = model.hashCode();
//         int third = model.hashCode();
//         assertEquals(first, second, "hashCode should be consistent across calls");
//         assertEquals(first, third, "hashCode should be consistent across calls");
//     }

//     @Test
//     void hashCode_isEqualWhenObjectsAreEqual() {
//         AppenderRefModel model1 = new AppenderRefModel();
//         model1.setRef("sharedRef");
//         AppenderRefModel model2 = new AppenderRefModel();
//         model2.setRef("sharedRef");
//         assertTrue(model1.equals(model2), "Objects with the same ref should be equal");
//         assertEquals(model1.hashCode(), model2.hashCode(), "Equal objects must return the same hash code");
//     }

//     @Test
//     void hashCode_differsWhenRefDiffers() {
//         AppenderRefModel model1 = new AppenderRefModel();
//         model1.setRef("refOne");
//         AppenderRefModel model2 = new AppenderRefModel();
//         model2.setRef("refTwo");
//         assertFalse(model1.equals(model2), "Objects with different refs should not be equal");
//         // Not required that hash codes differ, but they usually do.
//         assertNotEquals(model1.hashCode(), model2.hashCode(), "Objects with different refs are expected to have different hash codes");
//     }

//     @Test
//     void hashCode_handlesNullRefGracefully() {
//         AppenderRefModel modelWithNull = new AppenderRefModel();
//         AppenderRefModel anotherWithNull = new AppenderRefModel();
//         assertEquals(modelWithNull.hashCode(), anotherWithNull.hashCode(), "Hash codes should be equal when both refs are null");
//     }

    // ------------------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] ref = {0}")
//     @MethodSource("provideRefValues")
//     @DisplayName("hashCode correctly incorporates various ref values")
//     void hashCode_incorporatesRefCorrectly(String ref) throws Exception {
//         AppenderRefModel model = new AppenderRefModel();
//         model.setRef(ref);
//         int superHash = getSuperHash(model);
//         int expected = (31 * superHash) + Objects.hash(ref);
//         int actual = model.hashCode();
//         assertEquals(expected, actual, () -> "hashCode should equal (31 * superHash) + Objects.hash(ref) for ref = " + ref);
//     }

    // ------------------------------------------------------------------------
//     @Test
//     @DisplayName("hashCode changes after ref mutation")
//     void hashCode_changesAfterRefMutation() {
//         AppenderRefModel model = new AppenderRefModel();
//         model.setRef("initialRef");
//         int before = model.hashCode();
//         model.setRef("modifiedRef");
//         int after = model.hashCode();
//         assertNotEquals(before, after, "hashCode after setRef(\"modifiedRef\") should differ from the hashCode before mutation");
//     }

    // ------------------------------------------------------------------------
//     @Test
//     @DisplayName("equal objects produce identical hash codes")
//     void hashCode_equalObjectsProduceSameHash() {
//         AppenderRefModel model1 = new AppenderRefModel();
//         model1.setRef("sharedRef");
//         AppenderRefModel model2 = new AppenderRefModel();
//         model2.setRef("sharedRef");
//         assertTrue(model1.equals(model2), "Objects with the same ref should be equal");
//         assertEquals(model1.hashCode(), model2.hashCode(), "Equal objects must return the same hash code");
//     }

    // ------------------------------------------------------------------------
//     @Test
//     @DisplayName("different refs lead to different hash codes")
//     void hashCode_differentRefsYieldDifferentHash() {
//         AppenderRefModel modelA = new AppenderRefModel();
//         modelA.setRef("refOne");
//         AppenderRefModel modelB = new AppenderRefModel();
//         modelB.setRef("refTwo");
//         assertFalse(modelA.equals(modelB), "Objects with different refs should not be equal");
//         assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Objects with different refs are expected to have different hash codes");
//     }

    // ------------------------------------------------------------------------
//     @Test
//     @DisplayName("hash codes are equal when both refs are null")
//     void hashCode_nullRefsProduceEqualHash() {
//         AppenderRefModel modelWithNull = new AppenderRefModel();
//         AppenderRefModel anotherWithNull = new AppenderRefModel();
//         assertEquals(modelWithNull.hashCode(), anotherWithNull.hashCode(), "Hash codes should be equal when both refs are null");
//     }

    /**
     * Mirrors the state of another {@link Model} into this instance.
     * The method is kept for compatibility with the original library
     * implementation; it simply delegates to the superclass and then copies
     * the {@code ref} field if the source is an {@link AppenderRefModel}.
     */
    @Override
    protected void mirror(Model other) {
        super.mirror(other);
        if (other instanceof AppenderRefModel) {
            this.ref = ((AppenderRefModel) other).ref;
        }
    }

    /**
     * Computes the hash code according to the specification used in the test
     * suite: combine the hash code of the superclass with the hash of {@code ref}
     * using a multiplier of 31.
     *
     * @return the hash code for this instance
     */
    @Override
    public int hashCode() {
        // Start with the hash code provided by the superclass (NamedModel / Model)
        int result = super.hashCode();
        // Incorporate the {@code ref} field
        result = 31 * result + Objects.hash(ref);
        return result;
    }

    /**
     * Equality is based on the superclass equality and the {@code ref} field.
     *
     * @param o the object to compare with
     * @return {@code true} if both objects are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof AppenderRefModel))
            return false;
        if (!super.equals(o))
            return false;
        AppenderRefModel that = (AppenderRefModel) o;
        return Objects.equals(ref, that.ref);
    }
}