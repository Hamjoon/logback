package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link InsertFromJNDIModel#getAs()}.
 */
public class InsertFromJNDIModel_getAs_5_STest {

    @Test
    public void testGetAs() {
        // Create a fresh model instance – the "as" attribute should be unset (null) by default.
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("The default value of 'as' should be null", model.getAs());

        // Define a concrete value and assign it via the setter.
        String expected = "myVariableName";
        model.setAs(expected);

        // Verify that the getter returns exactly the value that was set.
        assertEquals("The getter should return the value set by setAs()", expected, model.getAs());

        // Additionally, demonstrate Hamcrest style assertion for completeness.
        assertThat("Hamcrest matcher should also confirm the value", model.getAs(),
                Matchers.is(expected));
    }
}
