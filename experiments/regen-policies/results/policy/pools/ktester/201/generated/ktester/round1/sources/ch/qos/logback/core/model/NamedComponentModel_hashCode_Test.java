package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NamedComponentModel_hashCode_Test extends ComponentModel {

    /**
     * Instance used in most tests – it is reset before each test.
     */
    private NamedComponentModel model;

    /**
     * The name of the component – may be {@code null}.
     */
    private String name;

//     @BeforeEach
    void setupBeforeEach() {
        model = new NamedComponentModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Returns the hash code computed by {@code ComponentModel} (the direct
     * superclass of {@link NamedComponentModel}) without invoking the
     * overridden {@code NamedComponentModel#hashCode()}.
     *
     * @param instance the instance whose superclass hash code is required
     * @return the result of {@code super.hashCode()} as defined in {@code ComponentModel}
     */
//     private static int getSuperHash(NamedComponentModel instance) {
//         try {
//             Method superHashMethod = ComponentModel.class.getDeclaredMethod("hashCode");
//             superHashMethod.setAccessible(true);
//             return (int) superHashMethod.invoke(instance);
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to obtain super hash code via reflection", e);
//         }
//     }

    /**
     * Computes the expected hash code according to the implementation contract:
     * {@code 31 * superHash + Objects.hash(name)}.
     *
     * @param superHash the hash code of the superclass part
     * @param name      the value of the {@code name} field (may be {@code null})
     * @return the expected combined hash code
     */
    private static int expectedHash(int superHash, String name) {
        return 31 * superHash + Objects.hash(name);
    }

    /**
     * Provides a stream of arguments for the generic {@code hashCode} group.
     */
//     private static Stream<Arguments> hashCodeGroupProvider() {
//         return Stream.of(Arguments.of("null name", null, "formula"), Arguments.of("empty string", "", "formula"), Arguments.of("typical name \"component1\"", "component1", "formula"), Arguments.of("same name \"shared\" on two instances", "shared", "equality"), Arguments.of("different names \"first\" vs \"second\"", "first|second", "inequality"), Arguments.of("name mutation from \"initial\" to \"updated\"", "initial|updated", "mutation"));
//     }

    /**
     * Returns the current name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the component name.
     */
    public void setName(String name) {
        this.name = name;
    }

//     @Test
//     @DisplayName("hashCode() is deterministic for the same instance")
//     void hashCode_isDeterministic() {
//         model.setName("component-A");
//         int first = model.hashCode();
//         int second = model.hashCode();
//         Assertions.assertEquals(first, second, "hashCode() should return the same value on repeated calls");
//     }

//     @Test
//     @DisplayName("Two instances with identical name produce identical hash codes")
//     void hashCode_sameName_sameResult() {
//         NamedComponentModel model1 = new NamedComponentModel();
//         NamedComponentModel model2 = new NamedComponentModel();
//         model1.setName("shared-name");
//         model2.setName("shared-name");
//         Assertions.assertEquals(model1.hashCode(), model2.hashCode(), "Instances with the same name must have equal hash codes");
//     }

//     @Test
//     @DisplayName("Changing the name changes the hash code")
//     void hashCode_differentName_differentResult() {
//         NamedComponentModel model1 = new NamedComponentModel();
//         NamedComponentModel model2 = new NamedComponentModel();
//         model1.setName("first");
//         model2.setName("second");
//         Assertions.assertNotEquals(model1.hashCode(), model2.hashCode(), "Different names should affect the hash code (high probability)");
//     }

//     @Test
//     @DisplayName("Null name is handled gracefully")
//     void hashCode_nullName() {
//         model.setName(null);
//         int hash = model.hashCode();
//         // hashCode always returns an int; we just ensure no exception is thrown.
//         Assertions.assertNotNull(hash, "hashCode() should return a non‑null int even when name is null");
//     }

//     @Test
//     @DisplayName("Null name follows the formula")
//     void hashCode_nullName_followsFormula() {
//         model.setName(null);
//         int superHash = getSuperHash(model);
//         int expected = expectedHash(superHash, null);
//         Assertions.assertEquals(expected, model.hashCode(), "hashCode() with null name must equal 31 * superHash + 0");
//     }

//     @Test
//     @DisplayName("Empty string name follows the formula")
//     void hashCode_emptyName_followsFormula() {
//         model.setName("");
//         int superHash = getSuperHash(model);
//         int expected = expectedHash(superHash, "");
//         Assertions.assertEquals(expected, model.hashCode(), "hashCode() with empty name must equal 31 * superHash + Objects.hash(\"\")");
//     }

//     @Test
//     @DisplayName("Typical non‑null name is incorporated correctly")
//     void hashCode_typicalName_followsFormula() {
//         String name = "component1";
//         model.setName(name);
//         int superHash = getSuperHash(model);
//         int expected = expectedHash(superHash, name);
//         Assertions.assertEquals(expected, model.hashCode(), "hashCode() must combine super hash with Objects.hash(name)");
//     }

//     @Test
//     @DisplayName("Changing the name after an initial hashCode call changes the result")
//     void hashCode_nameMutation_changesResult() {
//         model.setName("initial");
//         int before = model.hashCode();
//         model.setName("updated");
//         int after = model.hashCode();
//         Assertions.assertNotEquals(before, after, "Altering the name should produce a different hash code");
//     }

//     @Test
//     @DisplayName("Unicode characters are hashed correctly")
//     void hashCode_unicodeName() {
//         String unicode = "café";
//         model.setName(unicode);
//         int superHash = getSuperHash(model);
//         int expected = expectedHash(superHash, unicode);
//         Assertions.assertEquals(expected, model.hashCode(), "Unicode name must be processed by Objects.hash and combined correctly");
//     }

//     @Test
//     @DisplayName("Whitespace inside the name influences the hash code")
//     void hashCode_whitespaceName() {
//         String ws = "  component  ";
//         model.setName(ws);
//         int superHash = getSuperHash(model);
//         int expected = expectedHash(superHash, ws);
//         Assertions.assertEquals(expected, model.hashCode(), "Leading/trailing whitespace must be part of the hash calculation");
//     }

//     @Test
//     @DisplayName("Very long name strings are handled without overflow")
//     void hashCode_longName() {
//         StringBuilder sb = new StringBuilder(3000);
//         for (int i = 0; i < 1000; i++) {
//             sb.append("abc");
//         }
//         String longName = sb.toString();
//         model.setName(longName);
//         int superHash = getSuperHash(model);
//         int expected = expectedHash(superHash, longName);
//         Assertions.assertEquals(expected, model.hashCode(), "Long name must be hashed according to the defined formula without error");
//     }

//     @Test
//     @DisplayName("Hash code changes when name is set to null after being non‑null")
//     void hashCode_nullAfterNonNull() {
//         model.setName("initial");
//         int before = model.hashCode();
//         model.setName(null);
//         int after = model.hashCode();
//         int superHash = getSuperHash(model);
//         int expectedAfter = expectedHash(superHash, null);
//         Assertions.assertEquals(expectedAfter, after, "After setting name to null, hash must equal 31 * superHash + 0");
//         Assertions.assertNotEquals(before, after, "Hash code must change when name changes from non‑null to null");
//     }

//     @Test
//     @DisplayName("Repeated hashCode calls without mutation return identical values")
//     void hashCode_consistency_multipleCalls() {
//         model.setName("steady-name");
//         int first = model.hashCode();
//         int second = model.hashCode();
//         int third = model.hashCode();
//         Assertions.assertAll(() -> Assertions.assertEquals(first, second, "Second call must match first"), () -> Assertions.assertEquals(second, third, "Third call must match second"));
//     }

//     @Test
//     @DisplayName("String content equality (not reference equality) yields identical hash codes")
//     void hashCode_distinctStringInstances() {
//         NamedComponentModel modelA = new NamedComponentModel();
//         NamedComponentModel modelB = new NamedComponentModel();
//         modelA.setName(new String("shared"));
//         modelB.setName("shared");
//         Assertions.assertEquals(modelA.hashCode(), modelB.hashCode(), "Objects.hash uses String content, so different String instances with same content must give same hash");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("hashCodeGroupProvider")
//     @DisplayName("Parameterized verification of hashCode behaviours (hashCode group)")
//     void hashCode_groupParameterized(String description, String nameSpec, String expectation) {
//         switch(expectation) {
//             case "formula":
//                 model.setName(nameSpec);
//                 int superHash = getSuperHash(model);
//                 int expected = expectedHash(superHash, nameSpec);
//                 Assertions.assertEquals(expected, model.hashCode(), description + " – hash must follow the formula");
//                 break;
//             case "equality":
//                 NamedComponentModel a = new NamedComponentModel();
//                 NamedComponentModel b = new NamedComponentModel();
//                 a.setName(nameSpec);
//                 b.setName(nameSpec);
//                 Assertions.assertEquals(a.hashCode(), b.hashCode(), description + " – hash codes should be equal");
//                 break;
//             case "inequality":
//                 String[] parts = nameSpec.split("\\|");
//                 NamedComponentModel x = new NamedComponentModel();
//                 NamedComponentModel y = new NamedComponentModel();
//                 x.setName(parts[0]);
//                 y.setName(parts[1]);
//                 Assertions.assertNotEquals(x.hashCode(), y.hashCode(), description + " – hash codes should differ");
//                 break;
//             case "mutation":
//                 String[] seq = nameSpec.split("\\|");
//                 model.setName(seq[0]);
//                 int before = model.hashCode();
//                 model.setName(seq[1]);
//                 int after = model.hashCode();
//                 Assertions.assertNotEquals(before, after, description + " – hash must change after name mutation");
//                 break;
//             default:
//                 Assertions.fail("Unsupported expectation type: " + expectation);
//         }
//     }

    /**
     * Computes the hash code as {@code 31 * super.hashCode() + Objects.hash(name)}.
     *
     * <p>The implementation deliberately does **not** cache the result,
     * because the {@code name} field is mutable and the contract of
     * {@link java.lang.Object#hashCode()} requires the value to reflect the
     * current state of the object.</p>
     *
     * @return the hash code for this instance
     */
    @Override
    public int hashCode() {
        // Obtain the hash contributed by the superclass part.
        int superHash = super.hashCode();
        // Combine it with the hash of the {@code name} field.
        return 31 * superHash + Objects.hash(name);
    }

    /**
     * Equality is defined in terms of the superclass equality and the
     * {@code name} field.
     *
     * @param obj the object to compare with
     * @return {@code true} if both objects are equal
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof NamedComponentModel)) {
            return false;
        }
        if (!super.equals(obj)) {
            return false;
        }
        NamedComponentModel other = (NamedComponentModel) obj;
        return Objects.equals(this.name, other.name);
    }
}