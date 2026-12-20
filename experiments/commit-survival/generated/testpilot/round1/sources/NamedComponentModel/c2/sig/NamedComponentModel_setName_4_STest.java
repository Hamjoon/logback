package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_setName_4_STest {

    @Test
    public void testSetName() {
        // NamedComponentModel is abstract, so we create an anonymous concrete subclass.
        NamedComponentModel model = new NamedComponentModel() {};

        String expectedName = "myComponent";
        model.setName(expectedName);

        // Verify that the name was stored correctly.
        assertEquals("The name set via setName should be returned by getName", expectedName, model.getName());
    }
}
