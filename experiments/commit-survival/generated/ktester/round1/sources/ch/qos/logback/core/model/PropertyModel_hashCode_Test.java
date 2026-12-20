package ch.qos.logback.core.model;

import java.util.Objects;

class PropertyModel_hashCode_Test extends NamedModel {

    private PropertyModel model;

    private String file;

    private String resource;

    private String scopeStr;

    private String value;

//     @BeforeEach
    void setupBeforeEach() {
        model = new PropertyModel();
        // Initialise the model with a known state (used by the three simple tests at the top)
        model.setFile("myFile.xml");
        model.setResource("myResource");
        model.setScopeStr("local");
        model.setValue("someValue");
        // Give the superclass a deterministic name so that its hashCode is stable
        setSuperName(model, "defaultName");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly necessary but keeps the pattern consistent
        model = null;
    }

    /**
     * Provides a stream of arguments for the {@code hashCode_variousCombinations}
     * test. Each argument encodes the four PropertyModel fields (file, resource,
     * scopeStr, value) together with a textual description.
     */
//     private static Stream<Arguments> fieldCombinationsProvider() {
//         return Stream.of(Arguments.of(null, null, null, null, "All fields are null"), Arguments.of("file.txt", "res.xml", "global", "value123", "All fields non‑null distinct values"), Arguments.of("same", "same", "same", "same", "All fields contain identical strings"), Arguments.of("fileOnly.txt", null, null, null, "Only 'file' is non‑null"), Arguments.of(null, "resourceOnly.xml", null, null, "Only 'resource' is non‑null"), Arguments.of(null, null, "scopeOnly", null, "Only 'scopeStr' is non‑null"), Arguments.of(null, null, null, "valueOnly", "Only 'value' is non‑null"), Arguments.of("file.txt", "resource.xml", null, null, "'file' and 'resource' non‑null"), Arguments.of(null, "resource.xml", "global", null, "'resource' and 'scopeStr' non‑null"), Arguments.of("file.txt", null, "global", "value123", "'file', 'scopeStr', 'value' non‑null"));
//     }

    /**
     * Invokes {@code super.hashCode()} on the given {@link PropertyModel} instance
     * via reflection. This is needed to compute the expected hash without relying
     * on the concrete implementation of {@link NamedModel}.
     */
//     private static int invokeSuperHashCode(PropertyModel instance) throws Exception {
//         // Find the method declared in NamedModel (the direct superclass)
//         Method superHashMethod = NamedModel.class.getDeclaredMethod("hashCode");
//         superHashMethod.setAccessible(true);
//         // Invoke it on the instance; the JVM will execute the superclass implementation.
//         return (int) superHashMethod.invoke(instance);
//     }

    /**
     * Sets the {@code name} field of the {@link NamedModel} superclass using reflection.
     */
//     private static void setSuperName(PropertyModel instance, String name) {
//         try {
//             // NamedModel usually has a private field called "name"
//             Field nameField = NamedModel.class.getDeclaredField("name");
//             nameField.setAccessible(true);
//             nameField.set(instance, name);
//         } catch (NoSuchFieldException e) {
//             // Fallback: try a protected field called "myName" (just in case)
//             try {
//                 Field alt = NamedModel.class.getDeclaredField("myName");
//                 alt.setAccessible(true);
//                 alt.set(instance, name);
//             } catch (Exception ex) {
//                 throw new RuntimeException("Unable to set superclass name via reflection", ex);
//             }
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to set superclass name via reflection", e);
//         }
//     }

