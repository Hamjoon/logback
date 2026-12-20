package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IncludeAction_end_Test {

    @Mock
    SaxEventInterpretationContext seic;

    @Mock
    Model parentModel;

    @Mock
    IncludeModel includeModel;

    @Mock
    Model otherModel;

    // will be a spy to verify protected addWarn calls
    IncludeAction action;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy it so we can verify protected addWarn()
        action = spy(new IncludeAction());
        // inject package‑private fields (test class is in the same package)
        action.parentModel = null;
        action.includeModel = null;
        action.inError = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test
        reset(seic, parentModel, includeModel, otherModel);
    }

    @Test
    void endReturnsEarlyWhenInErrorIsTrue() throws ActionException {
        // Arrange
        action.inError = true;
        // Act
        action.end(seic, "anyName");
        // Assert: no interaction with context or models, no warnings
        verifyNoInteractions(seic, parentModel, includeModel);
        verify(action, never()).addWarn(anyString());
    }

    @Test
    void endAddsSubModelAndPopsWhenParentPresentAndStackTopMatchesIncludeModel() throws ActionException {
        // Arrange
        action.parentModel = parentModel;
        action.includeModel = includeModel;
        when(seic.peekModel()).thenReturn(includeModel);
        // Act
        action.end(seic, "include");
        // Assert
        verify(parentModel, times(1)).addSubModel(includeModel);
        verify(seic, times(1)).popModel();
        // No warnings should be emitted
        verify(action, never()).addWarn(anyString());
    }

    @Test
    void endEmitsWarningsWhenStackTopDoesNotMatchIncludeModelButStillAddsAndPops() throws ActionException {
        // Arrange
        action.parentModel = parentModel;
        action.includeModel = includeModel;
        when(seic.peekModel()).thenReturn(otherModel);
        // Act
        action.end(seic, "include");
        // Assert: warnings are issued
        verify(action, times(2)).addWarn(anyString());
        // Still adds sub‑model and pops
        verify(parentModel, times(1)).addSubModel(includeModel);
        verify(seic, times(1)).popModel();
    }

    @Test
    void endDoesNothingWhenNoParentModelIsSet() throws ActionException {
        // Arrange
        // explicit for readability
        action.parentModel = null;
        action.includeModel = includeModel;
        when(seic.peekModel()).thenReturn(includeModel);
        // Act
        action.end(seic, "include");
        // Assert: no addSubModel or popModel calls
        verify(parentModel, never()).addSubModel(any());
        verify(seic, never()).popModel();
        // No warnings because stack top matches
        verify(action, never()).addWarn(anyString());
    }

    /**
     * Verify that a warning is emitted when the model on the stack does NOT
     * match {@code includeModel} and there is NO parent model. The method
     * should still emit the two warnings but must NOT attempt to add a
     * sub‑model or pop the stack.
     */
    @Test
    void endEmitsWarningsWhenMismatchAndNoParent() throws ActionException {
        // Arrange
        // no parent
        action.parentModel = null;
        action.includeModel = includeModel;
        // mismatching top
        when(seic.peekModel()).thenReturn(otherModel);
        // Act
        action.end(seic, "include");
        // Assert
        verify(action, times(2)).addWarn(anyString());
        verify(parentModel, never()).addSubModel(any());
        verify(seic, never()).popModel();
    }

    /**
     * Passing a {@code null} {@link SaxEventInterpretationContext} should
     * result in a {@link NullPointerException} because the method dereferences
     * the argument immediately (via {@code seic.peekModel()}).
     */
    @Test
    void endThrowsNPEWhenContextIsNull() {
        // Arrange
        action.parentModel = null;
        action.includeModel = includeModel;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.end(null, "include"));
        // No warning should be logged
        verify(action, never()).addWarn(anyString());
    }

    /**
     * When {@code includeModel} is {@code null} the method attempts to build
     * a warning message that accesses {@code includeModel.idString()}, which
     * throws a {@link NullPointerException}. No other interactions should
     * occur.
     */
    @Test
    void endThrowsNPEWhenIncludeModelIsNullAndNoParent() {
        // Arrange
        // explicit
        action.parentModel = null;
        // the focal null
        action.includeModel = null;
        when(seic.peekModel()).thenReturn(otherModel);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.end(seic, "include"));
        // Verify that no warning was actually logged (exception occurs before addWarn)
        verify(action, never()).addWarn(anyString());
        // Verify that parent handling never occurs
        verify(parentModel, never()).addSubModel(any());
        verify(seic, never()).popModel();
    }

    /**
     * Same as the previous test but with a non‑null {@code parentModel}.
     * The NPE should still be thrown before any parent handling logic is
     * executed.
     */
    @Test
    void endThrowsNPEWhenIncludeModelIsNullAndParentPresent() {
        // Arrange
        // parent is set
        action.parentModel = parentModel;
        // includeModel is null
        action.includeModel = null;
        when(seic.peekModel()).thenReturn(otherModel);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.end(seic, "include"));
        // No warning call because the exception occurs while building the message
        verify(action, never()).addWarn(anyString());
        // Parent handling must not be performed
        verify(parentModel, never()).addSubModel(any());
        verify(seic, never()).popModel();
    }
}