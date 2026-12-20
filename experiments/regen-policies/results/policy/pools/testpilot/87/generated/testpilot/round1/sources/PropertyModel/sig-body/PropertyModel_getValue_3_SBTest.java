package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertyModel_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Create a fresh instance – the default value should be null.
        PropertyModel model = new PropertyModel();
        assertThat("Default value should be null", model.getValue(), Matchers.nullValue());

        // Set a concrete value and verify that getValue returns it.
        String expected = "myTestValue";
        model.setValue(expected);
        assertThat("getValue should return the value set via setValue", model.getValue(),
                Matchers.is(expected));

        // Change the value again to ensure the getter reflects updates.
        String another = "anotherValue";
        model.setValue(another);
        assertEquals("Getter should reflect the latest value", another, model.getValue());
    }
}
