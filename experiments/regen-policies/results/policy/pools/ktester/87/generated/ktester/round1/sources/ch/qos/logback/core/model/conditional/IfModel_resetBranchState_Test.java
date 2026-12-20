package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IfModel_resetBranchState_Test {

    private IfModel ifModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        ifModel = new IfModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (optional)
        ifModel = null;
    }

    @Test
    @DisplayName("resetBranchState() should set branchState to null")
    void shouldResetBranchStateToNull() {
        // given: a non‑null BranchState attached to the model
        BranchState mockState = mock(BranchState.class);
        ifModel.setBranchState(mockState);
        assertNotNull(ifModel.getBranchState(), "Precondition: branchState must be non‑null");
        // when: resetBranchState() is invoked
        ifModel.resetBranchState();
        // then: the branchState is cleared (null)
        assertNull(ifModel.getBranchState(), "branchState should be null after reset");
    }

    @Test
    @DisplayName("resetBranchState() on a model with null branchState should remain null")
    void resetWhenAlreadyNull() {
        // given: branchState is already null
        assertNull(ifModel.getBranchState(), "Precondition: branchState should start as null");
        // when: resetBranchState() is called
        ifModel.resetBranchState();
        // then: branchState stays null and no exception is thrown
        assertNull(ifModel.getBranchState(), "branchState should still be null");
    }

    @Test
    @DisplayName("resetBranchState does not affect the condition field")
    void resetDoesNotTouchCondition() {
        // given: a non‑null condition
        String condition = "someCondition";
        ifModel.setCondition(condition);
        assertEquals(condition, ifModel.getCondition(), "Precondition: condition must be set");
        // when: resetBranchState() is invoked
        ifModel.resetBranchState();
        // then: condition remains unchanged
        assertEquals(condition, ifModel.getCondition(), "Condition should stay unchanged after resetting branchState");
    }

    @Test
    @DisplayName("resetBranchState does not alter condition when it is null")
    void resetDoesNotChangeNullCondition() {
        // given: condition is null (default)
        assertNull(ifModel.getCondition(), "Precondition: condition should be null");
        // when
        ifModel.resetBranchState();
        // then
        assertNull(ifModel.getCondition(), "Condition should remain null after reset");
    }

    @ParameterizedTest(name = "resetBranchState after setBranchState(boolean={0})")
    @ValueSource(booleans = { true, false })
    @DisplayName("resetBranchState after boolean proxy overload")
    void resetAfterBooleanProxy(boolean proxy) {
        // given: branch state set via boolean overload
        ifModel.setBranchState(proxy);
        // The actual BranchState implementation is internal; we only need to ensure it is non‑null
        assertNotNull(ifModel.getBranchState(), "Precondition: branchState should be non‑null after setBranchState(boolean)");
        // when
        ifModel.resetBranchState();
        // then
        assertNull(ifModel.getBranchState(), "branchState must be null after reset regardless of previous boolean value");
    }

    @Test
    @DisplayName("resetBranchState is idempotent (multiple calls)")
    void resetIsIdempotent() {
        // given: freshly created model (branchState == null)
        assertNull(ifModel.getBranchState());
        // when: call reset twice
        ifModel.resetBranchState();
        ifModel.resetBranchState();
        // then: still null and no exception
        assertNull(ifModel.getBranchState(), "branchState should stay null after multiple resets");
    }

    @Test
    @DisplayName("resetBranchState allows re‑setting branch state afterwards")
    void resetAllowsReSettingBranchState() {
        // given: an initial BranchState
        BranchState firstState = mock(BranchState.class);
        ifModel.setBranchState(firstState);
        assertEquals(firstState, ifModel.getBranchState());
        // when: reset
        ifModel.resetBranchState();
        assertNull(ifModel.getBranchState(), "branchState should be cleared after reset");
        // and: set a new BranchState
        BranchState secondState = mock(BranchState.class);
        ifModel.setBranchState(secondState);
        // then: the new state is stored
        assertEquals(secondState, ifModel.getBranchState(), "After reset, a newly set BranchState must be returned by getBranchState()");
    }

    @Test
    @DisplayName("resetBranchState does not alter inherited Model fields")
    void resetDoesNotTouchInheritedFields() throws Exception {
        // The concrete superclass (Model) is not shown. We capture all declared fields of the
        // superclass before the reset, then compare their values after the reset.
        // Fields that are static or synthetic are ignored.
        // Populate a few plausible inherited fields via reflection (if they exist)
        // Model
        Class<?> superClass = IfModel.class.getSuperclass();
        Map<String, Object> beforeValues = new HashMap<>();
        for (Field f : superClass.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            // Assign a dummy value if the field is null to ensure we have something to compare.
            Object current = f.get(ifModel);
            if (current == null) {
                // simple heuristic: set a dummy string for String fields, zero for primitives
                if (f.getType().equals(String.class)) {
                    f.set(ifModel, "dummy");
                } else if (f.getType().isPrimitive()) {
                    // primitives already have a default value (0, false, etc.)
                } else {
                    // for other reference types, set a mock if possible
                    Object mock = mock(f.getType());
                    f.set(ifModel, mock);
                }
                current = f.get(ifModel);
            }
            beforeValues.put(f.getName(), current);
        }
        // when: invoke reset
        ifModel.resetBranchState();
        // then: all inherited fields retain their values
        for (Field f : superClass.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            Object after = f.get(ifModel);
            Object before = beforeValues.get(f.getName());
            assertEquals(before, after, "Inherited field '" + f.getName() + "' should remain unchanged after resetBranchState()");
        }
    }

    @Test
    @DisplayName("resetBranchState propagates NullPointerException if setBranchState(null) is rejected")
    void resetPropagatesNullPointerExceptionFromSetter() {
        // Create a spy so we can stub the protected/overloaded method
        IfModel spyModel = spy(new IfModel());
        // Stub the BranchState overload to throw NPE when called with null
        doThrow(new NullPointerException("branchState cannot be null")).when(spyModel).setBranchState((BranchState) isNull());
        // when / then: the exception should bubble up
        assertThrows(NullPointerException.class, spyModel::resetBranchState, "resetBranchState should propagate NullPointerException thrown by setBranchState(null)");
    }
}