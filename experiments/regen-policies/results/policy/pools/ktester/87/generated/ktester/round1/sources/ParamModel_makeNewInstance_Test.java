package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParamModel_makeNewInstance_Test {

    private ParamModel original;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ParamModel for each test and give it a non‑null value
        original = new ParamModel();
        original.setValue("initialValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary)
        original = null;
    }

    @Test
    void makeNewInstance_returnsFreshParamModel() {
        // GIVEN: a ParamModel instance with a non‑null value (set in @BeforeEach)
        // WHEN: we invoke the protected makeNewInstance method
        ParamModel newInstance = original.makeNewInstance();
        // THEN: a new ParamModel object is returned
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(original, newInstance, "makeNewInstance should return a different instance");
        assertTrue(newInstance instanceof ParamModel, "Returned object should be of type ParamModel");
        // The newly created instance should have its fields in the default state
        // (value is null because the default constructor does not set it)
        assertNull(newInstance.getValue(), "New instance should have null value by default");
        // Equality should reflect the different state
        assertNotEquals(original, newInstance, "Original and new instances should not be equal");
    }

    /**
     * Ensure that successive calls to {@code makeNewInstance()} each produce
     * a distinct object. This validates that no internal caching or singleton
     * behaviour is introduced.
     */
    @Test
    void makeNewInstance_multipleCallsProduceDistinctObjects() {
        // GIVEN: a ParamModel instance (already prepared in @BeforeEach)
        // WHEN: we call makeNewInstance() twice
        ParamModel firstInstance = original.makeNewInstance();
        ParamModel secondInstance = original.makeNewInstance();
        // THEN: both results are non‑null and distinct from each other and from the original
        assertNotNull(firstInstance, "First call should not return null");
        assertNotNull(secondInstance, "Second call should not return null");
        assertNotSame(original, firstInstance, "First instance must differ from the original");
        assertNotSame(original, secondInstance, "Second instance must differ from the original");
        assertNotSame(firstInstance, secondInstance, "Two consecutive calls should produce different object references");
        // Additionally, both fresh instances should have a null value regardless of the original's state
        assertNull(firstInstance.getValue(), "First fresh instance should have null value");
        assertNull(secondInstance.getValue(), "Second fresh instance should have null value");
    }
}
