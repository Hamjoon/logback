package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.ContextBase;          // <-- replaced LoggerContext
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class IncludeAction_begin_1_STest {

    @Test
    public void testBegin() throws IOException, ActionException {
        // -----------------------------------------------------------------
        // 1. Create a temporary, minimal Logback configuration file.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test-include", ".xml");
        tempFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("<configuration></configuration>");
        }

        // -----------------------------------------------------------------
        // 2. Build the SAX attributes that mimic <include file="..."/>
        // -----------------------------------------------------------------
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "file", "CDATA", tempFile.getAbsolutePath());

        // -----------------------------------------------------------------
        // 3. Mock the SaxEventInterpretationContext – we only need the
        //    getContext(), pushModel(..) and popModel() interactions.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        ContextBase context = new ContextBase();               // use a concrete Context implementation
        Mockito.when(mockEc.getContext()).thenReturn(context);
        // pushModel and popModel are void – let Mockito handle them as no‑ops.
        Mockito.doNothing().when(mockEc).pushModel(Mockito.any());
        Mockito.doNothing().when(mockEc).popModel();

        // -----------------------------------------------------------------
        // 4. Execute the action.
        // -----------------------------------------------------------------
        IncludeAction action = new IncludeAction();
        action.begin(mockEc, "include", attrs);

        // -----------------------------------------------------------------
        // 5. Verify that a IncludeModel was pushed onto the context with the
        //    correct file attribute.
        // -----------------------------------------------------------------
        ArgumentCaptor<IncludeModel> captor = ArgumentCaptor.forClass(IncludeModel.class);
        Mockito.verify(mockEc).pushModel(captor.capture());
        IncludeModel capturedModel = captor.getValue();

        assertNotNull("IncludeModel should not be null", capturedModel);
        assertEquals("File attribute should be the temporary file path",
                tempFile.getAbsolutePath(),
                capturedModel.getFile());

        // -----------------------------------------------------------------
        // 6. Verify that the action popped the model after processing.
        // -----------------------------------------------------------------
        Mockito.verify(mockEc).popModel();
    }
}
