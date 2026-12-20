package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link ImportModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ImportModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the interpretation context that the handler will interact with.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Mock an ImportModel that supplies a resource name.
        ImportModel importModel = Mockito.mock(ImportModel.class);
        Mockito.when(importModel.getResource()).thenReturn("test-config.xml");

        // The handler under test.
        ImportModelHandler handler = new ImportModelHandler();

        // Act ----------------------------------------------------------------
        handler.handle(mic, importModel);

        // Assert -------------------------------------------------------------
        // Verify that the interpretation context was asked to import the exact
        // resource supplied by the ImportModel.
        Mockito.verify(mic, Mockito.times(1)).importModel("test-config.xml");
    }
}
