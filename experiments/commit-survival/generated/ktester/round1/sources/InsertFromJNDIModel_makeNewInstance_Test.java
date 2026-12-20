package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_makeNewInstance_Test {

    // but the fields are kept for possible future extensions.
    private InsertFromJNDIModel subject;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        subject = new InsertFromJNDIModel();
        // Populate fields to verify that the new instance is independent
        subject.setAs("originalAs");
        subject.setEnvEntryName("originalEnv");
        subject.setScopeStr("originalScope");
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup per‑test resources – none required at the moment
        subject = null;
    }

    @Test
    void makeNewInstance_returnsDistinctInsertFromJNDIModel() {
        // GIVEN – a fully‑initialised InsertFromJNDIModel (created in @BeforeEach)
        // WHEN
        InsertFromJNDIModel newInstance = subject.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(InsertFromJNDIModel.class, newInstance, "Returned object must be an InsertFromJNDIModel");
        assertNotSame(subject, newInstance, "makeNewInstance() must return a new object, not the same reference");
        // The newly created instance should have its fields in the default state
        // (null for all String properties) because the default constructor does not set them.
        assertNull(newInstance.getAs(), "New instance's 'as' property should be null");
        assertNull(newInstance.getEnvEntryName(), "New instance's 'envEntryName' property should be null");
        assertNull(newInstance.getScopeStr(), "New instance's 'scopeStr' property should be null");
        // Modifying the original should not affect the new instance
        subject.setAs("modifiedAs");
        assertEquals("modifiedAs", subject.getAs(), "Original instance should reflect the change we just made");
        assertNull(newInstance.getAs(), "New instance must remain unchanged after original is modified");
    }

    /**
     * Ensure that repeated invocations each produce a fresh object.
     */
    @Test
    void makeNewInstance_multipleCalls_produceDistinctInstances() {
        // WHEN
        InsertFromJNDIModel i1 = subject.makeNewInstance();
        InsertFromJNDIModel i2 = subject.makeNewInstance();
        InsertFromJNDIModel i3 = subject.makeNewInstance();
        // THEN
        List<InsertFromJNDIModel> instances = Arrays.asList(i1, i2, i3);
        // All must be non‑null and of the exact type
        instances.forEach(i -> {
            assertNotNull(i, "Each makeNewInstance() call must return a non‑null object");
            assertInstanceOf(InsertFromJNDIModel.class, i, "Each returned object must be an InsertFromJNDIModel");
        });
        // Verify distinct references
        assertAll("distinctness", () -> assertNotSame(i1, i2, "i1 and i2 must be different objects"), () -> assertNotSame(i1, i3, "i1 and i3 must be different objects"), () -> assertNotSame(i2, i3, "i2 and i3 must be different objects"));
    }

    /**
     * Guard against accidental refactoring that could return null.
     */
    @Test
    void makeNewInstance_returnsNonNull() {
        InsertFromJNDIModel newInstance = subject.makeNewInstance();
        assertNotNull(newInstance, "makeNewInstance() must never return null");
    }

    /**
     * The runtime class of the returned object must be exactly InsertFromJNDIModel,
     * not a subclass or a Mockito proxy.
     */
    @Test
    void makeNewInstance_returnsExactClass() {
        InsertFromJNDIModel newInstance = subject.makeNewInstance();
        assertEquals(InsertFromJNDIModel.class, newInstance.getClass(), "Returned object's class must be exactly InsertFromJNDIModel");
    }

    /**
     * The newly created instance should not be considered equal to the source object
     * and must have a different hash code, confirming that no state is shared.
     */
    @Test
    void makeNewInstance_equalsAndHashCodeIndependence() {
        // GIVEN a fully‑initialised subject (set up in @BeforeEach)
        InsertFromJNDIModel newInstance = subject.makeNewInstance();
        // THEN the two objects are not equal
        assertNotEquals(subject, newInstance, "Original and new instance must not be equal (different state)");
        // AND their hash codes differ (a best‑effort check; equals contract implies this)
        assertNotEquals(subject.hashCode(), newInstance.hashCode(), "Hash codes should differ for objects with different state");
    }
}
