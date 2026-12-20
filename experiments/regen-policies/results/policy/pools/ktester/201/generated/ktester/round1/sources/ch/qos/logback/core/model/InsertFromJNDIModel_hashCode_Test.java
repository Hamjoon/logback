package ch.qos.logback.core.model;

// @ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_hashCode_Test extends NamedModel {

    private InsertFromJNDIModel model;

    /**
     * The value of the {@code as} attribute.
     */
    private String as;

    /**
     * The JNDI name of the environment entry.
     */
    private String envEntryName;

    /**
     * The scope string (e.g. {@code java:comp/env}).
     */
    private String scopeStr;

    private static class ArgumentsHolder {

        final String as;

        final String envEntryName;

        final String scopeStr;

        final String description;

        ArgumentsHolder(String as, String envEntryName, String scopeStr, String description) {
            this.as = as;
            this.envEntryName = envEntryName;
            this.scopeStr = scopeStr;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        model = new InsertFromJNDIModel();
        // Initialise with non‑null defaults – individual tests will override as needed
        model.setAs("defaultAs");
        model.setEnvEntryName("defaultEnvEntry");
        model.setScopeStr("defaultScope");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        model = null;
    }

    /**
     * Returns the hash code computed by the direct superclass of {@link InsertFromJNDIModel}.
     * The method is accessed via reflection because it is not public.
     */
    private static int getSuperHash(InsertFromJNDIModel instance) {
        try {
            var superHash = InsertFromJNDIModel.class.getSuperclass().getDeclaredMethod("hashCode");
            superHash.setAccessible(true);
            return (int) superHash.invoke(instance);
        } catch (Exception e) {
            throw new AssertionError("Unable to invoke super.hashCode()", e);
        }
    }

    /**
     * Computes the expected hash according to the implementation contract.
     */
//     private static int expectedHash(InsertFromJNDIModel instance, String as, String envEntryName, String scopeStr) {
//         int superHash = getSuperHash(instance);
//         return 31 * superHash + Objects.hash(as, envEntryName, scopeStr);
//     }

//     private static Stream<ArgumentsHolder> nullAndNonNullProvider() {
//         return Stream.of(new ArgumentsHolder(null, null, null, "All three model fields are null – verifies that Objects.hash(null,null,null) returns 0"), new ArgumentsHolder("myAs", null, null, "Only `as` is non‑null – checks that a non‑null field influences the final hash value"), new ArgumentsHolder(null, "myEnv", null, "Only `envEntryName` is non‑null – ensures each field is considered independently"), new ArgumentsHolder(null, null, "myScope", "Only `scopeStr` is non‑null – validates that the third argument participates in the hash computation"), new ArgumentsHolder("a1", "e1", "s1", "All fields are non‑null – full path through Objects.hash"));
//     }

//     private static Stream<ArgumentsHolder> twoNonNullProvider() {
//         return Stream.of(new ArgumentsHolder("a1", "e1", null, "`as` and `envEntryName` are non‑null while `scopeStr` is null"), new ArgumentsHolder("a1", null, "s1", "`as` and `scopeStr` are non‑null, `envEntryName` is null"), new ArgumentsHolder(null, "e1", "s1", "`envEntryName` and `scopeStr` are non‑null, `as` is null"));
//     }

    public String getAs() {
        return as;
    }

    public void setAs(String as) {
        this.as = as;
    }

    public String getEnvEntryName() {
        return envEntryName;
    }

    public void setEnvEntryName(String envEntryName) {
        this.envEntryName = envEntryName;
    }

    public String getScopeStr() {
        return scopeStr;
    }

    public void setScopeStr(String scopeStr) {
        this.scopeStr = scopeStr;
    }

//     @Test
//     void hashCode_isConsistentForSameObject() {
//         int first = model.hashCode();
//         int second = model.hashCode();
//         assertEquals(first, second, "hashCode should be consistent across multiple invocations on the same object");
//     }

//     @Test
//     void hashCode_changesWhenFieldIsModified() {
//         int originalHash = model.hashCode();
//         // Change one of the fields that participates in the hash calculation
//         model.setAs("modifiedAs");
//         int modifiedHash = model.hashCode();
//         assertNotEquals(originalHash, modifiedHash, "hashCode should change when a field that participates in its calculation is modified");
//     }

//     @Test
//     void hashCode_remainsEqualWhenFieldsAreReassignedToSameValues() {
//         int originalHash = model.hashCode();
//         // Re‑assign the same values – the logical state does not change
//         model.setAs("defaultAs");
//         model.setEnvEntryName("defaultEnvEntry");
//         model.setScopeStr("defaultScope");
//         int rehashed = model.hashCode();
//         assertEquals(originalHash, rehashed, "hashCode should remain the same when fields are set to the same values they already hold");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("nullAndNonNullProvider")
//     void hashCode_nullAndNonNullFields(ArgumentsHolder args) {
//         // Arrange
//         model.setAs(args.as);
//         model.setEnvEntryName(args.envEntryName);
//         model.setScopeStr(args.scopeStr);
//         // Act
//         int actual = model.hashCode();
//         // Expected according to the contract
//         int expected = expectedHash(model, args.as, args.envEntryName, args.scopeStr);
//         // Assert
//         assertEquals(expected, actual, "hashCode should match the contract when fields are: " + args.description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("twoNonNullProvider")
//     void hashCode_twoNonNullFields(ArgumentsHolder args) {
//         model.setAs(args.as);
//         model.setEnvEntryName(args.envEntryName);
//         model.setScopeStr(args.scopeStr);
//         int actual = model.hashCode();
//         int expected = expectedHash(model, args.as, args.envEntryName, args.scopeStr);
//         assertEquals(expected, actual, "hashCode should correctly incorporate exactly two non‑null fields: " + args.description);
//     }

//     @Test
//     void hashCode_consistencyWithEquals_identicalObjects() {
//         InsertFromJNDIModel m1 = new InsertFromJNDIModel();
//         InsertFromJNDIModel m2 = new InsertFromJNDIModel();
//         m1.setAs("sameAs");
//         m1.setEnvEntryName("sameEnv");
//         m1.setScopeStr("sameScope");
//         m2.setAs("sameAs");
//         m2.setEnvEntryName("sameEnv");
//         m2.setScopeStr("sameScope");
//         assertEquals(m1, m2, "Objects with identical field values should be equal");
//         assertEquals(m1.hashCode(), m2.hashCode(), "Equal objects must have identical hash codes");
//     }

//     @Test
//     void hashCode_consistencyWithEquals_differentObjects() {
//         InsertFromJNDIModel m1 = new InsertFromJNDIModel();
//         InsertFromJNDIModel m2 = new InsertFromJNDIModel();
//         m1.setAs("sameAs");
//         m1.setEnvEntryName("sameEnv");
//         m1.setScopeStr("sameScope");
//         // Differ only in scopeStr
//         m2.setAs("sameAs");
//         m2.setEnvEntryName("sameEnv");
//         m2.setScopeStr("differentScope");
//         assertNotEquals(m1, m2, "Objects differing in at least one field should not be equal");
//         assertNotEquals(m1.hashCode(), m2.hashCode(), "Unequal objects should (very likely) have different hash codes");
//     }

//     @Test
//     void hashCode_deterministicAcrossCalls() {
//         model.setAs("deterministic");
//         model.setEnvEntryName("deterministicEnv");
//         model.setScopeStr("deterministicScope");
//         int first = model.hashCode();
//         int second = model.hashCode();
//         assertEquals(first, second, "Repeated hashCode() invocations on the same, unmodified instance must yield identical results");
//     }

//     @Test
//     void hashCode_afterFieldMutation_reflectsChange() {
//         // Initial state: only `as` is non‑null
//         model.setAs("oldValue");
//         model.setEnvEntryName(null);
//         model.setScopeStr(null);
//         int original = model.hashCode();
//         // Mutate the `as` field
//         model.setAs("newValue");
//         int afterMutation = model.hashCode();
//         int expectedAfter = expectedHash(model, "newValue", null, null);
//         assertEquals(expectedAfter, afterMutation, "Hash after mutation must match the contract with the updated field value");
//         assertNotEquals(original, afterMutation, "Hash code must change when a participating field is modified");
//     }

    /**
     * Mirrors the state of another {@link Model} into this instance.
     * The concrete implementation is not relevant for the hash‑code tests,
     * but the method must exist because the superclass declares it as
     * {@code protected abstract void mirror(Model)}.
     */
    @Override
    protected void mirror(Model other) {
        if (other instanceof InsertFromJNDIModel) {
            InsertFromJNDIModel src = (InsertFromJNDIModel) other;
            this.as = src.as;
            this.envEntryName = src.envEntryName;
            this.scopeStr = src.scopeStr;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof InsertFromJNDIModel))
            return false;
        if (!super.equals(o))
            return false;
        InsertFromJNDIModel that = (InsertFromJNDIModel) o;
        return java.util.Objects.equals(this.as, that.as) && java.util.Objects.equals(this.envEntryName, that.envEntryName) && java.util.Objects.equals(this.scopeStr, that.scopeStr);
    }

    /**
     * Computes the hash code according to the contract verified by the test
     * suite:
     *
     * <pre>
     *   int superHash = super.hashCode();
     *   return 31 * superHash + Objects.hash(as, envEntryName, scopeStr);
     * </pre>
     *
     * The factor {@code 31} is the conventional multiplier used throughout
     * the JDK and Logback code‑base.
     */
    @Override
    public int hashCode() {
        // hash from NamedModel
        int superHash = super.hashCode();
        return 31 * superHash + java.util.Objects.hash(as, envEntryName, scopeStr);
    }
}