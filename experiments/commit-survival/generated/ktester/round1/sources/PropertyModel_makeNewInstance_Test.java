package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyModel_makeNewInstance_Test {

    /**
     * The instance used as the source for the protected {@code makeNewInstance()} call.
     */
    private PropertyModel source;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh source object before each test.
        source = new PropertyModel();
        // Optionally set some fields to non‑default values to ensure the new instance is
        // really a fresh one (the method is expected to ignore the current state).
        source.setValue("someValue");
        source.setScopeStr("local");
        source.setFile("myFile.txt");
        source.setResource("myResource");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; helps the garbage collector and isolates tests.
        source = null;
    }

    @Test
    void makeNewInstance_returnsNewPropertyModelInstance() {
        // when
        PropertyModel newInstance = source.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(source, newInstance, "The returned instance must be a different object");
        assertTrue(newInstance instanceof PropertyModel, "Returned object must be of type PropertyModel");
    }

    @Test
    void makeNewInstance_createsInstanceWithDefaultState() {
        // when
        PropertyModel newInstance = source.makeNewInstance();
        // then – all mutable fields should be in their default (null) state
        assertNull(newInstance.getValue(), "value should be null in a freshly created instance");
        assertNull(newInstance.getScopeStr(), "scopeStr should be null in a freshly created instance");
        assertNull(newInstance.getFile(), "file should be null in a freshly created instance");
        assertNull(newInstance.getResource(), "resource should be null in a freshly created instance");
    }

    @Test
    @DisplayName("Returned instance implements the superclass NamedModel")
    void makeNewInstance_hasCorrectTypeHierarchy() {
        // when
        PropertyModel newInstance = source.makeNewInstance();
        // then
        assertTrue(newInstance instanceof NamedModel, "Returned object must also be an instance of NamedModel (its superclass)");
    }

    @Test
    @DisplayName("State of source object does not leak into the newly created instance")
    void makeNewInstance_stateIsolation_fieldsRemainNull() {
        // source already has non‑null values (set in @BeforeEach)
        // when
        PropertyModel newInstance = source.makeNewInstance();
        // then – the new instance must still have null fields despite source being populated
        assertAll(() -> assertNull(newInstance.getValue(), "value must be null"), () -> assertNull(newInstance.getScopeStr(), "scopeStr must be null"), () -> assertNull(newInstance.getFile(), "file must be null"), () -> assertNull(newInstance.getResource(), "resource must be null"));
    }

    @Test
    @DisplayName("equals() reports false between populated source and fresh instance")
    void makeNewInstance_stateIsolation_equalsIsFalse() {
        // source is populated with non‑null values (set in @BeforeEach)
        // when
        PropertyModel newInstance = source.makeNewInstance();
        // then – objects are different and not equal
        assertNotSame(source, newInstance, "References must differ");
        assertFalse(newInstance.equals(source), "equals() should return false because the two objects have different field values");
    }

    @ParameterizedTest(name = "[{index}] makeNewInstance() called on a fresh source")
    @ValueSource(booleans = { true, false })
    @DisplayName("Repeated calls always produce independent fresh instances")
    void makeNewInstance_multipleCallsProduceIndependentObjects(boolean dummy) {
        // The dummy boolean is only used to trigger multiple invocations; its value is irrelevant.
        // when
        PropertyModel first = source.makeNewInstance();
        PropertyModel second = source.makeNewInstance();
        // then
        assertAll(() -> assertNotSame(first, second, "Each call must return a distinct instance"), () -> assertNull(first.getValue(), "First instance's value must be null"), () -> assertNull(second.getValue(), "Second instance's value must be null"));
    }
}