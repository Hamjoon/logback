package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.io.InputStream;

import static org.junit.Assert.*;

public class IncludeAction_getInputStream_8_STest {

    @Test
    public void testGetInputStream() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful inclusion of a known class‑path resource
        // -----------------------------------------------------------------
        // Mock the SAX attributes – only the "resource" attribute is relevant
        Attributes attrsSuccess = Mockito.mock(Attributes.class);
        Mockito.when(attrsSuccess.getValue("resource"))
               .thenReturn("ch/qos/logback/core/joran/action/IncludeAction.class");
        Mockito.when(attrsSuccess.getValue("url")).thenReturn(null);
        Mockito.when(attrsSuccess.getValue("file")).thenReturn(null);
        Mockito.when(attrsSuccess.getValue("optional")).thenReturn(null);

        // The interpretation context is not used by the method, so a mock is fine
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        IncludeAction action = new IncludeAction();

        InputStream is = action.getInputStream(ctx, attrsSuccess);
        assertNotNull("InputStream should be non‑null for an existing class‑path resource", is);
        // read a few bytes to be sure the stream is functional
        byte[] buffer = new byte[8];
        int read = is.read(buffer);
        assertTrue("Should be able to read at least one byte from the stream", read > 0);
        is.close();

        // -----------------------------------------------------------------
        // 2. Optional inclusion of a non‑existent resource – should return null
        // -----------------------------------------------------------------
        Attributes attrsOptionalMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsOptionalMissing.getValue("resource")).thenReturn("nonexistent/does/not/exist.xyz");
        Mockito.when(attrsOptionalMissing.getValue("url")).thenReturn(null);
        Mockito.when(attrsOptionalMissing.getValue("file")).thenReturn(null);
        Mockito.when(attrsOptionalMissing.getValue("optional")).thenReturn("true");

        InputStream optionalIs = null;
        try {
            optionalIs = action.getInputStream(ctx, attrsOptionalMissing);
        } catch (ActionException ae) {
            fail("When optional=\"true\" a missing resource must NOT throw ActionException");
        }
        assertNull("InputStream should be null for an optional missing resource", optionalIs);
    }
}
