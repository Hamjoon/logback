package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create an original instance and give it a distinct state
        NamedComponentModel original = new NamedComponentModel();
        original.setName("original-name");

        // Invoke the protected method (accessible because the test is in the same package)
        NamedComponentModel copy = original.makeNewInstance();

        // The returned object should be a new instance, not the same reference
        assertNotSame("makeNewInstance should return a new object", original, copy);

        // It should be of the same type
        assertThat(copy, instanceOf(NamedComponentModel.class));

        // The new instance should have its fields reset to defaults (name should be null)
        assertNull("The name of the new instance should be null", copy.getName());
    }
}
