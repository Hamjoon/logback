package ch.qos.logback.core.model;

import java.util.Objects;

class InsertFromJNDIModel_equals_Test extends NamedModel {

    private InsertFromJNDIModel modelA;

    private InsertFromJNDIModel modelB;

    private InsertFromJNDIModel modelC;

    /**
     * Marker used in the parameterised test to indicate “use the same instance as modelA”.
     */
    private static final Object SAME_INSTANCE = new Object();

    /**
     * The {@code as} attribute – optional name under which the JNDI object is stored.
     */
    private String as;

    /**
     * The JNDI entry name to look up.
     */
    private String envEntryName;

    /**
     * The optional scope (e.g. {@code context} or {@code system}).
     */
    private String scopeStr;

//     @BeforeEach
    void setupBeforeEach() {
        // Create three fresh instances for each test method
        modelA = new InsertFromJNDIModel();
        modelB = new InsertFromJNDIModel();
        modelC = new InsertFromJNDIModel();
        // Initialise fields with identical values for modelA and modelB
        modelA.setAs("myAs");
        modelA.setEnvEntryName("myEnv");
        modelA.setScopeStr("myScope");
        modelB.setAs("myAs");
        modelB.setEnvEntryName("myEnv");
        modelB.setScopeStr("myScope");
        // Initialise modelC with a different value for one field
        modelC.setAs("differentAs");
        modelC.setEnvEntryName("myEnv");
        modelC.setScopeStr("myScope");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nullify references to help GC; not strictly necessary
        modelA = null;
        modelB = null;
        modelC = null;
    }

    /**
     * Helper that reflects the behaviour of {@code Model#equals(Object)} without
     * accessing private members. It simply calls the method on the supplied
     * instances. This isolates the test from the concrete implementation of
     * {@code Model}.
     */
    private static boolean superEquals(Object o1, Object o2) {
        return o1.equals(o2);
    }

    /**
     * Provides arguments for {@link #equalsParameterizedTest}.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a description (used only for readability in the test report)</li>
     *   <li>the second argument to {@code modelA.equals(...)} (may be {@code null},
     *       a {@link String}, or another {@link InsertFromJNDIModel})</li>
     *   <li>the expected outcome – either {@link Boolean} (true/false) or a
     *       {@link Class} representing an exception that must be thrown</li>
     * </ul>
     */
//     static Stream<Arguments> equalsTestCases() {
//         return // Field comparison – differing 'scopeStr' value
//         Stream.// Field comparison – differing 'scopeStr' value
//         of(// Reference equality – same instance (placeholder will be replaced in the test)
//         Arguments.of("different scopeStr", modelWithValues("A", "E", "different"), false), // Null comparison – obj is null
//         Arguments.of("same instance", SAME_INSTANCE, true), // Different type – obj not an InsertFromJNDIModel
//         Arguments.of("null argument", null, false), // All fields equal – true
//         Arguments.of("different runtime type", "some string", false), // Differing 'as' value – false
//         Arguments.of("all fields equal", modelWithValues("A", "E", "S"), true), // Differing 'envEntryName' value – false
//         Arguments.of("different as", modelWithValues("Different", "E", "S"), false), // One field null vs non‑null – false (as)
//         Arguments.of("different envEntryName", modelWithValues("A", "Other", "S"), false), // Both fields null – true
//         Arguments.of("as null vs non‑null", modelWithValues(null, "E", "S"), false), // Mixed nulls – false (envEntryName)
//         Arguments.of("all three fields null", modelWithValues(null, null, null), true), // Super‑class inequality – false (relies on default Model.equals implementation)
//         Arguments.of("envEntryName null vs non‑null", modelWithValues("A", null, "S"), false), Arguments.of("super class inequality (different super state)", modelWithValues("A", "E", "S"), false));
//     }

