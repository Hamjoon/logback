package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ImportModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ---------- Case 1: empty class name ----------
        Context ctxEmpty = mock(Context.class);
        ImportModelHandler handlerEmpty = Mockito.spy(new ImportModelHandler(ctxEmpty));
        ModelInterpretationContext interconEmpty = mock(ModelInterpretationContext.class);
        ImportModel modelEmpty = mock(ImportModel.class);
        when(modelEmpty.getClassName()).thenReturn("");
        handlerEmpty.handle(interconEmpty, modelEmpty);
        // expect a warning about empty class name and no import added
        verify(handlerEmpty).addWarn("Empty className not allowed");
        verify(interconEmpty, never()).addImport(anyString(), anyString());

        // ---------- Case 2: malformed class name (extractStem returns null) ----------
        Context ctxBad = mock(Context.class);
        ImportModelHandler handlerBad = Mockito.spy(new ImportModelHandler(ctxBad));
        ModelInterpretationContext interconBad = mock(ModelInterpretationContext.class);
        ImportModel modelBad = mock(ImportModel.class);
        when(modelBad.getClassName()).thenReturn("badformat");
        // force extractStem to return null for this input
        doReturn(null).when(handlerBad).extractStem("badformat");
        handlerBad.handle(interconBad, modelBad);
        // expect a warning about incorrect format and no import added
        verify(handlerBad).addWarn("[badformat] could not be imported due to incorrect format");
        verify(interconBad, never()).addImport(anyString(), anyString());

        // ---------- Case 3: valid class name ----------
        Context ctxOk = mock(Context.class);
        ImportModelHandler handlerOk = Mockito.spy(new ImportModelHandler(ctxOk));
        ModelInterpretationContext interconOk = mock(ModelInterpretationContext.class);
        ImportModel modelOk = mock(ImportModel.class);
        when(modelOk.getClassName()).thenReturn("java.util.List");
        // force extractStem to return the simple name
        doReturn("List").when(handlerOk).extractStem("java.util.List");
        handlerOk.handle(interconOk, modelOk);
        // expect the import to be added with correct stem and no warnings
        verify(interconOk).addImport("List", "java.util.List");
        verify(handlerOk, never()).addWarn(anyString());
    }
}
