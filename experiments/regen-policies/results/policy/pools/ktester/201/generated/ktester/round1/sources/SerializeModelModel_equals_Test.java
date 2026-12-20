package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// retained from the original template; not strictly needed
@ExtendWith(MockitoExtension.class)
class SerializeModelModel_equals_Test {

    private SerializeModelModel modelA;

    private SerializeModelModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        modelA = new SerializeModelModel();
        modelB = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        modelA = null;
        modelB = null;
    }

    @Test
    @DisplayName("equals returns true when comparing the same instance")
    void equalsSameReference() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself");
    }

    @Test
    @DisplayName("equals returns false when comparing with null")
    void equalsNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null");
    }

    @Test
    @DisplayName("equals returns false when comparing with an object of a different class")
    void equalsDifferentClass() {
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    @DisplayName("equals returns false when 'file' fields differ")
    void equalsDifferentFile() {
        modelA.setFile("firstFile.xml");
        modelB.setFile("secondFile.xml");
        // Assuming the superclass part of the objects are equal (default Model state)
        assertFalse(modelA.equals(modelB), "Objects with different 'file' values must not be equal");
    }

    @Test
    @DisplayName("equals returns true when 'file' fields are equal")
    void equalsSameFile() {
        String fileName = "sharedFile.xml";
        modelA.setFile(fileName);
        modelB.setFile(fileName);
        // Assuming the superclass part of the objects are equal (default Model state)
        assertTrue(modelA.equals(modelB), "Objects with the same 'file' value must be equal");
        // Symmetry check
        assertTrue(modelB.equals(modelA), "Equality must be symmetric");
    }
}
