package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IfModel_makeNewInstance_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private IfModel subject;

    @BeforeEach
    void setupBeforeEach() {
        // Create a "seed" object whose makeNewInstance() we will invoke.
        subject = new IfModel();
        // Optionally set fields to non‑default values to ensure the new instance does not
        // inherit them.
        subject.setCondition("someCondition");
        subject.setBranchState(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required but keeps the pattern consistent.
        subject = null;
    }

    @Test
    void makeNewInstance_returnsFreshIfModelWithDefaultState() {
        // GIVEN – a populated IfModel instance (handled in @BeforeEach)
        // WHEN
        IfModel newInstance = subject.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(subject, newInstance, "Returned instance must be a different object");
        assertTrue(newInstance instanceof IfModel, "Returned instance must be of type IfModel");
        // The new instance should have its fields reset to defaults.
        assertNull(newInstance.getCondition(), "Condition of a newly created IfModel should be null");
        assertNull(newInstance.getBranchState(), "BranchState of a newly created IfModel should be null");
    }

    /**
     * Verify that {@code makeNewInstance()} returns a distinct object (not {@code this}).
     */
    @Test
    void makeNewInstance_returnsDistinctObject() {
        // WHEN
        IfModel newInstance = subject.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "makeNewInstance should never return null");
        assertNotSame(subject, newInstance, "Returned instance must be a different object than the source");
    }

    /**
     * Verify that the concrete class of the returned object is exactly {@code IfModel}.
     */
    @Test
    void makeNewInstance_returnsExactIfModelClass() {
        // WHEN
        IfModel newInstance = subject.makeNewInstance();
        // THEN
        assertEquals(IfModel.class, newInstance.getClass(), "Returned instance must be of the exact type IfModel");
    }

    /**
     * Verify that a freshly created {@code IfModel} has its mutable fields reset to defaults.
     */
    @Test
    void makeNewInstance_hasDefaultState() {
        // WHEN
        IfModel newInstance = subject.makeNewInstance();
        // THEN
        assertNull(newInstance.getCondition(), "Condition of a newly created IfModel should be null");
        assertNull(newInstance.getBranchState(), "BranchState of a newly created IfModel should be null");
    }

    /**
     * Ensure that setting a non‑null condition on the original instance does not affect the
     * newly created instance.
     */
    @Test
    void makeNewInstance_conditionIndependence() {
        // GIVEN – original condition already set in @BeforeEach (someCondition)
        // WHEN
        IfModel newInstance = subject.makeNewInstance();
        // THEN
        assertNull(newInstance.getCondition(), "New instance must have a null condition even though the source has a non‑null value");
    }

    /**
     * Ensure that changing the branch state on the original instance does not propagate to the
     * newly created instance.
     */
    @Test
    void makeNewInstance_branchStateIndependence() {
        // GIVEN – original branchState already set to true in @BeforeEach
        // WHEN
        IfModel newInstance = subject.makeNewInstance();
        // THEN
        assertNull(newInstance.getBranchState(), "New instance must have a null branchState even though the source's branchState is true");
    }
}