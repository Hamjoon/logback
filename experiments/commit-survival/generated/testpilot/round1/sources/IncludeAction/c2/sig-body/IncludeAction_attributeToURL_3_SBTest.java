package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URL;

public class IncludeAction_attributeToURL_3_SBTest {

    @Test
    public void testAttributeToURL() {
        // ----- valid URL ----------------------------------------------------
        IncludeAction action = new IncludeAction();
        String validUrl = "http://example.com/path?query=123";
        URL result = action.attributeToURL(validUrl);
        assertNotNull("A well‑formed URL should be converted to a non‑null URL object", result);
        assertEquals("The URL string representation should match the input", validUrl, result.toString());

        // ----- malformed URL ------------------------------------------------
        // Use a spy so we can verify that addError is invoked.
        IncludeAction spyAction = Mockito.spy(new IncludeAction());
        String malformed = "ht!tp://[bad]url";
        URL badResult = spyAction.attributeToURL(malformed);
        assertNull("A malformed URL should result in a null return value", badResult);

        // Verify that addError was called with the expected message and a Throwable.
        Mockito.verify(spyAction).addError(
                Mockito.matches("URL \\[" + malformed + "\\] is not well formed\\."), 
                Mockito.any(Throwable.class));
    }
}
