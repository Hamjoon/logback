package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class PropertyModel_makeNewInstance_Test {

    /**
     * Instance used as the “receiver” for the protected call.
     */
    private PropertyModel fixture;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test so that we can call the
        // protected method on it.
        fixture = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference – not strictly necessary but keeps the pattern clear.
        fixture = null;
    }

    @Test
    void makeNewInstance_returnsNewPropertyModel() {
        // GIVEN – a PropertyModel instance (fixture) already created in @BeforeEach
        // WHEN
        PropertyModel newInstance = fixture.makeNewInstance();
        // THEN
        // The method must never return {@code null}
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        // It must be an instance of PropertyModel
        assertInstanceOf(PropertyModel.class, newInstance, "makeNewInstance() should return an instance of PropertyModel");
        // It must be a different object than the one we called it on
        assertNotSame(fixture, newInstance, "makeNewInstance() should return a different object than the caller");
        // All mutable fields should be in their default state (null)
        // The public getters expose the internal state, so we can assert directly.
        assertNull(newInstance.getValue(), "Default value should be null");
        assertNull(newInstance.getScopeStr(), "Default scopeStr should be null");
        assertNull(newInstance.getFile(), "Default file should be null");
        assertNull(newInstance.getResource(), "Default resource should be null");
    }
}
