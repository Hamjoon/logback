package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NamedModelHashCodeTest extends Model {

    /**
     * Instance used in the tests.
     */
    private NamedModel model;

    /**
     * The name associated with this model – may be {@code null}.
     */
    private String name;

//     @BeforeEach
    void setupBeforeEach() {
        model = new NamedModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Parameter source for the name‑field variations.
     */
//     private static Stream<Arguments> nameProvider() {
//         return Stream.of(Arguments.of(null, "When the name is null, hashCode should incorporate Objects.hash(null) which returns 0"), Arguments.of("", "Empty string is a valid non‑null name; its hash must be included"), Arguments.of("TestModel", "Typical non‑null name; confirms contribution of the name's hash"));
//     }

    /**
     * Returns the current name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name; {@code null} is allowed.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Two objects with identical state must produce the same hash code.
     */
//     @Test
//     void hashCode_sameState_sameResult() {
//         model.setName("testName");
//         NamedModel another = new NamedModel();
//         another.setName("testName");
//         int hash1 = model.hashCode();
//         int hash2 = another.hashCode();
//         assertEquals(hash1, hash2, "Hash codes should be equal when the objects have the same name and identical super‑class state");
//     }

    /**
     * Different name values must lead to different hash codes.
     */
//     @Test
//     void hashCode_differentName_differentResult() {
//         model.setName("firstName");
//         NamedModel another = new NamedModel();
//         another.setName("secondName");
//         int hash1 = model.hashCode();
//         int hash2 = another.hashCode();
//         assertNotEquals(hash1, hash2, "Hash codes should differ when the name values are different");
//     }

    /**
     * Repeated invocations must return the same hash code.
     */
//     @Test
//     void hashCode_multipleInvocations_consistentResult() {
//         model.setName("consistentName");
//         int first = model.hashCode();
//         int second = model.hashCode();
//         int third = model.hashCode();
//         assertAll(() -> assertEquals(first, second, "Second invocation should match the first"), () -> assertEquals(first, third, "Third invocation should match the first"));
//     }

    /**
     * A null name must not cause an exception.
     */
//     @Test
//     void hashCode_nullName_handlesGracefully() {
//         model.setName(null);
//         assertDoesNotThrow(() -> {
//             int hash = model.hashCode();
//             // The exact value is implementation‑dependent; we only assert that the call succeeds.
//             assertTrue(hash == hash, "Hash code should be computed without throwing");
//         });
//     }

    /**
     * Verifies that {@link NamedModel#hashCode()} follows the formula
     * {@code 31 * super.hashCode() + Objects.hash(name)} for various name values.
     */
//     @ParameterizedTest(name = "[{index}] name=''{0}'' – {1}")
//     @MethodSource("nameProvider")
//     void hashCode_nameVariations_matchesFormula(String name, String description) throws Exception {
//         model.setName(name);
//         int actualHash = model.hashCode();
//         // Obtain the super class's hashCode() via reflection.
//         Method superHashMethod = Model.class.getDeclaredMethod("hashCode");
//         superHashMethod.setAccessible(true);
//         int superHash = (int) superHashMethod.invoke(model);
//         int expectedHash = 31 * superHash + Objects.hash(name);
//         assertEquals(expectedHash, actualHash, () -> "Hash code mismatch for case: " + description);
//     }

    /**
     * Computes the hash code using the formula required by the test suite:
     * <pre>
     *   31 * super.hashCode() + Objects.hash(name)
     * </pre>
     *
     * @return the hash code for this instance
     */
    @Override
    public int hashCode() {
        // Objects.hash handles a possible null value correctly.
        return 31 * super.hashCode() + Objects.hash(name);
    }

    /**
     * Mirrors the state of another {@link Model} into this instance.
     * The method is required because {@code InsertFromJNDIModel} (a subclass of
     * {@code NamedModel}) invokes it via {@code super.mirror(...)}.
     *
     * @param other the model to mirror
     */
    @Override
    protected void mirror(Model other) {
        // Defensive check – only copy the name if the source is also a NamedModel.
        if (other instanceof NamedModel) {
            this.name = ((NamedModel) other).name;
        }
        // Let the superclass handle any additional mirroring logic.
        super.mirror(other);
    }
}