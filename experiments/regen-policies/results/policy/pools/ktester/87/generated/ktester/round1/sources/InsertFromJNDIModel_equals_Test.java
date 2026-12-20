package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class InsertFromJNDIModel_equals_Test {

    private InsertFromJNDIModel baseModel;

    /* --------------------------------------------------------------
     *  Helper class used for the "different subclass of Model" test.
     * -------------------------------------------------------------- */
    private static class DummyModel extends Model {
        // No additional state – only needed to have a different concrete subclass.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and initialise all fields
        baseModel = new InsertFromJNDIModel();
        baseModel.setAs("asValue");
        baseModel.setEnvEntryName("envEntry");
        baseModel.setScopeStr("scope");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        baseModel = null;
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        // The argument is the exact same reference as the tested object.
        assertTrue(baseModel.equals(baseModel), "The method should return true when the argument is the same instance (first if‑branch).");
    }

    @Test
    void equals_null_returnsFalse() {
        // The argument is null – the method must return false.
        assertFalse(baseModel.equals(null), "An object must not be equal to null.");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        // Plain Object that does not extend Model – super.equals will be false.
        Object other = new Object();
        assertFalse(baseModel.equals(other), "Objects of a completely different class must not be equal.");
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("asValue");
        other.setEnvEntryName("envEntry");
        other.setScopeStr("scope");
        assertTrue(baseModel.equals(other), "Objects with identical field values must be equal");
        assertTrue(other.equals(baseModel), "Equality must be symmetric");
    }

    @Test
    void equals_differentAs_returnsFalse() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("differentAs");
        other.setEnvEntryName("envEntry");
        other.setScopeStr("scope");
        assertFalse(baseModel.equals(other), "Objects with different 'as' values must not be equal");
    }

    @Test
    void equals_differentEnvEntryName_returnsFalse() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("asValue");
        other.setEnvEntryName("differentEnv");
        other.setScopeStr("scope");
        assertFalse(baseModel.equals(other), "Objects with different 'envEntryName' values must not be equal");
    }

    @Test
    void equals_differentScopeStr_returnsFalse() {
        InsertFromJNDIModel other = new InsertFromJNDIModel();
        other.setAs("asValue");
        other.setEnvEntryName("envEntry");
        other.setScopeStr("differentScope");
        assertFalse(baseModel.equals(other), "Objects with different 'scopeStr' values must not be equal");
    }

    @Test
    void equals_allFieldsNull_returnsTrue() {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();
        // No setters called – all fields remain null
        assertTrue(a.equals(b), "Both objects have all fields null and should be equal");
    }

    @Test
    void equals_oneFieldNull_otherNotNull_returnsFalse() {
        // all null
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();
        // only 'as' is non‑null in b
        b.setAs("asValue");
        assertFalse(a.equals(b), "Objects differ because one has a null field while the other does not");
        assertFalse(b.equals(a), "Symmetric check for the previous case");
    }

    @Test
    void equals_dummyModelDifferentClass_returnsFalse() {
        // DummyModel extends Model but is not the same concrete class as InsertFromJNDIModel.
        // After super.equals (which returns true because both are Model), the class check fails.
        DummyModel dummy = new DummyModel();
        assertFalse(baseModel.equals(dummy), "Objects of a different concrete subclass of Model must not be equal.");
    }
}
