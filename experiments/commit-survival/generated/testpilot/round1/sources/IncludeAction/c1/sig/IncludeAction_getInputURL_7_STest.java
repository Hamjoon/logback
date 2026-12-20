package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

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

        // create the objects required by the method under test
        IncludeAction includeAction = new IncludeAction();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext();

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
