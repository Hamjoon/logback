package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- common test fixtures -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext intercon = Mockito.mock(ModelInterpretationContext.class);
        ImportModel importModel = Mockito.mock(ImportModel.class);

        // ImportModelHandler now requires a Context in its constructor
        ImportModelHandler realHandler = new ImportModelHandler(mockContext);
        realHandler.setContext(mockContext);
        ImportModelHandler handler = Mockito.spy(realHandler);

        // ----- 1. valid class name --------------------------------------------------
        Mockito.when(importModel.getClassName()).thenReturn("java.util.List");
        handler.handle(intercon, importModel);

        // expect the import to be added and no warning emitted
        Mockito.verify(intercon).addImport("List", "java.util.List");
        Mockito.verify(handler, Mockito.never()).addWarn(Mockito.anyString());

        // reset mocks for the next scenario
        Mockito.reset(intercon, handler);

        // ----- 2. empty class name --------------------------------------------------
        Mockito.when(importModel.getClassName()).thenReturn("");
        handler.handle(intercon, importModel);

        // expect a specific warning and no import call
        Mockito.verify(handler).addWarn("Empty className not allowed");
        Mockito.verify(intercon, Mockito.never()).addImport(Mockito.anyString(), Mockito.anyString());

        // reset mocks for the next scenario
        Mockito.reset(intercon, handler);

        // ----- 3. malformed class name (no package) --------------------------------
        Mockito.when(importModel.getClassName()).thenReturn("InvalidClassName");
        handler.handle(intercon, importModel);

        // expect a warning about incorrect format and no import call
        Mockito.verify(handler).addWarn("[InvalidClassName] could not be imported due to incorrect format");
        Mockito.verify(intercon, Mockito.never()).addImport(Mockito.anyString(), Mockito.anyString());
    }
}
