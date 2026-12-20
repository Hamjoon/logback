package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_end_Test {

    @Mock
    SaxEventInterpretationContext mockContext;

    @Mock
    Model mockParentModel;

    @Mock
    Model mockCurrentModel;

    @Mock
    Model mockDifferentModel;

    TestModelAction action;

    /**
     * Concrete implementation of the abstract BaseModelAction used only for testing.
     */
    private static class TestModelAction extends BaseModelAction {

        // capture warnings emitted via the protected addWarn method
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void begin(SaxEventInterpretationContext saxEventInterpretationContext, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for the test
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            // no‑op for the test
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, org.xml.sax.Attributes attributes) {
            // not needed for the end() tests
            return null;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) {
            // always true for the test
            return true;
        }

        @Override
        public void addWarn(String msg) {
            // make the method public to match the visibility in ContextAware
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestModelAction();
        // By default the action is not in error and has no parent/current model.
        action.inError = false;
        action.parentModel = null;
        action.currentModel = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        reset(mockContext, mockParentModel, mockCurrentModel, mockDifferentModel);
    }

    @Test
    void end_WhenInError_ShouldReturnImmediately() throws ActionException {
        // Arrange
        action.inError = true;
        action.parentModel = mockParentModel;
        action.currentModel = mockCurrentModel;
        // Act
        action.end(mockContext, "anyName");
        // Assert
        // No interaction with context or parent model should happen.
        verifyNoInteractions(mockContext, mockParentModel, mockCurrentModel);
        assertTrue(action.getWarnings().isEmpty(), "No warnings should be emitted when inError is true");
    }

    @Test
    void end_WithParentModel_ShouldAddSubModelAndPop() throws ActionException {
        // Arrange
        action.inError = false;
        action.parentModel = mockParentModel;
        action.currentModel = mockCurrentModel;
        when(mockContext.peekModel()).thenReturn(mockCurrentModel);
        // Act
        action.end(mockContext, "testElement");
        // Assert
        verify(mockParentModel, times(1)).addSubModel(mockCurrentModel);
        verify(mockContext, times(1)).popModel();
        assertTrue(action.getWarnings().isEmpty(), "No warnings should be emitted when peeked model matches currentModel");
    }

    @Test
    void end_WhenPeekedModelDiffers_ShouldLogWarningsAndStillProcessParent() throws ActionException {
        // Arrange
        action.inError = false;
        action.parentModel = mockParentModel;
        action.currentModel = mockCurrentModel;
        when(mockContext.peekModel()).thenReturn(mockDifferentModel);
        when(mockCurrentModel.idString()).thenReturn("current-id");
        // Act
        action.end(mockContext, "testElement");
        // Assert
        // Two warnings are expected according to the implementation.
        List<String> warnings = action.getWarnings();
        assertEquals(2, warnings.size(), "Exactly two warnings should be logged when models differ");
        // Verify that the warning messages contain the expected fragments.
        assertTrue(warnings.get(0).contains("The object") && warnings.get(0).contains("differs from the model [current-id]"), "First warning should mention the mismatched model");
        assertTrue(warnings.get(1).contains("This is wholly unexpected."), "Second warning should contain the unexpected message");
        // Even when the models differ, the parent handling should still occur.
        verify(mockParentModel, times(1)).addSubModel(mockCurrentModel);
        verify(mockContext, times(1)).popModel();
    }

    @Test
    void end_NoParent_SameModel_NoWarningsAndNoStackManipulation() throws ActionException {
        // Arrange: no parentModel, currentModel matches the model on the stack.
        action.inError = false;
        action.parentModel = null;
        action.currentModel = mockCurrentModel;
        when(mockContext.peekModel()).thenReturn(mockCurrentModel);
        // Act
        action.end(mockContext, "element");
        // Assert
        // No warnings should be emitted.
        assertTrue(action.getWarnings().isEmpty(), "No warnings should be emitted when there is no parent and models match");
        // No interaction with parent (there is none) and no pop should happen.
        verify(mockContext, never()).popModel();
        verifyNoInteractions(mockParentModel);
    }

    @Test
    void end_NoParent_DifferentModel_WarnsButDoesNotModifyParentOrStack() throws ActionException {
        // Arrange: no parentModel, peeked model differs from currentModel.
        action.inError = false;
        action.parentModel = null;
        action.currentModel = mockCurrentModel;
        when(mockContext.peekModel()).thenReturn(mockDifferentModel);
        when(mockCurrentModel.idString()).thenReturn("current-id");
        // Act
        action.end(mockContext, "element");
        // Assert
        // Two warnings should be logged.
        List<String> warnings = action.getWarnings();
        assertEquals(2, warnings.size(), "Two warnings should be logged when models differ and there is no parent");
        assertTrue(warnings.get(0).contains("The object") && warnings.get(0).contains("differs from the model [current-id]"), "First warning should mention the mismatched model");
        assertTrue(warnings.get(1).contains("This is wholly unexpected."), "Second warning should contain the unexpected message");
        // No parent handling and no popModel invocation.
        verify(mockContext, never()).popModel();
        verifyNoInteractions(mockParentModel);
    }
}
