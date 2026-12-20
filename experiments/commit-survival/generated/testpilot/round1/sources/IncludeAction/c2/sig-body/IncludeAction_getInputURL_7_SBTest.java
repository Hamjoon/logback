package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import java.io.File;
import java.net.URL;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IncludeAction#getInputURL(SaxEventInterpretationContext, Attributes)}.
 * The method chooses the first non‑empty attribute among {@code file}, {@code url}
 * and {@code resource} (in that order) and converts it to a {@link URL}.
 */
public class IncludeAction_getInputURL_7_SBTest {

    @Test
    public void testGetInputURL() throws Exception {
        // --------------------------------------------------------------------
        // Common mocks
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        // ec.subst(..) should return the string unchanged for the purpose of this test
        Mockito.when(ec.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        IncludeAction action = new IncludeAction();

        // --------------------------------------------------------------------
        // 1) file attribute takes precedence
        // --------------------------------------------------------------------
        File tempFile = File.createTempFile("include-action-test", ".txt");
        tempFile.deleteOnExit();
        String filePath = tempFile.getAbsolutePath();

        Attributes fileAttrs = Mockito.mock(Attributes.class);
        Mockito.when(fileAttrs.getValue("file")).thenReturn(filePath);
        Mockito.when(fileAttrs.getValue("url")).thenReturn(null);
        Mockito.when(fileAttrs.getValue("resource")).thenReturn(null);

        URL fileUrl = action.getInputURL(ec, fileAttrs);
        assertThat("URL returned for file attribute should point to the temp file",
                fileUrl, is(tempFile.toURI().toURL()));

        // --------------------------------------------------------------------
        // 2) url attribute is used when file attribute is absent/empty
        // --------------------------------------------------------------------
        Attributes urlAttrs = Mockito.mock(Attributes.class);
        Mockito.when(urlAttrs.getValue("file")).thenReturn(null);
        Mockito.when(urlAttrs.getValue("url")).thenReturn("http://example.com/config.xml");
        Mockito.when(urlAttrs.getValue("resource")).thenReturn(null);

        URL urlResult = action.getInputURL(ec, urlAttrs);
        assertThat("URL returned for url attribute should match the supplied string",
                urlResult, is(new URL("http://example.com/config.xml")));

        // --------------------------------------------------------------------
        // 3) IllegalStateException when none of the attributes are supplied
        // --------------------------------------------------------------------
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getValue("file")).thenReturn(null);
        Mockito.when(emptyAttrs.getValue("url")).thenReturn(null);
        Mockito.when(emptyAttrs.getValue("resource")).thenReturn(null);

        try {
            action.getInputURL(ec, emptyAttrs);
            fail("Expected IllegalStateException when no attribute is provided");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(), containsString("A URL stream should have been returned"));
        }
    }
}
