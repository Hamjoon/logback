package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_getAs_5_SBTest {

    @Test
    public void testGetAs() throws Exception {
        // Create a fresh instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Verify the default value is null
        assertThat("Default value of getAs() should be null", model.getAs(), Matchers.nullValue());

        // Use reflection to set the private 'as' field
        Field asField = InsertFromJNDIModel.class.getDeclaredField("as");
        asField.setAccessible(true);
        String expected = "sampleValue";
        asField.set(model, expected);

        // Verify that getAs() returns the value we set
        assertThat("getAs() should return the value assigned to the 'as' field",
                model.getAs(), Matchers.is(expected));
    }
}
