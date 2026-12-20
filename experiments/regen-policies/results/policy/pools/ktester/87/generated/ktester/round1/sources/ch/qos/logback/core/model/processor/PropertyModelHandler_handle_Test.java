import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_handle_Test {

    // -----------------------------------------------------------------------
//     private PropertyModelHandler handler;

    private Context mockContext;

//     private ModelInterpretationContext mic;

    private PropertyModel mockPropertyModel;

    // Helper mock construction holder – will be closed after each test
//     private MockedConstruction<PropertyModelHandlerHelper> helperConstruction;

    class CustomPropertyModel extends PropertyModel {
    }

//     class CustomPropertyModel extends PropertyModel {
    }

    // Simple subclass used in a few tests
    @BeforeEach
    void setupBeforeEach() {
        // Mock the Context – the real implementation is not needed for the unit test
        mockContext = mock(Context.class);
        // Create the handler under test (normally injected with a Context)
//         handler = new PropertyModelHandler(mockContext);
        // Build a real ModelInterpretationContext using the mocked Context
//         mic = new ModelInterpretationContext(mockContext);
        // Mock the PropertyModel that will be passed to the handler
        mockPropertyModel = mock(PropertyModel.class);
        // By default we intercept the construction of PropertyModelHandlerHelper
        // so that we can verify the interactions performed on the helper instance.
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, context) -> {
            // No default stubbing – verification only.
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the mock construction to release resources and avoid cross‑test leakage
        if (helperConstruction != null) {
            helperConstruction.close();
        }
    }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_delegatesToHelper_andPassesCorrectArguments() {
//         // When
//         handler.handle(mic, mockPropertyModel);
//         // Then
//         assertEquals(1, helperConstruction.constructed().size(), "PropertyModelHandlerHelper should be instantiated exactly once");
//         PropertyModelHandlerHelper helperInstance = helperConstruction.constructed().get(0);
//         verify(helperInstance).setContext(mockContext);
//         verify(helperInstance).handlePropertyModel(mic, mockPropertyModel);
//     }

    // -----------------------------------------------------------------------
    @Test
    void handle_wrongModelType_throwsClassCastException() {
        // not a PropertyModel
        Model wrongModel = mock(Model.class);
        // The cast inside handle() should fail before any helper is created
        ClassCastException ex = assertThrows(ClassCastException.class, () -> handler.handle(mic, wrongModel));
        assertTrue(ex.getMessage().contains("PropertyModel"), "Exception message should indicate PropertyModel cast failure");
        // No helper should have been instantiated
        assertTrue(helperConstruction.constructed().isEmpty(), "Helper must not be created when model type is invalid");
    }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_nullModel_throwsNullPointerException() {
//         // The cast yields null; the subsequent call on the helper will NPE
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.handle(mic, null));
//         // Helper is still constructed (the code creates it before the NPE)
//         assertEquals(1, helperConstruction.constructed().size(), "Helper should be instantiated before the NPE occurs");
//         PropertyModelHandlerHelper helper = helperConstruction.constructed().get(0);
//         // The helper should have received the context, but never called handlePropertyModel
//         verify(helper).setContext(mockContext);
//         verify(helper, never()).handlePropertyModel(any(), any());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_nullMic_throwsNullPointerException() {
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.handle(null, mockPropertyModel));
//         // Helper is still created – the NPE occurs when the helper tries to use the null mic
//         assertEquals(1, helperConstruction.constructed().size(), "Helper should be instantiated before the NPE occurs");
//         PropertyModelHandlerHelper helper = helperConstruction.constructed().get(0);
//         verify(helper).setContext(mockContext);
//         // The call to handlePropertyModel should have been attempted and caused NPE,
//         // but Mockito cannot verify a call that threw NPE before returning.
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_nullHandlerContext_throwsNullPointerException() {
//         // Create a handler with a null context (bypassing the normal constructor)
//         PropertyModelHandler handlerWithNullContext = new PropertyModelHandler(null);
//         // The NPE should be thrown when the helper receives a null context
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> handlerWithNullContext.handle(mic, mockPropertyModel));
//         // Helper construction still happens; the failure is inside setContext()
//         assertEquals(1, helperConstruction.constructed().size(), "Helper should be instantiated before the NPE occurs");
//         PropertyModelHandlerHelper helper = helperConstruction.constructed().get(0);
//         // The helper receives a null context – this triggers the NPE inside the handler
//         verify(helper).setContext(null);
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperThrowsCheckedIOException_propagates() {
//         // Re‑create the helper mock so that handlePropertyModel throws IOException
//         helperConstruction.close();
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             doThrow(new IOException("simulated IO failure")).when(mockHelper).handlePropertyModel(any(), any());
//         });
//         IOException thrown = assertThrows(IOException.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("simulated IO failure", thrown.getMessage());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_subclassOfPropertyModel_isHandledSuccessfully() {
//         // Create a mock of a subclass (no extra behaviour needed)
//         class CustomPropertyModel extends PropertyModel {
//         }
//         PropertyModel customModel = mock(CustomPropertyModel.class);
//         handler.handle(mic, customModel);
//         // Verify interaction exactly as in the happy‑path test
//         assertEquals(1, helperConstruction.constructed().size(), "Helper should be instantiated exactly once");
//         PropertyModelHandlerHelper helper = helperConstruction.constructed().get(0);
//         verify(helper).setContext(mockContext);
//         verify(helper).handlePropertyModel(mic, customModel);
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperThrowsIllegalArgumentException_propagates() {
//         helperConstruction.close();
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             doThrow(new IllegalArgumentException("bad argument")).when(mockHelper).handlePropertyModel(any(), any());
//         });
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("bad argument", ex.getMessage());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperSetContextThrowsRuntimeException_propagates() {
//         helperConstruction.close();
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             doThrow(new IllegalStateException("context error")).when(mockHelper).setContext(any());
//         });
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("context error", ex.getMessage());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperThrowsAssertionError_propagates() {
//         helperConstruction.close();
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             doThrow(new AssertionError("assertion failed")).when(mockHelper).handlePropertyModel(any(), any());
//         });
//         AssertionError err = assertThrows(AssertionError.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("assertion failed", err.getMessage());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_contextIsPassedToHelperExactlyOnce() {
//         handler.handle(mic, mockPropertyModel);
//         PropertyModelHandlerHelper helper = helperConstruction.constructed().get(0);
//         verify(helper, times(1)).setContext(mockContext);
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperConstructorThrowsSecurityException_propagates() {
//         helperConstruction.close();
//         // Simulate a constructor failure by throwing from the mock initializer
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             throw new SecurityException("constructor denied");
//         });
//         SecurityException ex = assertThrows(SecurityException.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("constructor denied", ex.getMessage());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperConstructorThrowsRuntimeException_propagates() {
//         helperConstruction.close();
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             throw new IllegalStateException("construction failed");
//         });
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("construction failed", ex.getMessage());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperStaticInitializerFails_propagates() {
//         // Simulate a static‑initializer failure by throwing from the mock initializer
//         helperConstruction.close();
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             throw new ExceptionInInitializerError("static init failed");
//         });
//         ExceptionInInitializerError err = assertThrows(ExceptionInInitializerError.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("static init failed", err.getMessage());
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void handle_helperThrowsFileNotFoundException_propagates() {
//         helperConstruction.close();
//         helperConstruction = Mockito.mockConstruction(PropertyModelHandlerHelper.class, (mockHelper, ctx) -> {
//             doThrow(new FileNotFoundException("missing file")).when(mockHelper).handlePropertyModel(any(), any());
//         });
//         FileNotFoundException ex = assertThrows(FileNotFoundException.class, () -> handler.handle(mic, mockPropertyModel));
//         assertEquals("missing file", ex.getMessage());
//     }
}