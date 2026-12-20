package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class IncludeModel_setResource_8_SBTest {

    @Test
    public void testSetResource() {
        IncludeModel model = new IncludeModel();

        // normal non‑null value
        String resourcePath = "classpath:my-config.xml";
        model.setResource(resourcePath);
        assertEquals("The resource should be set to the provided string", resourcePath, model.getResource());

        // null value
        model.setResource(null);
        assertNull("The resource should become null after setting null", model.getResource());

        // empty string
        model.setResource("");
        assertThat("The resource should be an empty string after setting \"\"",
                model.getResource(), Matchers.isEmptyString());
    }
}
