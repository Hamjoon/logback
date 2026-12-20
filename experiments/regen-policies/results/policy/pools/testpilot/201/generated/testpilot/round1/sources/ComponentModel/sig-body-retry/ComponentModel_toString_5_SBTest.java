package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a ComponentModel and set its fields via the public setters
        ComponentModel model = new ComponentModel();

        // Use reflection to invoke the setters – this works even if the methods are not
        // directly visible at compile time (e.g., when the library version changes).
        invokeSetter(model, "setTag", "myTag");
        invokeSetter(model, "setClassName", "my.ClassName");
        invokeSetter(model, "setBodyText", "some body text");

        // Act: invoke toString()
        String result = model.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "ComponentModel [tag=myTag, className=my.ClassName, bodyText=some body text]";
        assertEquals("ComponentModel.toString() did not produce the expected output", expected, result);
    }

    /**
     * Helper that invokes a single‑argument setter on the given object.
     *
     * @param target     the object whose setter should be called
     * @param methodName the name of the setter method (e.g. "setTag")
     * @param value      the value to pass to the setter
     * @throws Exception if the method cannot be found or invoked
     */
    private void invokeSetter(Object target, String methodName, String value) throws Exception {
        try {
            target.getClass()
                  .getMethod(methodName, String.class)
                  .invoke(target, value);
        } catch (NoSuchMethodException e) {
            fail("Expected setter method '" + methodName + "' not found in " + target.getClass().getName());
        }
    }
}
