// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.ParamModel
// protected ParamModel makeNewInstance()
public class ParamModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a ParamModel and set its properties
        ParamModel original = new ParamModel();
        original.setName("myParam");
        original.setValue("myValue");

        // Act: invoke the protected makeNewInstance method
        ParamModel newInstance = original.makeNewInstance();

        // Assert: a new instance is created and it is not the same object
        assertNotSame("makeNewInstance should return a different object", original, newInstance);
        // Assert: the new instance is of the correct type
        assertTrue("makeNewInstance should return a ParamModel", newInstance instanceof ParamModel);
        // Assert: the new instance should have default (null) property values
        assertNull("Name of the new instance should be null", newInstance.getName());
        assertNull("Value of the new instance should be null", newInstance.getValue());
    }
}
