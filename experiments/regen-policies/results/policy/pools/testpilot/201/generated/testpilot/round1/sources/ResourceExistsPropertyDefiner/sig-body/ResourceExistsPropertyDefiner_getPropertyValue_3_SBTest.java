package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() {
        // -----------------------------------------------------------------
        // 1. When the "resource" property is not set, the method should add an
        //    error and return null.
        // -----------------------------------------------------------------
        ResourceExistsPropertyDefiner undef = new ResourceExistsPropertyDefiner();
        undef.setResource(null);                     // resourceStr == null
        assertNull("Expected null when resource is not set", undef.getPropertyValue());

        // -----------------------------------------------------------------
        // 2. When the resource exists, the method must return "true".
        //    When the resource does NOT exist, it must return "false".
        //    We mock Loader.getResourceBySelfClassLoader() to control the
        //    outcome without touching the real class‑path.
        // -----------------------------------------------------------------
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            // a) Simulate an existing resource
            URL dummyUrl = new URL("file:/dummy");
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader("exists.txt"))
                      .thenReturn(dummyUrl);

            ResourceExistsPropertyDefiner existsDef = new ResourceExistsPropertyDefiner();
            existsDef.setResource("exists.txt");
            assertEquals("true", existsDef.getPropertyValue());

            // b) Simulate a missing resource
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader("missing.txt"))
                      .thenReturn(null);

            ResourceExistsPropertyDefiner missingDef = new ResourceExistsPropertyDefiner();
            missingDef.setResource("missing.txt");
            assertEquals("false", missingDef.getPropertyValue());
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }
}
