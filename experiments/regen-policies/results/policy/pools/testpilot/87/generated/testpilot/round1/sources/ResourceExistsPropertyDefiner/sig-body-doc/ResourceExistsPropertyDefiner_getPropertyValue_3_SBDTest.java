package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ResourceExistsPropertyDefiner#getPropertyValue()}.
 */
public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // ---- 1. Existing resource -------------------------------------------------
        // Use the class file of this test itself – it is guaranteed to be on the classpath.
        String existingResource = ResourceExistsPropertyDefiner_getPropertyValue_3_SBDTest.class.getName()
                .replace('.', '/') + ".class";
        definer.setResource(existingResource);
        String resultExisting = definer.getPropertyValue();
        assertEquals("true", resultExisting);

        // ---- 2. Non‑existing resource ---------------------------------------------
        String nonExistingResource = "this/does/not/exist/foobar.xyz";
        definer.setResource(nonExistingResource);
        String resultNonExisting = definer.getPropertyValue();
        assertEquals("false", resultNonExisting);
    }
}
