package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncludeAction_begin_Test {

    // Class under test
    private IncludeAction action;

    // Mocks
    @Mock
    private SaxEventInterpretationContext mockContext;

    @Mock
    private Attributes mockAttributes;

    @Mock
    private Model mockParentModel;

    private static final String OPTIONAL_ATTR = "optional";

    private static final String TAG_NAME = "include";

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so we can stub the protected getLineNumber method
        action = spy(new IncludeAction());
        // Default stubbing for the optional attribute (can be overridden per test)
        when(mockAttributes.getValue(OPTIONAL_ATTR)).thenReturn(null);
        // By default, assume the model stack is empty
        when(mockContext.isModelStackEmpty()).thenReturn(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockContext, mockAttributes, mockParentModel);
    }

    @Test
    void begin_ShouldCreateIncludeModel_WithEmptyStack() throws ActionException {
        // Arrange
        int expectedLine = 123;
        doReturn(expectedLine).when(action).getLineNumber(mockContext);
        when(mockAttributes.getValue(OPTIONAL_ATTR)).thenReturn("true");
        // Act
        action.begin(mockContext, TAG_NAME, mockAttributes);
        // Assert
        IncludeModel includeModel = action.includeModel;
        assertNotNull(includeModel, "includeModel should be created");
        assertEquals("true", includeModel.getOptional(), "optional attribute should be stored");
        assertEquals(expectedLine, includeModel.getLineNumber(), "line number should be set");
        // parentModel should stay null because the stack was empty
        assertNull(action.parentModel, "parentModel must be null when stack is empty");
        // Verify that the model was pushed onto the context stack
        verify(mockContext, times(1)).pushModel(includeModel);
    }

    @Test
    void begin_ShouldCreateIncludeModel_AndSetParent_WhenStackNotEmpty() throws ActionException {
        // Arrange
        int expectedLine = 77;
        doReturn(expectedLine).when(action).getLineNumber(mockContext);
        when(mockAttributes.getValue(OPTIONAL_ATTR)).thenReturn("false");
        // Simulate a non‑empty model stack
        when(mockContext.isModelStackEmpty()).thenReturn(false);
        when(mockContext.peekModel()).thenReturn(mockParentModel);
        // Act
        action.begin(mockContext, TAG_NAME, mockAttributes);
        // Assert
        IncludeModel includeModel = action.includeModel;
        assertNotNull(includeModel, "includeModel should be created");
        assertEquals("false", includeModel.getOptional(), "optional attribute should be stored");
        assertEquals(expectedLine, includeModel.getLineNumber(), "line number should be set");
        // parentModel should be set to the peeked model
        assertSame(mockParentModel, action.parentModel, "parentModel should be the model from the stack");
        // Verify pushModel was called with the newly created IncludeModel
        verify(mockContext, times(1)).pushModel(includeModel);
    }

    @Test
    void begin_NullAttributes_ShouldThrowNullPointerException() {
        // Arrange
        Attributes nullAttributes = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.begin(mockContext, TAG_NAME, nullAttributes), "Calling begin with null Attributes must throw NullPointerException");
    }

    @Test
    void begin_NullContext_ShouldThrowNullPointerException() {
        // Arrange
        SaxEventInterpretationContext nullContext = null;
        when(mockAttributes.getValue(OPTIONAL_ATTR)).thenReturn("false");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> action.begin(nullContext, TAG_NAME, mockAttributes), "Calling begin with null SaxEventInterpretationContext must throw NullPointerException");
    }

    @Test
    void begin_FillInAttributesThrowsActionException_ShouldPropagate() throws Exception {
        // Arrange
        // The real implementation of fillInIncludeModelAttributes throws an ActionException
        // when a required attribute (e.g., "file") is missing. We simulate that by
        // providing an Attributes mock that returns null for the required "file" attribute.
        when(mockAttributes.getValue(OPTIONAL_ATTR)).thenReturn("true");
        // required attribute missing
        when(mockAttributes.getValue("file")).thenReturn(null);
        // Act & Assert
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(mockContext, TAG_NAME, mockAttributes), "ActionException from fillInIncludeModelAttributes must be propagated");
        // The exact message depends on the implementation; we only verify that an exception was thrown.
        // Ensure that no model was pushed onto the context
        verify(mockContext, never()).pushModel(any());
    }

    @Test
    void begin_GetLineNumberThrowsActionException_ShouldPropagate() throws Exception {
        // Arrange
        doThrow(new ActionException("line number unavailable")).when(action).getLineNumber(mockContext);
        when(mockAttributes.getValue(OPTIONAL_ATTR)).thenReturn(null);
        // Act & Assert
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(mockContext, TAG_NAME, mockAttributes), "ActionException from getLineNumber must be propagated");
        assertEquals("line number unavailable", thrown.getMessage());
        // No push should have happened
        verify(mockContext, never()).pushModel(any());
    }

    @Test
    void begin_PushModelThrowsActionException_ShouldPropagate() throws Exception {
        // Arrange
        int line = 55;
        doReturn(line).when(action).getLineNumber(mockContext);
        when(mockAttributes.getValue(OPTIONAL_ATTR)).thenReturn("false");
        doThrow(new ActionException("cannot push model")).when(mockContext).pushModel(any(Model.class));
        // Act & Assert
        ActionException thrown = assertThrows(ActionException.class, () -> action.begin(mockContext, TAG_NAME, mockAttributes), "ActionException from pushModel must be propagated");
        assertEquals("cannot push model", thrown.getMessage());
        // Verify that an IncludeModel was indeed created before the failure
        assertNotNull(action.includeModel, "includeModel should have been created before pushModel failed");
    }
}
