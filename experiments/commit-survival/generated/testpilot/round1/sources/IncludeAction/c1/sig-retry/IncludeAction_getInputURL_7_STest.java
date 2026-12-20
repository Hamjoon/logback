package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_getInputURL_7_STest {

    @Test
    public void testGetInputURL() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file that will be used as the "file" attribute value
        File tempFile = File.createTempFile("include-action-test", ".txt");
        tempFile.deleteOnExit();
        String absolutePath = tempFile.getAbsolutePath();

        // mock the SAX Attributes object
        Attributes attributes = Mockito.mock(Attributes.class);
        // the IncludeAction looks for the "file" attribute (case‑sensitive)
        Mockito.when(attributes.getValue("file")).thenReturn(absolutePath);
        // make sure the other possible attributes are absent
        Mockito.when(attributes.getValue("url")).thenReturn(null);
        Mockito.when(attributes.getValue("resource")).thenReturn(null);

        // mock the required constructor arguments for SaxEventInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // create the IncludeAction instance
        IncludeAction includeAction = new IncludeAction();

        // ----- act -----------------------------------------------------------
        URL result = includeAction.getInputURL(ec, attributes);

        // ----- assert --------------------------------------------------------
        assertNotNull("The returned URL must not be null", result);
        // The URL should be a file URL pointing to the temporary file
        assertEquals("file", result.getProtocol());

        // Normalise both paths to avoid platform‑specific differences
        String expectedPath = new File(absolutePath).toURI().getPath();
        String actualPath = new File(result.getPath()).toURI().getPath();
        assertEquals("The URL path should match the file path", expectedPath, actualPath);
    }
}
