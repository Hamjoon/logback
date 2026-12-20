package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    /*** 1. Simple getter / setter ********************************************/
    @Test
    public void testSetAndGetResource() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        String expected = "my/resource.txt";

        definer.setResource(expected);
        assertEquals("Getter should return the value set by setter", expected, definer.getResource());
    }

    /*** 2. Null, empty and blank resource strings ****************************/
    @Test
    public void testGetPropertyValueWhenResourceIsNull() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(null);
        assertNull("When resource is null the property value must be null", definer.getPropertyValue());
    }

    @Test
    public void testGetPropertyValueWhenResourceIsEmpty() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("");
        assertNull("When resource is empty the property value must be null", definer.getPropertyValue());
    }

    @Test
    public void testGetPropertyValueWhenResourceIsBlank() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource("   ");
        assertNull("When resource is only blanks the property value must be null", definer.getPropertyValue());
    }

    /*** 3. Existing resource ***********************************************/
    @Test
    public void testGetPropertyValueWhenResourceExists() {
        // The class file for java.lang.String is guaranteed to be on the classpath
        String existingResource = "java/lang/String.class";

        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(existingResource);

        String value = definer.getPropertyValue();
        assertNotNull("Value must not be null for an existing resource", value);
        assertEquals("Existing resource should yield \"true\"", "true", value);
    }

    /*** 4. Non‑existent resource ********************************************/
    @Test
    public void testGetPropertyValueWhenResourceDoesNotExist() {
        String missingResource = "this/does/not/exist-12345.xyz";

        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(missingResource);

        String value = definer.getPropertyValue();
        assertNotNull("Value must not be null for a missing resource", value);
        assertEquals("Missing resource should yield \"false\"", "false", value);
    }

    /*** 5. Valid resource string with surrounding spaces (should be false) ***/
    @Test
    public void testGetPropertyValueWithValidResourceButSpaces() {
        // Even though the inner text is a valid resource, the surrounding blanks make the lookup fail
        String spacedResource = "  java/lang/String.class  ";

        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setResource(spacedResource);

        String value = definer.getPropertyValue();
        assertNotNull("Value must not be null for spaced resource name", value);
        assertEquals("Spaced resource name should not be found → \"false\"", "false", value);
    }
}
