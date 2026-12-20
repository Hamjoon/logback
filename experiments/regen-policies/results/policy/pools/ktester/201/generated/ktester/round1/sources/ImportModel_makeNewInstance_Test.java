package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ImportModel_makeNewInstance_Test {

    static Stream<Arguments> repetitionProvider() {
        // Test with 2 and 3 repetitions to cover the “multiple calls” scenario
        return Stream.of(Arguments.of(2), Arguments.of(3));
    }

    static Stream<Arguments> isolationScenarioProvider() {
        return Stream.of(Arguments.of("modifyFreshDoesNotAffectOriginal"), Arguments.of("modifyOriginalAfterCreationDoesNotAffectFresh"));
    }

    @Test
    void makeNewInstance_returnsFreshImportModel() {
        // GIVEN: an existing ImportModel instance (the "subject")
        ImportModel original = new ImportModel();
        // set a value to ensure the new instance is fresh
        original.setClassName("com.example.Foo");
        // WHEN: invoking the protected makeNewInstance() method
        ImportModel fresh = original.makeNewInstance();
        // THEN: a new, non‑null ImportModel is returned
        assertNotNull(fresh, "makeNewInstance() should not return null");
        // AND: it is a different object from the original
        assertNotSame(original, fresh, "makeNewInstance() should create a new instance");
        // AND: the new instance is of the correct type
        assertTrue(fresh instanceof ImportModel, "Returned object should be an ImportModel");
        // AND: the freshly created instance has its default state (className should be null)
        assertNull(fresh.getClassName(), "New instance should have a null className by default");
    }

    /* ------------------------------------------------------------
     *  Group: makeNewInstance - basic creation
     * ------------------------------------------------------------ */
    @Test
    void makeNewInstance_basicCreation() {
        // GIVEN: an ImportModel with a non‑null className
        ImportModel original = new ImportModel();
        original.setClassName("com.example.Foo");
        // WHEN: we ask the protected factory method for a fresh instance
        ImportModel fresh = original.makeNewInstance();
        // THEN: a new, non‑null ImportModel is returned
        assertNotNull(fresh, "makeNewInstance() should not return null");
        // AND: it is a different object from the caller
        assertNotSame(original, fresh, "makeNewInstance() should create a new instance");
        // AND: the new instance has the default state (className == null)
        assertNull(fresh.getClassName(), "A freshly created ImportModel must have a null className by default");
    }

    /* ------------------------------------------------------------
     *  Group: makeNewInstance - independence from original state
     * ------------------------------------------------------------ */
    @Test
    void makeNewInstance_independenceFromOriginalState() {
        // GIVEN: an ImportModel whose className is set
        ImportModel original = new ImportModel();
        original.setClassName("com.example.Bar");
        // WHEN: a new instance is produced
        ImportModel fresh = original.makeNewInstance();
        // THEN: the fresh instance does NOT inherit the original's className
        assertNull(fresh.getClassName(), "Returned ImportModel must have a null className even if the original was non‑null");
    }

    /* ------------------------------------------------------------
     *  Group: makeNewInstance - type correctness
     * ------------------------------------------------------------ */
    @Test
    void makeNewInstance_typeCorrectness() {
        ImportModel original = new ImportModel();
        ImportModel fresh = original.makeNewInstance();
        // Verify runtime type hierarchy
        assertTrue(fresh instanceof ImportModel, "Returned object should be an instance of ImportModel");
        assertTrue(fresh instanceof Model, "ImportModel must also be an instance of its superclass Model");
    }

    /* ------------------------------------------------------------
     *  Group: makeNewInstance - distinct instances on repeated calls
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "Repeated call #{index} with repetitions = {0}")
    @MethodSource("repetitionProvider")
    void makeNewInstance_distinctInstancesOnRepeatedCalls(int repetitions) {
        ImportModel original = new ImportModel();
        ImportModel[] instances = new ImportModel[repetitions];
        for (int i = 0; i < repetitions; i++) {
            instances[i] = original.makeNewInstance();
            // each freshly created instance must start with a null className
            assertNull(instances[i].getClassName(), "Each new ImportModel must have a null className");
        }
        // Verify that all returned references are distinct
        for (int i = 0; i < repetitions; i++) {
            for (int j = i + 1; j < repetitions; j++) {
                assertNotSame(instances[i], instances[j], "Instances from different makeNewInstance() calls must not be the same reference");
            }
        }
    }

    /* ------------------------------------------------------------
     *  Group: makeNewInstance - isolation of mutable state after creation
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "Isolation scenario: {0}")
    @MethodSource("isolationScenarioProvider")
    void makeNewInstance_isolationOfMutableState(String scenario) {
        ImportModel original = new ImportModel();
        // Set an initial state on the original to make the scenario meaningful
        original.setClassName("com.example.Original");
        ImportModel fresh = original.makeNewInstance();
        switch(scenario) {
            case "modifyFreshDoesNotAffectOriginal":
                // Modify the fresh instance
                fresh.setClassName("com.example.Fresh");
                // Original must stay unchanged
                assertEquals("com.example.Original", original.getClassName(), "Changing className on the fresh instance must not affect the original");
                // Fresh should reflect its own change
                assertEquals("com.example.Fresh", fresh.getClassName(), "Fresh instance should retain the className it was given");
                break;
            case "modifyOriginalAfterCreationDoesNotAffectFresh":
                // Change the original after the fresh instance was created
                original.setClassName("com.example.OriginalModified");
                // Fresh must still have the default null value (it was created before the change)
                assertNull(fresh.getClassName(), "Changing the original after makeNewInstance must not affect the already created fresh instance");
                // Original reflects the new value
                assertEquals("com.example.OriginalModified", original.getClassName(), "Original should reflect the modification performed after creation");
                break;
            default:
                fail("Unknown scenario: " + scenario);
        }
    }
}