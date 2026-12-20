package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.InsertFromJNDIModel
// public String getAs()
public class InsertFromJNDIModel_getAs_5_STest {

    @Test
    public void testGetAs() {
        // Create a fresh instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // 1. Verify the default state – getAs() should return null when nothing is set
        assertThat("Default getAs() should be null", model.getAs(), Matchers.nullValue());

        // 2. Set a value using the presumed setter and verify that getAs() returns it
        String expected = "myVariable";
        // The model is expected to have a setter named setAs(String)
        model.setAs(expected);

        // Verify via Hamcrest matcher
        assertThat("After setAs(), getAs() should return the assigned value",
                model.getAs(), Matchers.is(expected));

        // Verify via classic JUnit assertion as an extra safety net
        assertEquals("The value returned by getAs() must match the one set via setAs()", expected, model.getAs());
    }
}
