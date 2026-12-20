package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyModel_hashCode_Test {

    private PropertyModel modelA;

    private PropertyModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create two fresh instances before each test
        modelA = new PropertyModel();
        modelB = new PropertyModel();
        // Initialise them with identical values
        modelA.setFile("config.xml");
        modelA.setResource("classpath:myResource");
        modelA.setScopeStr("context");
        modelA.setValue("someValue");
        modelB.setFile("config.xml");
        modelB.setResource("classpath:myResource");
        modelB.setScopeStr("context");
        modelB.setValue("someValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean references – not strictly required but keeps the pattern clear
        modelA = null;
        modelB = null;
    }

    /**
     * Helper that sets the inherited {@code name} field via reflection.
     */
    private static void setName(PropertyModel model, String name) {
        try {
            // First try a public setter (if it exists)
            model.getClass().getMethod("setName", String.class).invoke(model, name);
        } catch (NoSuchMethodException e) {
            // Fallback to direct field access
            try {
                Field nameField = NamedModel.class.getDeclaredField("name");
                nameField.setAccessible(true);
                nameField.set(model, name);
            } catch (ReflectiveOperationException ex) {
                throw new RuntimeException("Unable to set name via reflection", ex);
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to invoke setName", e);
        }
    }

    /**
     * Provides a stream of single‑model scenarios.
     * Each argument contains a description and the five fields (name, value,
     * scopeStr, file, resource). {@code null} denotes that the setter is not called.
     */
    private static Stream<Arguments> singleModelProvider() {
        return Stream.of(// All fields null
        Arguments.of("All fields null", null, null, null, null, null), // Only name set (inherited from NamedModel)
        Arguments.of("Only name set", "propA", null, null, null, null), // Name + value
        Arguments.of("Name and value set", "propA", "val1", null, null, null), // Name + value + scopeStr
        Arguments.of("Name, value and scopeStr set", "propA", "val1", "global", null, null), // Name, value, scopeStr, file
        Arguments.of("Name, value, scopeStr and file set", "propA", "val1", "global", "/tmp/config.xml", null), // All fields non‑null
        Arguments.of("All fields non‑null", "propA", "val1", "global", "/tmp/config.xml", "classpath:logback.xml"), // Edge case: empty strings for all fields
        Arguments.of("All fields empty strings", "propZ", "", "", "", ""));
    }

    /**
     * Provides pairs of models that differ in at least one field.
     * The expectation is that their hashCodes are *very likely* different.
     */
    private static Stream<Arguments> differingModelProvider() {
        return Stream.of(// Differ only by the inherited name
        Arguments.of("Different name", "propX", "v", "local", "a.txt", "r1", "propY", "v", "local", "a.txt", "r1"));
    }

    @Test
    void hashCode_isConsistentAcrossMultipleInvocations() {
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple calls");
    }

    @Test
    void hashCode_isEqualForObjectsWithSameState() {
        assertEquals(modelA, modelB, "Pre‑condition: the two objects must be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Objects that are equal must have identical hashCodes");
    }

    @Test
    void hashCode_differsWhenFileChanges() {
        modelB.setFile("different.xml");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing 'file' should affect the hashCode");
    }

    @Test
    void hashCode_differsWhenResourceChanges() {
        modelB.setResource("classpath:otherResource");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing 'resource' should affect the hashCode");
    }

    @Test
    void hashCode_differsWhenScopeStrChanges() {
        modelB.setScopeStr("differentScope");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing 'scopeStr' should affect the hashCode");
    }

    @Test
    void hashCode_differsWhenValueChanges() {
        modelB.setValue("differentValue");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing 'value' should affect the hashCode");
    }

    /**
     * For each scenario we verify:
     * <ul>
     *   <li>hashCode is deterministic (same value on repeated calls)</li>
     *   <li>Two distinct instances with identical state produce the same hashCode</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("singleModelProvider")
    void hashCode_deterministicAndIdenticalInstances(String description, String name, String value, String scopeStr, String file, String resource) {
        // First instance
        PropertyModel model1 = new PropertyModel();
        if (name != null)
            setName(model1, name);
        if (value != null)
            model1.setValue(value);
        if (scopeStr != null)
            model1.setScopeStr(scopeStr);
        if (file != null)
            model1.setFile(file);
        if (resource != null)
            model1.setResource(resource);
        // Determinism check
        int first = model1.hashCode();
        int second = model1.hashCode();
        assertEquals(first, second, () -> "hashCode must be deterministic for scenario: " + description);
        // Second instance with the same state
        PropertyModel model2 = new PropertyModel();
        if (name != null)
            setName(model2, name);
        if (value != null)
            model2.setValue(value);
        if (scopeStr != null)
            model2.setScopeStr(scopeStr);
        if (file != null)
            model2.setFile(file);
        if (resource != null)
            model2.setResource(resource);
        assertEquals(first, model2.hashCode(), () -> "Two instances with identical state should have equal hashCodes for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("differingModelProvider")
    void hashCode_differentObjectsYieldDifferentHashCodes(String description, String name1, String value1, String scope1, String file1, String resource1, String name2, String value2, String scope2, String file2, String resource2) {
        PropertyModel m1 = new PropertyModel();
        if (name1 != null)
            setName(m1, name1);
        if (value1 != null)
            m1.setValue(value1);
        if (scope1 != null)
            m1.setScopeStr(scope1);
        if (file1 != null)
            m1.setFile(file1);
        if (resource1 != null)
            m1.setResource(resource1);
        PropertyModel m2 = new PropertyModel();
        if (name2 != null)
            setName(m2, name2);
        if (value2 != null)
            m2.setValue(value2);
        if (scope2 != null)
            m2.setScopeStr(scope2);
        if (file2 != null)
            m2.setFile(file2);
        if (resource2 != null)
            m2.setResource(resource2);
        // While hash collisions are theoretically possible, for the chosen
        // values they are extremely unlikely, so we assert inequality.
        assertNotEquals(m1.hashCode(), m2.hashCode(), () -> "hashCodes should differ when at least one field differs: " + description);
    }
}
