package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImportModel_makeNewInstance_Test {

    /**
     * Instance used to invoke the protected method.
     */
    private ImportModel subject;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ImportModel before each test.
        subject = new ImportModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        subject = null;
    }

    @Test
    void makeNewInstance_returnsNewImportModelInstance() {
        // GIVEN: a populated ImportModel (the "subject" is already created in @BeforeEach)
        subject.setClassName("com.example.SomeClass");
        // WHEN: invoking the protected makeNewInstance() method
        ImportModel newInstance = subject.makeNewInstance();
        // THEN: verify a fresh, correctly typed instance is returned
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(subject, newInstance, "makeNewInstance() should return a different object than the caller");
        assertTrue(newInstance instanceof ImportModel, "Returned object should be an instance of ImportModel");
        // AND: the newly created instance should have default field values.
        // className is expected to be null because the default constructor does not set it.
        assertNull(newInstance.getClassName(), "Newly created ImportModel should have null className by default");
    }
}
