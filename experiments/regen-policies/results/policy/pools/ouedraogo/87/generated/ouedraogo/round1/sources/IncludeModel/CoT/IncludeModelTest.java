package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test cases for {@link IncludeModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public getter/setter methods declared in IncludeModel.</li>
 *   <li>Default state of a newly created instance.</li>
 *   <li>Independence of the properties (setting one does not affect the others).</li>
 *   <li>Edge‑case values such as {@code null}, empty strings, whitespace, and very long strings.</li>
 * </ul>
 */
public class IncludeModelTest {

    /** Helper to create a fresh instance for each test. */
    private IncludeModel newModel() {
        return new IncludeModel();
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Default state                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultValuesAreNull() {
        IncludeModel model = newModel();

        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());
    }

    /* --------------------------------------------------------------------- */
    /*  2.  Getter / Setter for optional                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetOptional_WithNormalValue() {
        IncludeModel model = newModel();
        String value = "true";

        model.setOptional(value);
        assertEquals("Getter should return the value set by setter", value, model.getOptional());
    }

    @Test
    public void testSetAndGetOptional_WithEmptyString() {
        IncludeModel model = newModel();
        model.setOptional("");
        assertEquals("Getter should return empty string when set", "", model.getOptional());
    }

    @Test
    public void testSetAndGetOptional_WithWhitespace() {
        IncludeModel model = newModel();
        String ws = "   ";
        model.setOptional(ws);
        assertEquals("Getter should preserve whitespace", ws, model.getOptional());
    }

    @Test
    public void testSetAndGetOptional_WithNull() {
        IncludeModel model = newModel();
        model.setOptional(null);
        assertNull("Getter should return null when setter receives null", model.getOptional());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Getter / Setter for file                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFile_WithNormalValue() {
        IncludeModel model = newModel();
        String path = "/tmp/config.xml";

        model.setFile(path);
        assertEquals(path, model.getFile());
    }

    @Test
    public void testSetAndGetFile_WithEmptyString() {
        IncludeModel model = newModel();
        model.setFile("");
        assertEquals("", model.getFile());
    }

    @Test
    public void testSetAndGetFile_WithNull() {
        IncludeModel model = newModel();
        model.setFile(null);
        assertNull(model.getFile());
    }

    @Test
    public void testSetAndGetFile_WithVeryLongString() {
        IncludeModel model = newModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        model.setFile(longString);
        assertEquals(longString, model.getFile());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Getter / Setter for url                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetUrl_WithNormalValue() {
        IncludeModel model = newModel();
        String url = "http://example.com/config.xml";

        model.setUrl(url);
        assertEquals(url, model.getUrl());
    }

    @Test
    public void testSetAndGetUrl_WithEmptyString() {
        IncludeModel model = newModel();
        model.setUrl("");
        assertEquals("", model.getUrl());
    }

    @Test
    public void testSetAndGetUrl_WithNull() {
        IncludeModel model = newModel();
        model.setUrl(null);
        assertNull(model.getUrl());
    }

    @Test
    public void testSetAndGetUrl_WithWhitespace() {
        IncludeModel model = newModel();
        String ws = "\t\n ";
        model.setUrl(ws);
        assertEquals(ws, model.getUrl());
    }

    /* --------------------------------------------------------------------- */
    /*  5.  Getter / Setter for resource                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetResource_WithNormalValue() {
        IncludeModel model = newModel();
        String resource = "classpath:my-config.xml";

        model.setResource(resource);
        assertEquals(resource, model.getResource());
    }

    @Test
    public void testSetAndGetResource_WithEmptyString() {
        IncludeModel model = newModel();
        model.setResource("");
        assertEquals("", model.getResource());
    }

    @Test
    public void testSetAndGetResource_WithNull() {
        IncludeModel model = newModel();
        model.setResource(null);
        assertNull(model.getResource());
    }

    @Test
    public void testSetAndGetResource_WithSpecialCharacters() {
        IncludeModel model = newModel();
        String special = "res!@#$%^&*()_+-=[]{}|;':\",.<>/?`~";
        model.setResource(special);
        assertEquals(special, model.getResource());
    }

    /* --------------------------------------------------------------------- */
    /*  6.  Independence of properties                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPropertiesAreIndependent() {
        IncludeModel model = newModel();

        model.setOptional("opt");
        model.setFile("file.xml");
        model.setUrl("http://example.com");
        model.setResource("res");

        assertEquals("opt", model.getOptional());
        assertEquals("file.xml", model.getFile());
        assertEquals("http://example.com", model.getUrl());
        assertEquals("res", model.getResource());

        // Change one property and verify others stay unchanged
        model.setFile("newFile.xml");
        assertEquals("opt", model.getOptional());
        assertEquals("newFile.xml", model.getFile());
        assertEquals("http://example.com", model.getUrl());
        assertEquals("res", model.getResource());
    }

    /* --------------------------------------------------------------------- */
    /*  7.  Interaction with inherited Model behaviour (sanity check)        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testModelInheritanceDoesNotAffectIncludeModelSetters() {
        IncludeModel model = newModel();

        // Use a method from Model to ensure the object is still a valid Model.
        model.setTag("include-tag");
        assertEquals("include-tag", model.getTag());

        // Verify that the IncludeModel specific fields are still functional.
        model.setFile("path/to/file");
        assertEquals("path/to/file", model.getFile());
    }
}
