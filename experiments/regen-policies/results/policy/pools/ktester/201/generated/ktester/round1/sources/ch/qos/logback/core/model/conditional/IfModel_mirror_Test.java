package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;

@ExtendWith(MockitoExtension.class)
class IfModel_mirror_Test {

    private IfModel source;

    private IfModel target;

    @Mock
    private BranchState // Mockito will create a mock instance
    mockedBranchState;

    /**
     * ------------------------------------------------------------
     *  Initialise a fresh pair of IfModel objects before each test.
     *  ------------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        source = new IfModel();
        target = new IfModel();
        // Populate the source with distinct values for the default test.
        source.setCondition("someCondition");
        source.setBranchState(mockedBranchState);
    }

    /**
     * ------------------------------------------------------------
     *  Clean up instance references after each test to aid GC.
     *  ------------------------------------------------------------
     */
    @AfterEach
    void teardownAfterEach() {
        source = null;
        target = null;
    }

    /**
     * ------------------------------------------------------------
     *  Verify that the mirror method copies both the condition and the
     *  branchState from the source model to the target model.
     *  ------------------------------------------------------------
     */
    @Test
    void mirror_copiesConditionAndBranchState() {
        // WHEN – invoke the method under test
        target.mirror(source);
        // THEN – the target must reflect the source's state
        assertEquals(source.getCondition(), target.getCondition(), "Condition should be copied from source to target");
        assertEquals(source.getBranchState(), target.getBranchState(), "BranchState should be copied from source to target");
    }

    /**
     * ------------------------------------------------------------
     *  Verify that calling mirror with a null argument results in a
     *  NullPointerException (the implementation casts the argument to
     *  IfModel, which will throw NPE for a null reference).
     *  ------------------------------------------------------------
     */
    @Test
    void mirror_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> target.mirror(null), "Mirroring a null source should throw NullPointerException");
    }

    /**
     * ------------------------------------------------------------
     *  Group: mirrorCopiesFields
     *  Verify that non‑null values are copied correctly when the source
     *  contains specific data (condition='env == prod', branchState=TRUE).
     *  ------------------------------------------------------------
     */
    @Test
    void mirrorCopiesFields_nonNullValues() {
        // Arrange – set up a source with concrete, non‑null values
        source.setCondition("env == prod");
        source.setBranchState(mockedBranchState);
        // Act
        target.mirror(source);
        // Assert
        assertEquals("env == prod", target.getCondition(), "Target condition should match the source condition");
        assertEquals(mockedBranchState, target.getBranchState(), "Target branchState should match the source branchState");
    }

    /**
     * ------------------------------------------------------------
     *  Group: mirrorHandlesNullFields
     *  Ensure that null values for both fields are propagated without
     *  throwing an exception.
     *  ------------------------------------------------------------
     */
    @Test
    void mirrorHandlesNullFields_nullValues() {
        // Arrange – explicitly set nulls on the source
        source.setCondition(null);
        source.setBranchState(null);
        // Act
        target.mirror(source);
        // Assert
        assertNull(target.getCondition(), "Condition should be null after mirroring");
        assertNull(target.getBranchState(), "BranchState should be null after mirroring");
    }

    /**
     * ------------------------------------------------------------
     *  Group: mirrorSelfCopy
     *  Mirroring an object onto itself must leave its fields unchanged
     *  and must not raise an exception.
     *  ------------------------------------------------------------
     */
    @Test
    void mirror_selfCopy_unchangedState() {
        // Arrange – give the target (which will also be the source) some values
        target.setCondition("selfCondition");
        target.setBranchState(mockedBranchState);
        // Act – mirror the object onto itself
        target.mirror(target);
        // Assert – values must stay the same
        assertEquals("selfCondition", target.getCondition(), "Condition should remain unchanged after self‑mirroring");
        assertEquals(mockedBranchState, target.getBranchState(), "BranchState should remain unchanged after self‑mirroring");
    }

    /**
     * ------------------------------------------------------------
     *  Group: mirrorInvalidTypeThrows
     *  Passing a Model that is not an IfModel should cause a
     *  ClassCastException when the method attempts to cast it.
     *  ------------------------------------------------------------
     */
    @Test
    void mirror_invalidModelType_throwsClassCastException() {
        // Arrange – create a mock of the generic Model type (not an IfModel)
        Model otherModel = mock(Model.class);
        // Act & Assert
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "Mirroring a non‑IfModel should throw ClassCastException");
    }
}