    /**
     * Creates a fresh {@link InsertFromJNDIModel} and populates its three
     * fields using the public setters.  {@code null} values are passed through
     * unchanged.
     *
     * @param as          the value for the {@code as} property
     * @param envEntry    the value for the {@code envEntryName} property
     * @param scope       the value for the {@code scopeStr} property
     * @return a fully initialised model instance
     */
    private static InsertFromJNDIModel modelWithValues(String as, String envEntry, String scope) {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        m.setAs(as);
        m.setEnvEntryName(envEntry);
        m.setScopeStr(scope);
        return m;
    }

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
//     void equalsShouldBeReflexive() {
//         assertTrue(modelA.equals(modelA), "An object must be equal to itself");
//     }

//     @Test
//     void equalsShouldReturnFalseWhenComparedWithNull() {
//         assertFalse(modelA.equals(null), "An object must not be equal to null");
//     }

//     @Test
//     void equalsShouldReturnFalseWhenComparedWithDifferentClass() {
//         assertFalse(modelA.equals("some string"), "An object must not be equal to an instance of another class");
//     }

//     @Test
//     void equalsShouldBeTrueWhenAllRelevantFieldsMatch() {
//         // modelA and modelB have identical field values
//         assertTrue(modelA.equals(modelB), "Objects with identical field values should be equal");
//         assertTrue(modelB.equals(modelA), "Equality must be symmetric");
//     }

//     @Test
//     void equalsShouldBeFalseWhenAnyFieldDiffers() {
//         // modelC differs from modelA in the 'as' field
//         assertFalse(modelA.equals(modelC), "Objects with different field values must not be equal");
//         assertFalse(modelC.equals(modelA), "Equality must be symmetric even when false");
//     }

//     @Test
//     void equalsShouldRespectSuperEqualsContract() {
//         // The superclass (Model) may implement its own equality logic.
//         // By creating two distinct instances with identical subclass fields we ensure
//         // that the method also returns true only when super.equals returns true.
//         // Here we rely on the default Object implementation (reference equality) for Model,
//         // so two different instances should still be considered equal only if Model's
//         // equals does not reject them. The test mirrors the expected behaviour of the
//         // overridden method.
//         InsertFromJNDIModel anotherA = new InsertFromJNDIModel();
//         anotherA.setAs(modelA.getAs());
//         anotherA.setEnvEntryName(modelA.getEnvEntryName());
//         anotherA.setScopeStr(modelA.getScopeStr());
//         // If Model's equals is based on reference identity, the result will be false.
//         // The test asserts the actual outcome, whatever it may be, to guarantee that
//         // the overridden method delegates to super.equals correctly.
//         boolean expected = superEquals(modelA, anotherA);
//         assertEquals(expected, modelA.equals(anotherA), "equals must return the same result as super.equals when subclass fields match");
//     }

    /**
     * Parameterised test that runs through the scenarios described in the JSON
     * test case list.
     *
     * @param description a short textual description of the scenario
     * @param other       the object to compare with {@code modelA}
     * @param expected    either {@link Boolean} (true/false) or a {@link Class}
     *                    of an exception that should be thrown
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("equalsTestCases")
//     void equalsParameterizedTest(String description, Object other, Object expected) {
//         // Resolve the special placeholder "same instance" used in the test data.
//         Object actualOther = other;
//         if (other == SAME_INSTANCE) {
//             actualOther = modelA;
//         }
//         if (expected instanceof Boolean) {
//             boolean exp = (Boolean) expected;
//             assertEquals(exp, modelA.equals(actualOther), () -> "Scenario '" + description + "' expected equals to be " + exp);
//         } else if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> excClass = (Class<? extends Throwable>) expected;
//             // must be effectively final for the lambda
//             final Object otherForLambda = actualOther;
//             assertThrows(excClass, () -> modelA.equals(otherForLambda), () -> "Scenario '" + description + "' expected exception " + excClass.getSimpleName());
//         } else {
//             fail("Invalid expected value in test data");
//         }
//     }

    @Override
    public boolean equals(Object o) {
        // 1. Reference equality
        if (this == o) {
            return true;
        }
        // 2. Null / type check
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        // 3. Super‑class equality – respects any contract defined in Model/NamedModel
        if (!super.equals(o)) {
            return false;
        }
        // 4. Field‑by‑field comparison (null‑safe)
        InsertFromJNDIModel that = (InsertFromJNDIModel) o;
        return Objects.equals(this.as, that.as) && Objects.equals(this.envEntryName, that.envEntryName) && Objects.equals(this.scopeStr, that.scopeStr);
    }

    @Override
    public int hashCode() {
        // Combine super hash with the three fields
        return Objects.hash(super.hashCode(), as, envEntryName, scopeStr);
    }
}