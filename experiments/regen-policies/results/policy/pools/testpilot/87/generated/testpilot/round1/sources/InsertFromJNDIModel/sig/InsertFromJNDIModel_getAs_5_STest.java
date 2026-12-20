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
        // Create a fresh model instance – the default value of "as" should be null.
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertThat("Default value of as should be null", model.getAs(), Matchers.nullValue());

        // Set a concrete value and verify that the getter returns it.
        String expected = "myVariable";
        model.setAs(expected);
        assertThat("Getter should return the value set via setAs()", model.getAs(), Matchers.is(expected));
    }
}
