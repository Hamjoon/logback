package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class IncludeAction_getInputURL_7_STest {

    @Test
    public void testGetInputURL() throws Exception {
        // ----- set up a temporary file to be used with the "file" attribute -----
        File tempFile = File.createTempFile("includeTest", ".txt");
        tempFile.deleteOnExit();
        Files.writeString(tempFile.toPath(), "logback include test");

        // ----- mock Attributes so that getValue("file") returns the temp file path -----
        Attributes fileAttrs = Mockito.mock(Attributes.class);
        Mockito.when(fileAttrs.getValue("file")).thenReturn(tempFile.getAbsolutePath());
        Mockito.when(fileAttrs.getValue("resource")).thenReturn(null);
        Mockito.when(fileAttrs.getValue("url")).thenReturn(null);
        Mockito.when(fileAttrs.getValue("optional")).thenReturn(null);

        // ----- create a real SaxEventInterpretationContext (requires a JoranContext) -----
        LoggerContext loggerContext = new LoggerContext();
        JoranContext joranContext = new JoranContext();
        joranContext.setContext(loggerContext);
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(joranContext);

        // ----- invoke the method under test -----
        IncludeAction action = new IncludeAction();
        URL resultUrl = action.getInputURL(ec, fileAttrs);

        // ----- verify that the returned URL points to the temporary file -----
        assertNotNull("URL should not be null for a valid file attribute", resultUrl);
        assertEquals("Returned URL should match the file's URL", tempFile.toURI().toURL(), resultUrl);

        // ----- now test the error path: no recognised attributes -> ActionException -----
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getValue(Mockito.anyString())).thenReturn(null);

        try {
            action.getInputURL(ec, emptyAttrs);
            fail("Expected ActionException when neither 'file', 'resource' nor 'url' attributes are supplied");
        } catch (ActionException ae) {
            // Expected exception – verify that the message indicates a missing attribute
            assertThat(ae.getMessage(), containsString("Missing"));
        }
    }
}
