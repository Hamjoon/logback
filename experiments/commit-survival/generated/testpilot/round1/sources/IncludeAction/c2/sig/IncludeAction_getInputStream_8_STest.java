package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.io.*;

import static org.junit.Assert.*;

public class IncludeAction_getInputStream_8_STest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file that will be included
        File tempFile = File.createTempFile("include-test", ".txt");
        tempFile.deleteOnExit();
        String expectedContent = "logback‑include‑test";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(tempFile), "UTF-8")) {
            w.write(expectedContent);
        }

        // mock the SAX Attributes to return the file path for the "file" attribute
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getValue("file")).thenReturn(tempFile.getAbsolutePath());
        Mockito.when(attributes.getValue("resource")).thenReturn(null);
        Mockito.when(attributes.getValue("url")).thenReturn(null);
        Mockito.when(attributes.getValue("optional")).thenReturn(null);

        // mock the interpretation context – IncludeAction does not use it for a plain file include
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // the action under test
        IncludeAction includeAction = new IncludeAction();

        // ----- act -----------------------------------------------------------
        InputStream is = includeAction.getInputStream(ec, attributes);

        // ----- assert --------------------------------------------------------
        assertNotNull("InputStream should not be null for an existing file", is);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line = reader.readLine();
            assertEquals("Content read from the InputStream must match the file content",
                    expectedContent, line);
        }
    }
}
