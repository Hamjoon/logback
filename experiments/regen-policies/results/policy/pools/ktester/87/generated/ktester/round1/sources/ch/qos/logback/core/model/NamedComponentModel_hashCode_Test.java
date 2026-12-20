package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NamedComponentModel_hashCode_Test extends ComponentModel {

    private NamedComponentModel model;

    /**
     * The optional name of the component.
     */
    private String name;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        model = new NamedComponentModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in long test suites.
        model = null;
    }

    /**
     * Calls {@code ComponentModel#hashCode()} on the supplied {@code NamedComponentModel}
     * instance via reflection. This allows us to verify the exact formula used in the
     * overridden method without accessing private fields.
     */
    private static int superHash(NamedComponentModel instance) {
        try {
            java.lang.reflect.Method superHashMethod = ComponentModel.class.getDeclaredMethod("hashCode");
            superHashMethod.setAccessible(true);
            return (int) superHashMethod.invoke(instance);
        } catch (Exception e) {
            throw new AssertionError("Unable to invoke super.hashCode()", e);
        }
    }

//     static Stream<Arguments> nullNameScenarios() {
//         // Scenario 1: single instance, name stays null – hash must be 31 * superHash
//         NamedComponentModel single = new NamedComponentModel();
//         int expected = 31 * superHash(single);
//         assertEquals(expected, single.hashCode(), "hashCode with null name should equal 31 * super.hashCode()");
//         // Scenario 2: two distinct instances with identical super state & null name
//         NamedComponentModel a = new NamedComponentModel();
//         NamedComponentModel b = new NamedComponentModel();
//         return Stream.of(Arguments.of("single instance – formula verification", single, single, true), Arguments.of("two instances – null name equality", a, b, true));
//     }

//     static Stream<Arguments> nonNullNameScenarios() {
//         // Helper to create a fresh instance with a given name.
//         java.util.function.Function<String, NamedComponentModel> creator = name -> {
//             NamedComponentModel m = new NamedComponentModel();
//             m.setName(name);
//             return m;
//         };
//         // 1. Verify the exact formula for a concrete name.
//         NamedComponentModel modelA = creator.apply("ComponentA");
//         int expectedA = 31 * superHash(modelA) + Objects.hash("ComponentA");
//         assertEquals(expectedA, modelA.hashCode(), "hashCode must follow the documented formula for a non‑null name");
//         // 2. Two instances with same name and identical super state.
//         NamedComponentModel same1 = creator.apply("SharedName");
//         NamedComponentModel same2 = creator.apply("SharedName");
//         // 3. Two instances with different names.
//         NamedComponentModel diff1 = creator.apply("Alpha");
//         NamedComponentModel diff2 = creator.apply("Beta");
//         return Stream.of(Arguments.of("formula verification for \"ComponentA\"", modelA, modelA, true), Arguments.of("two instances – identical non‑null name", same1, same2, true), Arguments.of("two instances – different non‑null names", diff1, diff2, false));
//     }

    /**
     * Returns the current name (may be {@code null}).
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name; {@code null} is a valid value.
     */
    public void setName(String name) {
        this.name = name;
    }

//     @Test
//     @DisplayName("hashCode() should be deterministic")
//     void testHashCodeIsDeterministic() {
//         model.setName("constant-name");
//         int first = model.hashCode();
//         int second = model.hashCode();
//         assertEquals(first, second, "hashCode() must return the same value on repeated invocations when the state does not change");
//     }

//     @Test
//     @DisplayName("hashCode() should change when the name changes")
//     void testHashCodeChangesWhenNameChanges() {
//         model.setName("first-name");
//         int hashWithFirstName = model.hashCode();
//         model.setName("second-name");
//         int hashWithSecondName = model.hashCode();
//         assertNotEquals(hashWithFirstName, hashWithSecondName, "Changing the name property must affect the hash code");
//     }

