package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_handle_Test {

    private PropertyModelHandler handler;

    private Context mockContext;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – the real implementation is not needed for the test
        mockContext = mock(Context.class);
        // Instantiate the class under test with the mocked Context
        handler = new PropertyModelHandler(mockContext);
        // Build a ModelInterpretationContext that uses the same mocked Context
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void handle_delegatesToPropertyModelHandlerHelper() {
        // Arrange
        PropertyModel mockPropertyModel = mock(PropertyModel.class);
        // Capture the construction of PropertyModelHandlerHelper inside the method under test
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class, (mock, context) -> {
            // No stubbing needed; we only want to verify interactions
        })) {
            // Act
            handler.handle(mic, mockPropertyModel);
            // Assert
            // Exactly one helper should have been created
            assertEquals(1, mockedHelper.constructed().size(), "PropertyModelHandlerHelper should be instantiated once");
            PropertyModelHandlerHelper helperInstance = mockedHelper.constructed().get(0);
            // Verify that the helper received the correct Context
            verify(helperInstance).setContext(mockContext);
            // Verify that the helper processes the property model with the supplied MIC
            verify(helperInstance).handlePropertyModel(mic, mockPropertyModel);
            // Ensure no other unexpected interactions occurred
            verifyNoMoreInteractions(helperInstance);
        }
    }

    /* --------------------------------------------------------------
     *  Null ModelInterpretationContext
     * -------------------------------------------------------------- */
    @Test
    void handle_nullMic_delegatesWithNullMic() {
        PropertyModel mockPropertyModel = mock(PropertyModel.class);
        ModelInterpretationContext nullMic = null;
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class)) {
            handler.handle(nullMic, mockPropertyModel);
            PropertyModelHandlerHelper helperInstance = mockedHelper.constructed().get(0);
            verify(helperInstance).setContext(mockContext);
            verify(helperInstance).handlePropertyModel(nullMic, mockPropertyModel);
        }
    }

    /* --------------------------------------------------------------
     *  Null PropertyModel
     * -------------------------------------------------------------- */
    @Test
    void handle_nullPropertyModel_delegatesWithNullModel() {
        PropertyModel nullPropertyModel = null;
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class)) {
            handler.handle(mic, nullPropertyModel);
            PropertyModelHandlerHelper helperInstance = mockedHelper.constructed().get(0);
            verify(helperInstance).setContext(mockContext);
            verify(helperInstance).handlePropertyModel(mic, nullPropertyModel);
        }
    }

    /* --------------------------------------------------------------
     *  Both mic and model are null
     * -------------------------------------------------------------- */
    @Test
    void handle_bothNull_delegatesWithNulls() {
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class)) {
            handler.handle(null, null);
            PropertyModelHandlerHelper helperInstance = mockedHelper.constructed().get(0);
            verify(helperInstance).setContext(mockContext);
            verify(helperInstance).handlePropertyModel(null, null);
        }
    }

    /* --------------------------------------------------------------
     *  Incompatible model type – expect ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void handle_incompatibleModel_throwsClassCastException() {
        // A generic Model that is NOT a PropertyModel
        Model genericModel = mock(Model.class);
        assertThrows(ClassCastException.class, () -> handler.handle(mic, genericModel), "Casting a non‑PropertyModel should result in ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Handler's context field is null
     * -------------------------------------------------------------- */
    @Test
    void handle_handlerContextNull_helperReceivesNullContext() {
        // Create a handler with a null Context
        handler = new PropertyModelHandler(null);
        PropertyModel mockPropertyModel = mock(PropertyModel.class);
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class)) {
            handler.handle(mic, mockPropertyModel);
            PropertyModelHandlerHelper helperInstance = mockedHelper.constructed().get(0);
            // The helper should be called with a null context
            verify(helperInstance).setContext(null);
            verify(helperInstance).handlePropertyModel(mic, mockPropertyModel);
        }
    }

    /* --------------------------------------------------------------
     *  Helper.handlePropertyModel throws RuntimeException – propagation
     * -------------------------------------------------------------- */
    @Test
    void handle_helperHandleThrowsRuntimeException_propagates() {
        PropertyModel mockPropertyModel = mock(PropertyModel.class);
        RuntimeException runtimeEx = new RuntimeException("helper failure");
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class, (mock, ctx) -> {
            // Stub handlePropertyModel to throw
            doThrow(runtimeEx).when(mock).handlePropertyModel(any(), any());
        })) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.handle(mic, mockPropertyModel), "Exception from helper.handlePropertyModel should propagate");
            assertSame(runtimeEx, thrown, "Propagated exception must be the original one");
        }
    }

    /* --------------------------------------------------------------
     *  Helper.setContext throws IllegalArgumentException – propagation
     * -------------------------------------------------------------- */
    @Test
    void handle_helperSetContextThrowsIllegalArgumentException_propagates() {
        PropertyModel mockPropertyModel = mock(PropertyModel.class);
        IllegalArgumentException illegalEx = new IllegalArgumentException("bad context");
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class, (mock, ctx) -> {
            // Stub setContext to throw
            doThrow(illegalEx).when(mock).setContext(any());
        })) {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, mockPropertyModel), "Exception from helper.setContext should propagate");
            assertSame(illegalEx, thrown, "Propagated exception must be the original one");
        }
    }

    /* --------------------------------------------------------------
     *  Helper constructor throws RuntimeException – propagation
     * -------------------------------------------------------------- */
    @Test
    void handle_helperConstructorThrowsRuntimeException_propagates() {
        RuntimeException ctorEx = new RuntimeException("construction failure");
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class, (mock, ctx) -> {
            // Simulate constructor failure by throwing from initializer
            throw ctorEx;
        })) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> handler.handle(mic, mock(PropertyModel.class)), "Exception from helper constructor should propagate");
            assertSame(ctorEx, thrown, "Propagated exception must be the original one");
        }
    }

    /* --------------------------------------------------------------
     *  Helper.handlePropertyModel throws NullPointerException when mic is null
     * -------------------------------------------------------------- */
    @Test
    void handle_helperHandleThrowsNullPointerException_propagates() {
        PropertyModel mockPropertyModel = mock(PropertyModel.class);
        NullPointerException npe = new NullPointerException("mic is null");
        try (MockedConstruction<PropertyModelHandlerHelper> mockedHelper = mockConstruction(PropertyModelHandlerHelper.class, (mock, ctx) -> {
            // Throw NPE only when mic argument is null
            doAnswer(invocation -> {
                Object argMic = invocation.getArgument(0);
                if (argMic == null) {
                    throw npe;
                }
                return null;
            }).when(mock).handlePropertyModel(any(), any());
        })) {
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> handler.handle(null, mockPropertyModel), "NullPointerException from helper.handlePropertyModel should propagate");
            assertSame(npe, thrown, "Propagated exception must be the original one");
        }
    }
}