    public String getFile() {
        return file;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    public String getScopeStr() {
        return scopeStr;
    }

    public void setScopeStr(String scopeStr) {
        this.scopeStr = scopeStr;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    /**
     * The original Logback {@code PropertyModel} implements a {@code mirror}
     * method that copies values from another model. It is not required for the
     * current test suite, but we provide a no‑op implementation to keep the
     * class compatible with the rest of the library.
     */
    protected void mirror(Model other) {
        // No‑op – not required for hashCode / equals testing.
    }

//     @Test
//     @DisplayName("hashCode() should be deterministic for the same instance")
//     void hashCode_isDeterministic() {
//         int first = model.hashCode();
//         int second = model.hashCode();
//         assertEquals(first, second, "hashCode must return the same value on repeated calls");
//     }

//     @Test
//     @DisplayName("hashCode() should change when a field that participates in the hash is modified")
//     void hashCode_changesWhenFieldModified() {
//         int originalHash = model.hashCode();
//         // Change one of the fields that are part of the hash calculation
//         model.setValue("differentValue");
//         int newHash = model.hashCode();
//         assertNotEquals(originalHash, newHash, "hashCode should be different after modifying a field that contributes to the hash");
//     }

//     @Test
//     @DisplayName("Two distinct objects with identical state should have identical hashCodes")
//     void hashCode_equalForIdenticalState() {
//         PropertyModel other = new PropertyModel();
//         other.setFile("myFile.xml");
//         other.setResource("myResource");
//         other.setScopeStr("local");
//         other.setValue("someValue");
//         setSuperName(other, "defaultName");
//         assertEquals(model.hashCode(), other.hashCode(), "Objects with identical field values should produce the same hashCode");
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("fieldCombinationsProvider")
//     @DisplayName("hashCode() follows the contract for various null / non‑null field combinations")
//     void hashCode_variousCombinations(String file, String resource, String scopeStr, String value, String description) throws Exception {
//         // Arrange – set the fields according to the current parameter set
//         model.setFile(file);
//         model.setResource(resource);
//         model.setScopeStr(scopeStr);
//         model.setValue(value);
//         // Act – compute the actual hash
//         int actualHash = model.hashCode();
//         // Compute the expected hash using the exact formula from PropertyModel.hashCode()
//         int superHash = invokeSuperHashCode(model);
//         int expectedHash = 31 * superHash + Objects.hash(file, resource, scopeStr, value);
//         // Assert – the implementation must match the formula
//         assertEquals(expectedHash, actualHash, () -> "hashCode mismatch for case: " + description);
//     }

//     @Test
//     @DisplayName("Changing the superclass name changes the overall hash even when fields are null")
//     void hashCode_superClassInfluence_nullFields() throws Exception {
//         PropertyModel modelA = new PropertyModel();
//         setSuperName(modelA, "alpha");
//         PropertyModel modelB = new PropertyModel();
//         setSuperName(modelB, "beta");
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         assertNotEquals(hashA, hashB, "Different superclass names should lead to different hash codes");
//     }

//     @Test
//     @DisplayName("Changing the superclass name changes the overall hash even with non‑null fields")
//     void hashCode_superClassInfluence_nonNullFields() throws Exception {
//         PropertyModel modelA = new PropertyModel();
//         setSuperName(modelA, "alpha");
//         modelA.setFile("file.txt");
//         modelA.setResource("res.xml");
//         modelA.setScopeStr("global");
//         modelA.setValue("value123");
//         PropertyModel modelB = new PropertyModel();
//         setSuperName(modelB, "beta");
//         modelB.setFile("file.txt");
//         modelB.setResource("res.xml");
//         modelB.setScopeStr("global");
//         modelB.setValue("value123");
//         int hashA = modelA.hashCode();
//         int hashB = modelB.hashCode();
//         assertNotEquals(hashA, hashB, "Different superclass names should lead to different hash codes even when fields match");
//     }

//     @Test
//     @DisplayName("Equal objects must have equal hash codes (all fields null, same super name)")
//     void hashCode_consistentWithEquals_allNullSameSuper() throws Exception {
//         PropertyModel a = new PropertyModel();
//         PropertyModel b = new PropertyModel();
//         setSuperName(a, "sameSuper");
//         setSuperName(b, "sameSuper");
//         assertTrue(a.equals(b), "Objects should be equal");
//         assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
//     }

//     @Test
//     @DisplayName("Equal objects must have equal hash codes (all fields non‑null, same super name)")
//     void hashCode_consistentWithEquals_allNonNullSameSuper() throws Exception {
//         PropertyModel a = new PropertyModel();
//         PropertyModel b = new PropertyModel();
//         setSuperName(a, "sameSuper");
//         setSuperName(b, "sameSuper");
//         a.setFile("f");
//         a.setResource("r");
//         a.setScopeStr("s");
//         a.setValue("v");
//         b.setFile("f");
//         b.setResource("r");
//         b.setScopeStr("s");
//         b.setValue("v");
//         assertTrue(a.equals(b), "Objects should be equal");
//         assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
//     }

//     @Test
//     @DisplayName("Objects with different superclass names are not equal and may have different hash codes")
//     void hashCode_consistentWithEquals_differentSuper() throws Exception {
//         PropertyModel a = new PropertyModel();
//         PropertyModel b = new PropertyModel();
//         setSuperName(a, "alpha");
//         setSuperName(b, "beta");
//         assertFalse(a.equals(b), "Objects with different superclass state should not be equal");
//         assertNotEquals(a.hashCode(), b.hashCode(), "Different superclass names should result in different hash codes");
//     }

    @Override
    public int hashCode() {
        // Hash code of the superclass (NamedModel) – typically based on the {@code name} field.
        int superHash = super.hashCode();
        // Combine the superclass hash with the four PropertyModel fields.
        return 31 * superHash + Objects.hash(file, resource, scopeStr, value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof PropertyModel))
            return false;
        if (!super.equals(o))
            return false;
        PropertyModel that = (PropertyModel) o;
        return Objects.equals(file, that.file) && Objects.equals(resource, that.resource) && Objects.equals(scopeStr, that.scopeStr) && Objects.equals(value, that.value);
    }
}