package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ComponentModel_makeNewInstance_Test {

    /**
     * Instance‑level setup – create a fresh ComponentModel for each test.
     */
    private ComponentModel subject;

    @BeforeEach
    void setupBeforeEach() {
        subject = new ComponentModel();
        // Optionally give the original model a class name to ensure the new instance is independent.
        subject.setClassName("original.ClassName");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references – not strictly required but keeps the pattern consistent.
        subject = null;
    }

    /**
     * Verifies that {@link ComponentModel#makeNewInstance()} creates a brand‑new
     * {@link ComponentModel} object that is independent of the caller.
     */
    @Test
    void makeNewInstance_returnsFreshComponentModel() {
        // given – the subject is already prepared in @BeforeEach
        // when
        ComponentModel newInstance = subject.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should never return null");
        assertInstanceOf(ComponentModel.class, newInstance, "Returned object must be a ComponentModel");
        assertNotSame(subject, newInstance, "Returned instance must be a different object from the caller");
        // The newly created instance should have its fields at default values.
        // In this class the only mutable field is 'className'.
        assertNull(newInstance.getClassName(), "A freshly created ComponentModel should have a null className");
        // Changing the original must not affect the new instance.
        subject.setClassName("changed.ClassName");
        assertEquals("changed.ClassName", subject.getClassName(), "Original instance should reflect the new class name");
        assertNull(newInstance.getClassName(), "New instance must remain unaffected by changes to the original");
    }
}