//     @Test
//     @DisplayName("hashCode() works correctly when name is null")
//     void testHashCodeWithNullName() {
//         // Do not set a name – it stays null.
//         int hashWhenNameIsNull = model.hashCode();
//         // Setting the name explicitly to null should produce the same result.
//         model.setName(null);
//         int hashAfterExplicitNull = model.hashCode();
//         assertEquals(hashWhenNameIsNull, hashAfterExplicitNull, "hashCode() should treat an unset name and an explicit null name equivalently");
//     }

    /* ---------- 1. hashCode - handling of null name ----------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullNameScenarios")
//     @DisplayName("hashCode() handling of null name")
//     void testHashCodeNullName(String description, NamedComponentModel first, NamedComponentModel second, boolean expectEqual) {
//         int hashFirst = first.hashCode();
//         int hashSecond = second.hashCode();
//         if (expectEqual) {
//             assertEquals(hashFirst, hashSecond, "Two instances with null name and identical super state must have equal hash codes");
//         } else {
//             assertNotEquals(hashFirst, hashSecond, "Hash codes should differ when super state differs even if name is null");
//         }
//     }

    /* ---------- 2. hashCode - non‑null name ------------------------------ */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nonNullNameScenarios")
//     @DisplayName("hashCode() handling of non‑null name")
//     void testHashCodeNonNullName(String description, NamedComponentModel first, NamedComponentModel second, boolean expectEqual) {
//         int hashFirst = first.hashCode();
//         int hashSecond = second.hashCode();
//         if (expectEqual) {
//             assertEquals(hashFirst, hashSecond, "Instances with identical super state and same non‑null name must have equal hash codes");
//         } else {
//             assertNotEquals(hashFirst, hashSecond, "Instances with different names (or different super state) should produce different hash codes");
//         }
//     }

    /* ---------- 3. hashCode - empty string name -------------------------- */
//     @Test
//     @DisplayName("hashCode() with empty string name follows the formula")
//     void testHashCodeEmptyStringName() {
//         model.setName("");
//         int expected = 31 * superHash(model) + Objects.hash("");
//         assertEquals(expected, model.hashCode(), "hashCode must incorporate Objects.hash(\"\") when name is an empty string");
//     }

    /* ---------- 4. hashCode - Unicode characters in name ----------------- */
//     @Test
//     @DisplayName("hashCode() correctly handles Unicode characters in name")
//     void testHashCodeUnicodeName() {
//         // Japanese characters
//         String unicode = "名前";
//         model.setName(unicode);
//         int expected = 31 * superHash(model) + Objects.hash(unicode);
//         assertEquals(expected, model.hashCode(), "Unicode characters must be processed by Objects.hash and affect the hash code");
//     }

    /* ---------- 5. hashCode - name mutation effect ---------------------- */
//     @Test
//     @DisplayName("hashCode changes after name mutation")
//     void testHashCodeMutationEffect() {
//         model.setName("Initial");
//         int before = model.hashCode();
//         model.setName("Modified");
//         int after = model.hashCode();
//         assertNotEquals(before, after, "Hash code must reflect the current value of the name field");
//     }

//     @Test
//     @DisplayName("hashCode remains consistent across multiple calls when name unchanged")
//     void testHashCodeConsistencyWhenUnchanged() {
//         model.setName("Stable");
//         int first = model.hashCode();
//         int second = model.hashCode();
//         int third = model.hashCode();
//         assertEquals(first, second, "Repeated hashCode calls must return the same value");
//         assertEquals(second, third, "Repeated hashCode calls must return the same value");
//     }

    /**
     * Computes the hash code using the formula required by the tests.
     *
     * @return a hash code that combines the superclass hash with the {@code name}
     */
    @Override
    public int hashCode() {
        // Start with the hash of the superclass (ComponentModel)
        int result = super.hashCode();
        // Incorporate the name field – Objects.hash(null) returns 0, which
        // satisfies the “null name” case.
        result = 31 * result + Objects.hash(name);
        return result;
    }

    /**
     * Equality also respects the {@code name} field in addition to the
     * superclass state.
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