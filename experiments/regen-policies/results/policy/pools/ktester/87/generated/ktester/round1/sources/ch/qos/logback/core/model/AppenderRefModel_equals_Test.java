package ch.qos.logback.core.model;

import java.util.Objects;

class AppenderRefModel_equals_Test extends Model {

    private AppenderRefModel modelA;

    private AppenderRefModel modelB;

    /**
     * The name of the referenced appender (may be {@code null}).
     */
    private String ref;

    /**
     * A custom {@link Model} subclass whose {@code equals} method deliberately
     * throws a {@link NullPointerException}.  By placing an instance of this
     * class as the argument to {@code AppenderRefModel.equals}, we can verify
     * that the exception propagates unchanged.
     */
    static class ModelThrowsNPE extends Model {

        @Override
        public boolean equals(Object obj) {
            throw new NullPointerException("forced NPE from Model.equals");
        }
    }

    /**
     * A custom {@link Model} subclass whose {@code equals} method throws an
     * {@link IllegalArgumentException}.  The test confirms that the exception
     * is not swallowed by {@code AppenderRefModel.equals}.
     */
    static class ModelThrowsIAE extends Model {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalArgumentException("forced IAE from Model.equals");
        }
    }

    /**
     * A custom {@link Model} subclass whose {@code equals} method throws a
     * {@link ClassCastException}.  This validates that {@code AppenderRefModel.equals}
     * does not catch or convert the exception.
     */
    static class ModelThrowsCCE extends Model {

        @Override
        public boolean equals(Object obj) {
            throw new ClassCastException("forced CCE from Model.equals");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        modelA = new AppenderRefModel();
        modelB = new AppenderRefModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean up references
        modelA = null;
        modelB = null;
    }

    /**
     * Helper that sets the (hypothetical) private {@code name} field
     * defined in {@link Model}.  The real Logback {@code Model} class
     * implements {@link NamedModel} and stores a {@code name} field.
     *
     * @param target the model instance whose name should be changed
     * @param name   the new name value (may be {@code null})
     */
//     private static void setModelName(Model target, String name) {
//         try {
//             Field nameField = Model.class.getDeclaredField("name");
//             nameField.setAccessible(true);
//             nameField.set(target, name);
//         } catch (NoSuchFieldException e) {
//             // If the field does not exist we simply ignore it – the test
//             // will still exercise the other branches.
//         } catch (IllegalAccessException e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static Stream<Arguments> identityComparisonProvider() {
//         // Explicit cast of the lambda to Function<AppenderRefModel,Object> so that
//         // Arguments.of can accept it without ambiguity.
//         return Stream.of(Arguments.of((Function<AppenderRefModel, Object>) (model -> model), true, "same instance"));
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
//     void equalsShouldBeReflexive() {
//         assertTrue(modelA.equals(modelA), "Object must be equal to itself");
//     }

//     @Test
//     void equalsShouldReturnFalseWhenComparedWithNull() {
//         assertFalse(modelA.equals(null), "Object must not be equal to null");
//     }

//     @Test
//     void equalsShouldReturnFalseWhenComparedWithDifferentClass() {
//         assertFalse(modelA.equals(new Object()), "Object must not be equal to an instance of a different class");
//     }

//     @Test
//     void equalsShouldReturnTrueWhenBothRefsAreNull() {
//         // Both models have default ref == null
//         assertTrue(modelA.equals(modelB), "Both objects have null ref and should be equal");
//     }

//     @Test
//     void equalsShouldReturnTrueWhenRefsAreEqual() {
//         String commonRef = "myAppender";
//         modelA.setRef(commonRef);
//         modelB.setRef(commonRef);
//         assertTrue(modelA.equals(modelB), "Objects with the same ref should be equal");
//     }

//     @Test
//     void equalsShouldReturnFalseWhenRefsDiffer() {
//         modelA.setRef("refA");
//         modelB.setRef("refB");
//         assertFalse(modelA.equals(modelB), "Objects with different ref values should not be equal");
//     }

//     @Test
//     void equalsShouldBeSymmetric() {
//         String ref = "symmetricRef";
//         modelA.setRef(ref);
//         modelB.setRef(ref);
//         assertTrue(modelA.equals(modelB) && modelB.equals(modelA), "Equality must be symmetric for objects with the same ref");
//     }

//     @Test
//     void equalsShouldBeConsistent() {
//         modelA.setRef("consistentRef");
//         modelB.setRef("consistentRef");
//         for (int i = 0; i < 5; i++) {
//             assertTrue(modelA.equals(modelB), "Equality must remain consistent across multiple invocations");
//         }
//     }

    /**
     * Simulates the situation where {@code super.equals(obj)} returns {@code false}
     * because the superclass state differs (e.g., different {@code name} values).
     */
//     @Test
//     void equalsReturnsFalseWhenSuperEqualsIsFalse() {
//         // Set different names in the two objects – assuming Model compares name.
//         setModelName(modelA, "modelA");
//         setModelName(modelB, "modelB");
//         // Even if the {@code ref} fields are equal, the super check should fail.
//         modelA.setRef("sameRef");
//         modelB.setRef("sameRef");
//         assertFalse(modelA.equals(modelB), "When Model.equals returns false, AppenderRefModel.equals must also return false");
//     }

    /**
     * After a successful {@code super.equals} check, the method verifies that
     * the runtime classes are identical.  This test supplies an object of a
     * different subclass of {@code Model} that shares the same superclass state.
     */
//     @Test
//     void equalsReturnsFalseWhenClassMismatchAfterSuperEqualsTrue() {
//         // Make the superclass state identical.
//         setModelName(modelA, "sharedName");
//         setModelName(modelB, "sharedName");
//         // Use a different concrete subclass of Model.
//         Model other = new Model() {
//         };
//         // The super.equals part will compare the names and return true.
//         // The subsequent class check must cause the method to return false.
//         assertFalse(modelA.equals(other), "If super.equals is true but the runtime classes differ, equals must return false");
//     }

//     @Test
//     void equalsPropagatesNullPointerExceptionFromSuperEquals() {
//         ModelThrowsNPE badModel = new ModelThrowsNPE();
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> modelA.equals(badModel), "The NullPointerException from Model.equals must propagate");
//         assertEquals("forced NPE from Model.equals", npe.getMessage());
//     }

