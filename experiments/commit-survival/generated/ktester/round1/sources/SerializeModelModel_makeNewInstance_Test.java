package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SerializeModelModel_makeNewInstance_Test {

    // but the fields are kept for possible future extensions.
    private SerializeModelModel originalModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test case
        originalModel = new SerializeModelModel();
        // Optionally set a value to verify that the new instance does NOT inherit it
        originalModel.setFile("someFile.log");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up per‑test resources (none needed currently)
        originalModel = null;
    }

    @Test
    @DisplayName("makeNewInstance should return a brand‑new SerializeModelModel instance")
    void testMakeNewInstanceCreatesNewObject() {
        // GIVEN – an existing SerializeModelModel (already prepared in @BeforeEach)
        // WHEN – we invoke the protected makeNewInstance() method
        SerializeModelModel newInstance = originalModel.makeNewInstance();
        // THEN – verify the contract
        assertNotNull(newInstance, "makeNewInstance() must not return null");
        assertInstanceOf(SerializeModelModel.class, newInstance, "Returned object should be of type SerializeModelModel");
        assertNotSame(originalModel, newInstance, "Returned instance must be a different object than the original");
        // The newly created instance should have default field values (e.g., file == null)
        assertNull(newInstance.getFile(), "A freshly created SerializeModelModel should have a null 'file' field");
    }

    @Test
    @DisplayName("Two fresh instances created via makeNewInstance should be equal and have identical hashCodes")
    void testMakeNewInstanceEqualsAndHashCode() {
        // GIVEN – two separate original models (both have a non‑null file set in @BeforeEach)
        SerializeModelModel anotherOriginal = new SerializeModelModel();
        anotherOriginal.setFile("anotherFile.log");
        // WHEN – we create fresh instances from each original
        SerializeModelModel freshFromFirst = originalModel.makeNewInstance();
        SerializeModelModel freshFromSecond = anotherOriginal.makeNewInstance();
        // THEN – both fresh instances should be equal (default state) and share hashCode
        assertEquals(freshFromFirst, freshFromSecond, "Two default instances should be equal according to equals()");
        assertEquals(freshFromFirst.hashCode(), freshFromSecond.hashCode(), "Hash codes of two equal default instances must match");
    }

    @Test
    @DisplayName("New instance must not be equal to the original after the original's file property is set")
    void testMakeNewInstanceNotEqualToOriginalAfterFileSet() {
        // GIVEN – originalModel already has file set to a non‑null value (done in @BeforeEach)
        // WHEN – we obtain a fresh instance
        SerializeModelModel freshInstance = originalModel.makeNewInstance();
        // THEN – the fresh instance should not be equal to the original (different 'file' state)
        assertNotEquals(originalModel, freshInstance, "A fresh instance with default state must not be equal to the original that has a non‑null file");
    }

    @Test
    @DisplayName("Equality of a fresh instance with a manually constructed default instance")
    void testFreshInstanceEqualsManualDefaultInstance() {
        // GIVEN – a fresh instance via makeNewInstance
        SerializeModelModel freshInstance = originalModel.makeNewInstance();
        // AND – a manually constructed instance with default state
        // file == null by default
        SerializeModelModel manualDefault = new SerializeModelModel();
        // THEN – they should be equal and have the same hashCode
        assertEquals(freshInstance, manualDefault, "Fresh instance should be equal to a manually created default instance");
        assertEquals(freshInstance.hashCode(), manualDefault.hashCode(), "Hash codes should match for equal default instances");
    }
}
