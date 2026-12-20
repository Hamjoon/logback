package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class NamedComponentModel_makeNewInstance_Test {

    /**
     * Instance used as the source for {@code makeNewInstance()} calls.
     */
    private NamedComponentModel source;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh source object before each test.
        source = new NamedComponentModel();
        // Optionally set a name to ensure the new instance does NOT copy it.
        source.setName("original-name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        source = null;
    }

    /**
     * Verify that {@code makeNewInstance()} returns a non‑null object of the
     * expected type and that it is a distinct instance from the caller.
     */
    @Test
    void shouldCreateANewNamedComponentModelInstance() {
        // when
        NamedComponentModel newInstance = source.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(NamedComponentModel.class, newInstance, "Returned object should be a NamedComponentModel");
        assertNotSame(source, newInstance, "Returned instance must be a different object than the source");
    }

    /**
     * Verify that the newly created instance starts with the default state
     * (i.e., its {@code name} field is {@code null} and no other side‑effects
     * from the source object are carried over).
     */
    @Test
    void newInstanceShouldHaveDefaultState() {
        // when
        NamedComponentModel newInstance = source.makeNewInstance();
        // then
        assertNull(newInstance.getName(), "A freshly created NamedComponentModel should have a null name");
        // Additional default checks can be added here if ComponentModel defines
        // other observable defaults.
    }

    /**
     * Ensure that calling {@code makeNewInstance()} repeatedly yields distinct
     * objects each time.
     */
    @Test
    void repeatedCallsShouldProduceDistinctObjects() {
        // when
        NamedComponentModel first = source.makeNewInstance();
        NamedComponentModel second = source.makeNewInstance();
        // then
        assertNotSame(first, second, "Each call to makeNewInstance() should produce a distinct object");
        assertNull(first.getName(), "First instance should have a null name by default");
        assertNull(second.getName(), "Second instance should have a null name by default");
    }
}
