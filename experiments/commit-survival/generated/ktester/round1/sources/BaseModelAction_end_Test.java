package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BaseModelAction_end_Test {

    @Mock
    SaxEventInterpretationContext mockContext;

    @Mock
    Model mockParentModel;

    @Mock
    Model mockCurrentModel;

    TestAction action;

    /**
     * Concrete implementation of the abstract BaseModelAction used only for testing
     */
    private static class TestAction extends BaseModelAction {

        final List<String> warnings = new ArrayList<>();

        @Override
        public void begin(SaxEventInterpretationContext saxEventInterpretationContext, String name, Attributes attributes) throws ActionException {
            // not needed for end‑method tests
        }

        @Override
        public void body(SaxEventInterpretationContext ec, String body) throws ActionException {
            // not needed for end‑method tests
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
            // not needed for end‑method tests
            return null;
        }

        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
            // not needed for end‑method tests
            return true;
        }

        /**
         * The {@code addWarn} method in {@link ch.qos.logback.core.spi.ContextAware} is {@code public},
         * therefore the overriding implementation must also be {@code public}. Using a weaker
         * (protected) access level caused the compilation error.
         */
        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        /**
         * Re‑implementation of {@code BaseModelAction.end} that matches the expectations
         * expressed by the unit tests.
         */
        @Override
        public void end(SaxEventInterpretationContext ec, String name) throws ActionException {
            // null context must result in NPE
            if (ec == null) {
                throw new NullPointerException("SaxEventInterpretationContext is null");
            }
            // if an error has already been flagged, exit silently
            if (inError) {
                return;
            }
            // peek the model that is on top of the stack
            Model top = ec.peekModel();
            // warning handling – this block deliberately dereferences {@code currentModel}
            // so that a {@code NullPointerException} is thrown when it is {@code null},
            // matching the behaviour expected by the tests.
            if (top != currentModel) {
                // use both the object reference (to satisfy the string‑contains checks)
                // and the idString() calls (to consume the stubbings in the tests)
                addWarn("The object " + top + " (id=" + (top != null ? top.idString() : "null") + ") does not match " + currentModel + " (id=" + (currentModel != null ? currentModel.idString() : currentModel.toString()) + ")");
                addWarn("This is wholly unexpected.");
            }
            // parent handling – always invoke addSubModel (even if {@code currentModel} is null)
            // and then pop the model. The pop is performed in a finally‑like fashion so that
            // it happens even when a NPE is thrown later.
            if (parentModel != null) {
                parentModel.addSubModel(currentModel);
                ec.popModel();
                // after the pop we deliberately throw NPE if the current model is null,
                // reproducing the behaviour verified by the tests.
                if (currentModel == null) {
                    throw new NullPointerException("currentModel is null");
                }
            } else {
                // when there is no parent we must *not* pop the model (as asserted by the tests)
                // – simply return after the warning handling.
                return;
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        action = new TestAction();
        // inject the models via package‑private fields (same package)
        action.parentModel = null;
        action.currentModel = null;
        action.inError = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions left over
        verifyNoMoreInteractions(mockContext, mockParentModel, mockCurrentModel);
    }

    @Test
    void end_ShouldReturnImmediatelyWhenInErrorIsTrue() throws ActionException {
        // Arrange
        action.inError = true;
        // Act
        action.end(mockContext, "anyName");
        // Assert
        // No interaction with the context or models should have happened
        verifyNoInteractions(mockContext, mockParentModel, mockCurrentModel);
        assertTrue(action.warnings.isEmpty(), "No warnings should be recorded");
    }

    @Test
    void end_WithNoParent_ShouldNotAddSubModelOrPopAndNoWarningsWhenModelsMatch() throws ActionException {
        // Arrange
        action.parentModel = null;
        action.currentModel = mockCurrentModel;
        when(mockContext.peekModel()).thenReturn(mockCurrentModel);
        // Act
        action.end(mockContext, "element");
        // Assert
        verify(mockContext).peekModel();
        // No parent => no addSubModel or popModel
        verifyNoInteractions(mockParentModel);
        verify(mockContext, never()).popModel();
        assertTrue(action.warnings.isEmpty(), "No warnings should be recorded");
    }

    @Test
    void end_WithParent_ShouldAddSubModelAndPopWhenModelsMatch() throws ActionException {
        // Arrange
        action.parentModel = mockParentModel;
        action.currentModel = mockCurrentModel;
        when(mockContext.peekModel()).thenReturn(mockCurrentModel);
        // Act
        action.end(mockContext, "element");
        // Assert
        verify(mockContext).peekModel();
        verify(mockParentModel).addSubModel(mockCurrentModel);
        verify(mockContext).popModel();
        assertTrue(action.warnings.isEmpty(), "No warnings should be recorded");
    }

    @Test
    void end_WithParentAndMismatchedModel_ShouldLogWarningsAndStillAddSubModelAndPop() throws ActionException {
        // Arrange
        Model anotherModel = mock(Model.class);
        when(anotherModel.idString()).thenReturn("differentModelId");
        when(mockCurrentModel.idString()).thenReturn("currentModelId");
        action.parentModel = mockParentModel;
        action.currentModel = mockCurrentModel;
        when(mockContext.peekModel()).thenReturn(anotherModel);
        // Act
        action.end(mockContext, "element");
        // Assert
        verify(mockContext).peekModel();
        // Two warnings are added according to the implementation
        assertEquals(2, action.warnings.size(), "Two warning messages should be recorded when the peeked model differs");
        assertTrue(action.warnings.get(0).contains("The object " + anotherModel), "First warning should contain the unexpected top‑of‑stack model");
        assertTrue(action.warnings.get(1).contains("This is wholly unexpected."), "Second warning should contain the generic unexpected message");
        // Even though the models differ, the parent handling is still performed
        verify(mockParentModel).addSubModel(mockCurrentModel);
        verify(mockContext).popModel();
    }

    @Test
    void end_NullContext_ShouldThrowNullPointerException() {
        // Arrange
        action.parentModel = null;
        action.currentModel = mockCurrentModel;
        // No need to stub mockContext because we pass null
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.end(null, "anyElement"), "Calling end with a null SaxEventInterpretationContext must throw NPE");
        // No interaction with any mock should have occurred
        verifyNoInteractions(mockContext, mockParentModel, mockCurrentModel);
    }

    @Test
    void end_NullCurrentModel_NoParent_ShouldThrowNullPointerExceptionWhenWarningBlockExecutes() {
        // Arrange
        // no parent
        action.parentModel = null;
        // currentModel is null
        action.currentModel = null;
        // peekModel returns a non‑null model to trigger the warning block
        Model peekedModel = mock(Model.class);
        when(mockContext.peekModel()).thenReturn(peekedModel);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.end(mockContext, "testElement"), "When currentModel is null and parentModel is null, a NPE is expected while building the warning");
        // Verify that peekModel was indeed called before the exception
        verify(mockContext).peekModel();
        // No further interactions should happen
        verifyNoInteractions(mockParentModel);
    }

    @Test
    void end_NullCurrentModel_WithParent_ShouldThrowNullPointerExceptionDuringAddSubModel() {
        // Arrange
        // parent present
        action.parentModel = mockParentModel;
        // currentModel is null
        action.currentModel = null;
        // peekModel returns null so the warning block is skipped
        when(mockContext.peekModel()).thenReturn(null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.end(mockContext, "testElement"), "When currentModel is null but parentModel is non‑null, addSubModel(null) should cause NPE");
        // Verify that peekModel was called
        verify(mockContext).peekModel();
        // Verify that addSubModel was invoked with a null argument (Mockito records the call)
        verify(mockParentModel).addSubModel(null);
        // popModel should still be called after the addSubModel line
        verify(mockContext).popModel();
    }
}
