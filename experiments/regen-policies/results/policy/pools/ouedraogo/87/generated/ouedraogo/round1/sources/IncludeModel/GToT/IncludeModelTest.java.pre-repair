package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

public class IncludeModelTest {

    /** 
     * Verify that a newly created IncludeModel has all its String properties null.
     */
    @Test
    public void testDefaultValuesAreNull() {
        IncludeModel model = new IncludeModel();
        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());
    }

    /**
     * Basic set/get test for the {@code optional} property.
     */
    @Test
    public void testSetAndGetOptional() {
        IncludeModel model = new IncludeModel();
        String opt = "true";
        model.setOptional(opt);
        assertEquals("optional getter should return the value set via setter", opt, model.getOptional());
    }

    /**
     * Basic set/get test for the {@code file} property.
     */
    @Test
    public void testSetAndGetFile() {
        IncludeModel model = new IncludeModel();
        String filePath = "/tmp/config.xml";
        model.setFile(filePath);
        assertEquals("file getter should return the value set via setter", filePath, model.getFile());
    }

    /**
     * Basic set/get test for the {@code url} property.
     */
    @Test
    public void testSetAndGetUrl() {
        IncludeModel model = new IncludeModel();
        String url = "http://example.com/config.xml";
        model.setUrl(url);
        assertEquals("url getter should return the value set via setter", url, model.getUrl());
    }

    /**
     * Basic set/get test for the {@code resource} property.
     */
    @Test
    public void testSetAndGetResource() {
        IncludeModel model = new IncludeModel();
        String resource = "classpath:myConfig.xml";
        model.setResource(resource);
        assertEquals("resource getter should return the value set via setter", resource, model.getResource());
    }

    /**
     * Overwrite each property with a second value and verify that the last value wins.
     */
    @Test
    public void testOverwriteValues() {
        IncludeModel model = new IncludeModel();

        model.setOptional("first");
        model.setOptional("second");
        assertEquals("optional should reflect the last set value", "second", model.getOptional());

        model.setFile("first.xml");
        model.setFile("second.xml");
        assertEquals("file should reflect the last set value", "second.xml", model.getFile());

        model.setUrl("http://first");
        model.setUrl("http://second");
        assertEquals("url should reflect the last set value", "http://second", model.getUrl());

        model.setResource("firstRes");
        model.setResource("secondRes");
        assertEquals("resource should reflect the last set value", "secondRes", model.getResource());
    }

    /**
     * Edge‑case: set each property to {@code null} and ensure getters return {@code null}.
     * This tests that the class does not perform any internal null‑checking or transformation.
     */
    @Test
    public void testSetNullValues() {
        IncludeModel model = new IncludeModel();

        model.setOptional(null);
        assertNull("optional should be null after setting null", model.getOptional());

        model.setFile(null);
        assertNull("file should be null after setting null", model.getFile());

        model.setUrl(null);
        assertNull("url should be null after setting null", model.getUrl());

        model.setResource(null);
        assertNull("resource should be null after setting null", model.getResource());
    }

    /**
     * Edge‑case: set each property to an empty string and verify the getter returns the empty string.
     * Empty strings are valid values for the underlying fields because no validation is performed.
     */
    @Test
    public void testSetEmptyStringValues() {
        IncludeModel model = new IncludeModel();

        model.setOptional("");
        assertEquals("optional should return empty string when set to empty", "", model.getOptional());

        model.setFile("");
        assertEquals("file should return empty string when set to empty", "", model.getFile());

        model.setUrl("");
        assertEquals("url should return empty string when set to empty", "", model.getUrl());

        model.setResource("");
        assertEquals("resource should return empty string when set to empty", "", model.getResource());
    }

    /**
     * Edge‑case: use a very long string (several kilobytes) to ensure no truncation or
     * unexpected behavior occurs. The class stores the reference directly, so the length
     * should be preserved.
     */
    @Test
    public void testSetVeryLongStringValues() {
        IncludeModel model = new IncludeModel();

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        model.setOptional(longString);
        assertEquals("optional should preserve long string content", longString, model.getOptional());

        model.setFile(longString);
        assertEquals("file should preserve long string content", longString, model.getFile());

        model.setUrl(longString);
        assertEquals("url should preserve long string content", longString, model.getUrl());

        model.setResource(longString);
        assertEquals("resource should preserve long string content", longString, model.getResource());
    }

    /**
     * Verify that IncludeModel correctly inherits from Model by checking a method
     * defined in the superclass (e.g., {@code getTag}/{@code setTag}).
     * This ensures the object is usable in the broader Logback model hierarchy.
     */
    @Test
    public void testInheritanceFromModel() {
        IncludeModel model = new IncludeModel();

        // Default tag should be null (as defined in Model)
        assertNull("Inherited tag should be null by default", model.getTag());

        String tag = "include";
        model.setTag(tag);
        assertEquals("Inherited setTag/getTag should work", tag, model.getTag());
    }

    /**
     * Verify that the {@code duplicate} static method from {@code Model} can handle
     * an IncludeModel instance without throwing an exception and returns a non‑null copy.
     * The exact semantics of the copy are not defined in the supplied API, but we can
     * at least assert that the returned object is an instance of IncludeModel and that
     * its fields match the source.
     */
    @Test
    public void testModelDuplicateCreatesCopy() {
        IncludeModel original = new IncludeModel();
        original.setOptional("opt");
        original.setFile("file.xml");
        original.setUrl("http://example.com");
        original.setResource("res");

        Model copy = Model.duplicate(original);
        assertNotNull("duplicate should not return null", copy);
        assertTrue("duplicate of IncludeModel should be an IncludeModel", copy instanceof IncludeModel);

        IncludeModel copyInclude = (IncludeModel) copy;
        assertEquals("optional should be duplicated", original.getOptional(), copyInclude.getOptional());
        assertEquals("file should be duplicated", original.getFile(), copyInclude.getFile());
        assertEquals("url should be duplicated", original.getUrl(), copyInclude.getUrl());
        assertEquals("resource should be duplicated", original.getResource(), copyInclude.getResource());
    }
}
