package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit 4 test cases for {@link IncludeModel}.
 *
 * The test class verifies the basic getter/setter contract,
 * default values, independence of fields and handling of edge
 * cases such as {@code null} and empty strings.
 */
public class IncludeModelTest {

    /**
     * Verify that a newly constructed IncludeModel has all
     * optional properties initialised to {@code null}.
     */
    @Test
    public void testDefaultValues() {
        IncludeModel model = new IncludeModel();

        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());
    }

    /**
     * Basic set/get for the {@code optional} property.
     */
    @Test
    public void testSetAndGetOptional() {
        IncludeModel model = new IncludeModel();

        // normal non‑null value
        model.setOptional("true");
        assertEquals("true", model.getOptional());

        // empty string
        model.setOptional("");
        assertEquals("", model.getOptional());

        // null value – should be accepted
        model.setOptional(null);
        assertNull(model.getOptional());
    }

    /**
     * Basic set/get for the {@code file} property.
     */
    @Test
    public void testSetAndGetFile() {
        IncludeModel model = new IncludeModel();

        model.setFile("config.xml");
        assertEquals("config.xml", model.getFile());

        model.setFile("");
        assertEquals("", model.getFile());

        model.setFile(null);
        assertNull(model.getFile());
    }

    /**
     * Basic set/get for the {@code url} property.
     */
    @Test
    public void testSetAndGetUrl() {
        IncludeModel model = new IncludeModel();

        model.setUrl("http://example.com/logback.xml");
        assertEquals("http://example.com/logback.xml", model.getUrl());

        model.setUrl("");
        assertEquals("", model.getUrl());

        model.setUrl(null);
        assertNull(model.getUrl());
    }

    /**
     * Basic set/get for the {@code resource} property.
     */
    @Test
    public void testSetAndGetResource() {
        IncludeModel model = new IncludeModel();

        model.setResource("myResource");
        assertEquals("myResource", model.getResource());

        model.setResource("");
        assertEquals("", model.getResource());

        model.setResource(null);
        assertNull(model.getResource());
    }

    /**
     * Ensure that each property is independent – setting one does not
     * affect the others.
     */
    @Test
    public void testIndependentFields() {
        IncludeModel model = new IncludeModel();

        model.setOptional("opt");
        model.setFile("file.txt");
        model.setUrl("http://host/path");
        model.setResource("res");

        assertEquals("opt", model.getOptional());
        assertEquals("file.txt", model.getFile());
        assertEquals("http://host/path", model.getUrl());
        assertEquals("res", model.getResource());

        // Overwrite one field and verify others stay unchanged
        model.setFile("newFile.xml");
        assertEquals("opt", model.getOptional());
        assertEquals("newFile.xml", model.getFile());
        assertEquals("http://host/path", model.getUrl());
        assertEquals("res", model.getResource());
    }

    /**
     * Edge‑case test: repeatedly assign {@code null} and non‑null values
     * to ensure the internal state toggles correctly.
     */
    @Test
    public void testRepeatedAssignments() {
        IncludeModel model = new IncludeModel();

        // optional
        model.setOptional("first");
        assertEquals("first", model.getOptional());
        model.setOptional(null);
        assertNull(model.getOptional());
        model.setOptional("second");
        assertEquals("second", model.getOptional());

        // file
        model.setFile(null);
        assertNull(model.getFile());
        model.setFile("a.txt");
        assertEquals("a.txt", model.getFile());
        model.setFile("");
        assertEquals("", model.getFile());

        // url
        model.setUrl("http://a");
        assertEquals("http://a", model.getUrl());
        model.setUrl(null);
        assertNull(model.getUrl());

        // resource
        model.setResource("");
        assertEquals("", model.getResource());
        model.setResource("res");
        assertEquals("res", model.getResource());
    }
}
