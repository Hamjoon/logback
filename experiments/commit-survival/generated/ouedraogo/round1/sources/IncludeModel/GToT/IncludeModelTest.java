package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModelTest {

    /* --------------------------------------------------------------------- *
     *  Helper method to create a fresh IncludeModel instance.
     * --------------------------------------------------------------------- */
    private IncludeModel newModel() {
        return new IncludeModel();
    }

    /* --------------------------------------------------------------------- *
     *  1. Default state – all getters should return null.
     * --------------------------------------------------------------------- */
    @Test
    public void defaultValuesAreNull() {
        IncludeModel model = newModel();

        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());
    }

    /* --------------------------------------------------------------------- *
     *  2. Simple set/get round‑trip for each property.
     * --------------------------------------------------------------------- */
    @Test
    public void setAndGetOptional() {
        IncludeModel model = newModel();
        model.setOptional("true");
        assertEquals("true", model.getOptional());
    }

    @Test
    public void setAndGetFile() {
        IncludeModel model = newModel();
        model.setFile("logback.xml");
        assertEquals("logback.xml", model.getFile());
    }

    @Test
    public void setAndGetUrl() {
        IncludeModel model = newModel();
        model.setUrl("http://example.com/config.xml");
        assertEquals("http://example.com/config.xml", model.getUrl());
    }

    @Test
    public void setAndGetResource() {
        IncludeModel model = newModel();
        model.setResource("my/resource/path");
        assertEquals("my/resource/path", model.getResource());
    }

    /* --------------------------------------------------------------------- *
     *  3. Edge cases – null values.
     * --------------------------------------------------------------------- */
    @Test
    public void setOptionalToNull() {
        IncludeModel model = newModel();
        model.setOptional("initial");
        model.setOptional(null);
        assertNull(model.getOptional());
    }

    @Test
    public void setFileToNull() {
        IncludeModel model = newModel();
        model.setFile("initial.xml");
        model.setFile(null);
        assertNull(model.getFile());
    }

    @Test
    public void setUrlToNull() {
        IncludeModel model = newModel();
        model.setUrl("http://example.com");
        model.setUrl(null);
        assertNull(model.getUrl());
    }

    @Test
    public void setResourceToNull() {
        IncludeModel model = newModel();
        model.setResource("initial/resource");
        model.setResource(null);
        assertNull(model.getResource());
    }

    /* --------------------------------------------------------------------- *
     *  4. Edge cases – empty strings.
     * --------------------------------------------------------------------- */
    @Test
    public void setOptionalToEmptyString() {
        IncludeModel model = newModel();
        model.setOptional("");
        assertEquals("", model.getOptional());
    }

    @Test
    public void setFileToEmptyString() {
        IncludeModel model = newModel();
        model.setFile("");
        assertEquals("", model.getFile());
    }

    @Test
    public void setUrlToEmptyString() {
        IncludeModel model = newModel();
        model.setUrl("");
        assertEquals("", model.getUrl());
    }

    @Test
    public void setResourceToEmptyString() {
        IncludeModel model = newModel();
        model.setResource("");
        assertEquals("", model.getResource());
    }

    /* --------------------------------------------------------------------- *
     *  5. Independence – changing one property must not affect the others.
     * --------------------------------------------------------------------- */
    @Test
    public void propertyIsolation() {
        IncludeModel model = newModel();

        model.setOptional("opt");
        model.setFile("file.xml");
        model.setUrl("http://url");
        model.setResource("res");

        // Change only 'file' and verify others stay unchanged
        model.setFile("newFile.xml");

        assertEquals("opt", model.getOptional());
        assertEquals("newFile.xml", model.getFile());
        assertEquals("http://url", model.getUrl());
        assertEquals("res", model.getResource());
    }
}
