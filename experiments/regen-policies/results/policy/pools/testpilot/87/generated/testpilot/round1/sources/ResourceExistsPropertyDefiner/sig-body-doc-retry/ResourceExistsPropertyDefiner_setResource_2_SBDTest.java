package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_setResource_2_SBDTest {

    @Test
    public void testSetResource() {
        // --- Test with an existing resource (the .class file of this test) ---
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // The class file of this test is guaranteed to be on the classpath.
        String existingResource = "/ch/qos/logback/core/property/ResourceExistsPropertyDefiner_setResource_2_SBDTest.class";
        definer.setResource(existingResource);

        // start the definer to initialise internal state
        ((LifeCycle) definer).start();
        try {
            String value = definer.getPropertyValue();
            assertEquals("true", value);
        } finally {
            ((LifeCycle) definer).stop();
        }

        // --- Test with a non‑existing resource ---
        ResourceExistsPropertyDefiner definer2 = new ResourceExistsPropertyDefiner();
        String nonExistingResource = "/this/resource/does/not/exist.xyz";
        definer2.setResource(nonExistingResource);
        ((LifeCycle) definer2).start();
        try {
            String value = definer2.getPropertyValue();
            assertEquals("false", value);
        } finally {
            ((LifeCycle) definer2).stop();
        }
    }
}
