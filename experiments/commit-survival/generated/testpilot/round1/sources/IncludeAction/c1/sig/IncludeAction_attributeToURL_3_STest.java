package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_attributeToURL_3_STest {

    /**
     * Tests the protected {@code attributeToURL(String)} method of {@link IncludeAction}.
     * <p>
     * The test verifies three scenarios:
     * <ul>
     *   <li>A well‑formed absolute URL string is returned unchanged.</li>
     *   <li>A {@code file:} URL is also returned unchanged.</li>
     *   <li>A {@code null} attribute results in {@code null} being returned (the method logs an error internally).</li>
     * </ul>
     * The protected method is accessed via a small public wrapper subclass.
     */
    @Test
    public void testAttributeToURL() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a subclass that exposes the protected method as public
        // -----------------------------------------------------------------
        class TestableIncludeAction extends IncludeAction {
            public URL callAttributeToURL(String attr) throws ActionException {
                return super.attributeToURL(attr);
            }
        }

        TestableIncludeAction action = new TestableIncludeAction();

        // -----------------------------------------------------------------
        // 1. Absolute HTTP URL
        // -----------------------------------------------------------------
        String httpUrl = "http://example.com/config.xml";
        URL resultHttp = action.callAttributeToURL(httpUrl);
        assertNotNull("Result should not be null for a valid HTTP URL", resultHttp);
        assertEquals("Returned URL should match the input string", httpUrl, resultHttp.toString());

        // -----------------------------------------------------------------
        // 2. File URL (absolute)
        // -----------------------------------------------------------------
        String fileUrl = "file:/tmp/config.xml";
        URL resultFile = action.callAttributeToURL(fileUrl);
        assertNotNull("Result should not be null for a valid file URL", resultFile);
        assertEquals("Returned URL should match the input file URL", fileUrl, resultFile.toString());

        // -----------------------------------------------------------------
        // 3. Null attribute – should return null (error is logged internally)
        // -----------------------------------------------------------------
        URL resultNull = action.callAttributeToURL(null);
        assertNull("Result should be null when the attribute is null", resultNull);
    }
}
