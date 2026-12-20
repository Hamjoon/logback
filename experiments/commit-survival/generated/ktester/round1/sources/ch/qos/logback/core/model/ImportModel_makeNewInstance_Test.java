package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ImportModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsNewImportModelInstance() {
        // given: an existing ImportModel instance
        ImportModel original = new ImportModel();
        // when: invoking the protected makeNewInstance() method
        ImportModel newInstance = original.makeNewInstance();
        // then: a non‑null ImportModel object is returned,
        //       it is a different instance from the original,
        //       and its className field is the default (null)
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(ImportModel.class, newInstance, "Returned object should be an instance of ImportModel");
        assertNotSame(original, newInstance, "Returned instance should be a different object from the original");
        assertNull(newInstance.getClassName(), "Newly created ImportModel should have a null className by default");
    }

    /**
     * Verify all behavioural expectations of {@code makeNewInstance()}:
     * <ul>
     *   <li>returns a non‑null object</li>
     *   <li>the returned reference is different from the caller</li>
     *   <li>the concrete type is exactly {@link ImportModel}</li>
     *   <li>the newly created instance has {@code className} set to {@code null}</li>
     *   <li>changing the original's state does not affect the new instance</li>
     * </ul>
     */
    @Test
    void makeNewInstance_allPropertiesVerified() {
        // given: an existing ImportModel with a non‑default state
        ImportModel original = new ImportModel();
        original.setClassName("com.example.Foo");
        // when: invoking the protected factory method
        ImportModel newInstance = original.makeNewInstance();
        // then: basic contract checks
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "Returned instance should be a different object from the original");
        assertTrue(newInstance instanceof ImportModel, "Returned object should be an instance of ImportModel");
        assertEquals(ImportModel.class, newInstance.getClass(), "Returned object's runtime class must be exactly ImportModel");
        // then: default field values (no state copying)
        assertNull(newInstance.getClassName(), "Newly created ImportModel should have a null className by default");
        // then: independence from the original after mutation
        original.setClassName("com.example.Bar");
        assertNull(newInstance.getClassName(), "Modifying the original's className must not affect the new instance");
    }

    /**
     * Ensure that {@code makeNewInstance()} completes without throwing any exception.
     */
    @Test
    void makeNewInstance_noException() {
        ImportModel model = new ImportModel();
        assertDoesNotThrow(() -> model.makeNewInstance(), "makeNewInstance() should execute without throwing exceptions");
    }
}