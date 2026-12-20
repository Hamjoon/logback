package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IncludeAction#attributeToURL(String)}.
 */
public class IncludeAction_attributeToURL_3_SBTest {

    @Test
    public void testAttributeToURL() {
        // Create a spy so we can verify the protected addError call
        IncludeAction action = Mockito.spy(new IncludeAction());

        // ----- valid URL ----------------------------------------------------
        String valid = "http://example.com/config.xml";
        URL result = action.attributeToURL(valid);
        assertNotNull("A well‑formed URL should be returned", result);
        assertEquals("The returned URL should match the input string", valid, result.toString());

        // ----- malformed URL ------------------------------------------------
        String malformed = "ht!tp://bad_url";
        URL badResult = action.attributeToURL(malformed);
        assertNull("A malformed URL should result in null", badResult);

        // Verify that addError was invoked with the expected message and exception
        String expectedMsg = "URL [" + malformed + "] is not well formed.";
        Mockito.verify(action).addError(Mockito.eq(expectedMsg), Mockito.any(MalformedURLException.class));
    }
}
