package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.mockito.Mockito.*;

public class ImportModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- common test fixtures -------------------------------------------------
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mockIntercon = mock(ModelInterpretationContext.class);
        ImportModel mockImportModel = mock(ImportModel.class);

        // ImportModelHandler requires a Context in its constructor
        ImportModelHandler realHandler = new ImportModelHandler(mockContext);
        // setContext again just in case the implementation expects it
        realHandler.setContext(mockContext);
        ImportModelHandler handler = spy(realHandler); // spy to verify protected addWarn calls

        // -------------------------------------------------------------------------
        // 1. Empty class name – should warn and not add an import
        // -------------------------------------------------------------------------
        reset(handler, mockIntercon);
        when(mockImportModel.getClassName()).thenReturn("");
        handler.handle(mockIntercon, mockImportModel);
        verify(handler).addWarn("Empty className not allowed");
        verify(mockIntercon, never()).addImport(anyString(), anyString());

        // -------------------------------------------------------------------------
        // 2. Mal‑formed class name – extractStem returns null, should warn
        // -------------------------------------------------------------------------
        reset(handler, mockIntercon);
        when(mockImportModel.getClassName()).thenReturn("InvalidClassName"); // no package separator
        handler.handle(mockIntercon, mockImportModel);
        verify(handler).addWarn("[InvalidClassName] could not be imported due to incorrect format");
        verify(mockIntercon, never()).addImport(anyString(), anyString());

        // -------------------------------------------------------------------------
        // 3. Correctly formatted class name – should add import with proper stem
        // -------------------------------------------------------------------------
        reset(handler, mockIntercon);
        when(mockImportModel.getClassName()).thenReturn("com.example.FooBar");
        handler.handle(mockIntercon, mockImportModel);
        // stem should be the simple class name ("FooBar")
        verify(mockIntercon).addImport("FooBar", "com.example.FooBar");
        // no warning should be emitted for the successful case
        verify(handler, never()).addWarn(anyString());
    }
}