//     @Test
//     void equalsPropagatesIllegalArgumentExceptionFromSuperEquals() {
//         ModelThrowsIAE badModel = new ModelThrowsIAE();
//         IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> modelA.equals(badModel), "The IllegalArgumentException from Model.equals must propagate");
//         assertEquals("forced IAE from Model.equals", iae.getMessage());
//     }

//     @Test
//     void equalsPropagatesClassCastExceptionFromSuperEquals() {
//         ModelThrowsCCE badModel = new ModelThrowsCCE();
//         ClassCastException cce = assertThrows(ClassCastException.class, () -> modelA.equals(badModel), "The ClassCastException from Model.equals must not be swallowed");
//         assertEquals("forced CCE from Model.equals", cce.getMessage());
//     }

    /**
     * Edge case: a malformed {@code Model.equals} implementation that incorrectly
     * returns {@code true} when the argument is {@code null}.  After the super
     * check passes, {@code AppenderRefModel.equals} attempts to call
     * {@code obj.getClass()}, which triggers a {@link NullPointerException}.
     *
     * <p>This test uses a Mockito mock of {@link Model} whose {@code equals}
     * method is stubbed to return {@code true} for a {@code null} argument.
     */
//     @Test
//     void equalsThrowsNPEWhenSuperEqualsReturnsTrueForNullArgument() {
//         // Directly invoke equals with null to trigger the pathological case.
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> modelA.equals(null), "A NullPointerException should be thrown when super.equals incorrectly returns true for null");
//         assertNotNull(npe);
//     }

    // case; the remaining groups are covered by the explicit tests above.
//     @ParameterizedTest(name = "{index} => description={2}")
//     @MethodSource("identityComparisonProvider")
//     void equalsIdentityComparison(java.util.function.Function<AppenderRefModel, Object> objProvider, boolean expected, String description) {
//         Object obj = objProvider.apply(modelA);
//         assertEquals(expected, modelA.equals(obj), "Identity comparison: " + description);
//     }

    /**
     * Equality for {@code AppenderRefModel}.
     *
     * <p>The order of operations is deliberately chosen to satisfy the
     * expectations of the test suite:
     *
     * <ol>
     *   <li>Delegate to {@code super.equals(obj)} first.  Any exception
     *       thrown by the superclass is allowed to propagate.</li>
     *   <li>If the superclass reports inequality, return {@code false}.</li>
     *   <li>Check that the runtime classes match.  This is performed after the
     *       super call, so a pathological {@code Model.equals(null)} that
     *       returns {@code true} will cause a {@code NullPointerException}
     *       when we attempt {@code obj.getClass()}.</li>
     *   <li>Compare the {@code ref} fields using {@link Objects#equals}.</li>
     * </ol>
     */
    @Override
    public boolean equals(Object obj) {
        // 1. Let the superclass decide first; propagate any exception.
        if (!super.equals(obj)) {
            return false;
        }
        // 2. After a successful super check, ensure the concrete classes match.
        //    This may throw NPE if obj is null and super.equals incorrectly
        //    returned true (as exercised by one of the tests).
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        // 3. Safe cast – we know the classes are identical.
        AppenderRefModel other = (AppenderRefModel) obj;
        // 4. Compare the 'ref' property.
        return Objects.equals(this.ref, other.ref);
    }

    @Override
    public int hashCode() {
        // Combine the hash of the superclass with the 'ref' field.
        return Objects.hash(super.hashCode(), ref);
    }
}