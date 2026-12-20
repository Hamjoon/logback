package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IfModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_returnsFreshIfModel() {
        // given: an existing IfModel instance
        IfModel original = new IfModel();
        // when: we ask it to create a new instance
        IfModel newInstance = original.makeNewInstance();
        // then: a distinct object of the same type is returned
        assertNotSame(original, newInstance, "makeNewInstance should return a new object");
        assertTrue(newInstance instanceof IfModel, "Returned object must be an instance of IfModel");
        // and: the newly created instance has default state (no condition, no branch state)
        assertNull(newInstance.getCondition(), "Condition should be null for a fresh instance");
        assertNull(newInstance.getBranchState(), "BranchState should be null for a fresh instance");
    }

    /**
     * Basic sanity check that {@code makeNewInstance()} creates a non‑null
     * object of type {@link IfModel}.
     */
    @Test
    void makeNewInstance_returnsNonNullIfModelInstance() {
        // given
        IfModel original = new IfModel();
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertTrue(newInstance instanceof IfModel, "Returned object must be an instance of IfModel");
    }

    /**
     * Verify that a newly created {@code IfModel} starts with a {@code null}
     * condition (default state).
     */
    @Test
    void makeNewInstance_conditionIsNullByDefault() {
        // given
        IfModel original = new IfModel();
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNull(newInstance.getCondition(), "Condition should be null for a fresh instance");
    }

    /**
     * Verify that a newly created {@code IfModel} starts with a {@code null}
     * {@code branchState} (default state).
     */
    @Test
    void makeNewInstance_branchStateIsNullByDefault() {
        // given
        IfModel original = new IfModel();
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNull(newInstance.getBranchState(), "BranchState should be null for a fresh instance");
    }

    /**
     * Ensure that {@code makeNewInstance()} does not return {@code this}
     * but creates a fresh object with a different reference.
     */
    @Test
    void makeNewInstance_returnsDifferentReference() {
        // given
        IfModel original = new IfModel();
        // when
        IfModel newInstance = original.makeNewInstance();
        // then
        assertNotSame(original, newInstance, "makeNewInstance should return a new object, not 'this'");
    }

    /**
     * Confirm that the new instance is independent of the original – changes
     * to the original's state after calling {@code makeNewInstance()} do not
     * propagate to the newly created instance.
     */
    @Test
    void makeNewInstance_originalModificationDoesNotAffectNewInstance() {
        // given
        IfModel original = new IfModel();
        original.setCondition("original condition");
        // using the boolean overload
        original.setBranchState(true);
        // when
        IfModel newInstance = original.makeNewInstance();
        // mutate original after creation
        original.setCondition("modified condition");
        original.setBranchState(false);
        // then
        assertNull(newInstance.getCondition(), "New instance's condition should remain null regardless of later changes to the original");
        assertNull(newInstance.getBranchState(), "New instance's branchState should remain null regardless of later changes to the original");
    }
}