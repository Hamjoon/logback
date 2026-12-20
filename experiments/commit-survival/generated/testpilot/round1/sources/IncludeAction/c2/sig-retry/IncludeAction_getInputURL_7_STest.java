package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Fixed test for {@link IncludeAction#getInputURL(SaxEventInterpretationContext, Attributes)}.
 *
 * <p>The original test tried to create real {@code LoggerContext} and {@code JoranContext}
 * instances, but those classes are not available in the current class‑path.  The method under
 * test only needs a {@code SaxEventInterpretationContext} to obtain the surrounding
 * {@code Context} when resolving a {@code resource} or {@code url} attribute.  For the
 * {@code file} attribute we can pass a simple mock – no real Logback context is required.
 *
 * <p>This version therefore:
 * <ul>
 *   <li>removes the imports of {@code LoggerContext} and {@code JoranContext}.</li>
 *   <li>creates a Mockito mock of {@code SaxEventInterpretationContext} (and of the
 *       underlying {@code ch.qos.logback.core.Context} just to satisfy the method call).</li>
 *   <li>keeps the original assertions for the successful file case and the error case.</li>
 * </ul>
 */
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

        // ----- create a mock SaxEventInterpretationContext (no real Logback context needed) -----
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        // The context is only used when resolving "resource" or "url".  For the "file"
        // case we can safely return null.
        Mockito.when(ec.getContext()).thenReturn(null);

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
