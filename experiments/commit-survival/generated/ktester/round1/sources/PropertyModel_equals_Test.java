package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_equals_Test {

    private PropertyModel modelA;

    private PropertyModel modelB;

    /**
     * Simple POJO used to feed parameterised tests.
     */
    private static final class TestData {

        final String name;

        final String file;

        final String resource;

        final String scopeStr;

        final String value;

        TestData(String name, String file, String resource, String scopeStr, String value) {
            this.name = name;
            this.file = file;
            this.resource = resource;
            this.scopeStr = scopeStr;
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        modelA = new PropertyModel();
        modelB = new PropertyModel();
        // Default (baseline) values – they will be overridden in the
        // individual test cases when required.
        modelA.setFile("config.xml");
        modelA.setResource("classpath:myresource");
        modelA.setScopeStr("context");
        modelA.setValue("someValue");
        setName(modelA, "defaultName");
        modelB.setFile("config.xml");
        modelB.setResource("classpath:myresource");
        modelB.setScopeStr("context");
        modelB.setValue("someValue");
        setName(modelB, "defaultName");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        modelA = null;
        modelB = null;
    }

    /**
     * Sets the {@code name} field defined in {@link NamedModel} via reflection.
     */
    private static void setName(PropertyModel target, String name) {
        try {
            Field f = NamedModel.class.getDeclaredField("name");
            f.setAccessible(true);
            f.set(target, name);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a {@link PropertyModel} populated from the supplied data map.
     */
    private static PropertyModel createModel(TestData data) {
        PropertyModel m = new PropertyModel();
        // Apply values – nulls are left as‑is.
        if (data.file != null)
            m.setFile(data.file);
        if (data.resource != null)
            m.setResource(data.resource);
        if (data.scopeStr != null)
            m.setScopeStr(data.scopeStr);
        if (data.value != null)
            m.setValue(data.value);
        setName(m, data.name);
        return m;
    }

    private static Stream<Arguments> nullAndTypeProvider() {
        return Stream.of(Arguments.of(null, false, "Passing a null argument should return false because the method checks for null via `super.equals(obj)` which returns false."), Arguments.of("some string", false, "Argument of a different runtime class (e.g., String) should cause the `getClass() != obj.getClass()` check to fail and return false."));
    }

    private static Stream<Arguments> superClassEqualityProvider() {
        // Different name – should be false
        TestData diffName = new TestData("differentName", "config.xml", "classpath:app.properties", "local", "123");
        // Same name – should be true (all other fields match the defaults set in @BeforeEach)
        TestData sameName = new TestData("defaultName", "config.xml", "classpath:app.properties", "local", "123");
        return Stream.of(Arguments.of(diffName, false, "Both objects have identical PropertyModel fields but different `name` (inherited from NamedModel). The `super.equals(obj)` call fails, so equals returns false."), Arguments.of(sameName, true, "All fields, including the inherited `name`, match. Both `super.equals` and the field‑by‑field checks succeed, returning true."));
    }

    private static Stream<Arguments> singleFieldDifferenceProvider() {
        return Stream.of(// file differs
        Arguments.of(new TestData("propB", "file1.txt", null, "global", "val1"), false, "The `file` field differs (`file` is null in the target, \"file1.txt\" in obj). All other fields match, but the inequality of `file` makes equals return false."), // resource differs
        Arguments.of(new TestData("propB", null, "res2", "global", "val1"), false, "The `resource` field differs while other fields (including name) are equal, causing equals to return false."), // scopeStr differs
        Arguments.of(new TestData("propB", null, "res1", "local", "val1"), false, "The `scopeStr` field differs (`global` vs `local`). Equality fails."), // value differs
        Arguments.of(new TestData("propB", null, "res1", "global", "different"), false, "The `value` field differs while all other fields match, leading to a false result."));
    }

    @Test
    void equals_isReflexive() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    void equals_nullComparisonReturnsFalse() {
        assertFalse(modelA.equals(null), "Comparing with null must return false");
    }

    @Test
    void equals_differentClassReturnsFalse() {
        assertFalse(modelA.equals("some string"), "Comparing with an unrelated class must return false");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        assertTrue(modelA.equals(modelB), "Objects with identical field values must be equal");
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }

    @Test
    void equals_differentFile_returnsFalse() {
        modelB.setFile("other.xml");
        assertFalse(modelA.equals(modelB), "Different 'file' values should make objects unequal");
    }

    @Test
    void equals_differentResource_returnsFalse() {
        modelB.setResource("classpath:otherresource");
        assertFalse(modelA.equals(modelB), "Different 'resource' values should make objects unequal");
    }

    @Test
    void equals_differentScopeStr_returnsFalse() {
        modelB.setScopeStr("differentScope");
        assertFalse(modelA.equals(modelB), "Different 'scopeStr' values should make objects unequal");
    }

    @Test
    void equals_differentValue_returnsFalse() {
        modelB.setValue("otherValue");
        assertFalse(modelA.equals(modelB), "Different 'value' values should make objects unequal");
    }

    @Test
    void equals_referenceEquality() {
        // The argument is the exact same reference as the target object.
        assertTrue(modelA.equals(modelA), "The argument is the exact same reference as the target object, so the first `if (this == obj)` branch returns true.");
    }

    @ParameterizedTest(name = "[{index}] obj = {0}")
    @MethodSource("nullAndTypeProvider")
    void equals_nullAndTypeChecks(Object other, boolean expected, String description) {
        assertEquals(expected, modelA.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] name = {0}")
    @MethodSource("superClassEqualityProvider")
    void equals_superClassEquality(TestData data, boolean expected, String description) {
        // modelA already has name = "defaultName" from @BeforeEach.
        // Build modelB according to the test data.
        PropertyModel other = createModel(data);
        assertEquals(expected, modelA.equals(other), description);
    }

    @Test
    void equals_allFieldsNullAndSameName_returnsTrue() {
        // Both objects have the same name and all PropertyModel fields are null.
        // reset to clean state
        modelA = new PropertyModel();
        modelB = new PropertyModel();
        setName(modelA, "propA");
        setName(modelB, "propA");
        // all other fields stay null
        assertTrue(modelA.equals(modelB), "Both objects have the same name and all PropertyModel fields are null. `Objects.equals(null, null)` yields true for each field, so equals returns true.");
    }

    @ParameterizedTest(name = "[{index}] differing field = {0}")
    @MethodSource("singleFieldDifferenceProvider")
    void equals_singleFieldDifference(TestData data, boolean expected, String description) {
        // modelA has all fields null and name "propB"
        modelA = new PropertyModel();
        setName(modelA, "propB");
        // fields stay null (baseline)
        PropertyModel other = createModel(data);
        assertEquals(expected, modelA.equals(other), description);
    }

    @Test
    void equals_multipleFieldsDiffer_returnFalse() {
        // modelA with baseline null fields and name "propC"
        modelA = new PropertyModel();
        setName(modelA, "propC");
        // fields stay null
        TestData data = new TestData("propC", "fileX.xml", "resX", "session", "valX");
        PropertyModel other = createModel(data);
        assertFalse(modelA.equals(other), "More than one field (`file`, `resource`, `scopeStr`, `value`) differ from the target object. The method short‑circuits on the first mismatch and returns false.");
    }
}