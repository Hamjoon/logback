package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class InsertFromJNDIModel_getEnvEntryName_7_SBTest {

    @Test
    public void testGetEnvEntryName() throws Exception {
        // Arrange: create model and inject a known value into the private field
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        java.lang.reflect.Field envEntryNameField = InsertFromJNDIModel.class
                .getDeclaredField("envEntryName");
        envEntryNameField.setAccessible(true);
        String expected = "java:comp/env/jdbc/MyDataSource";
        envEntryNameField.set(model, expected);

        // Act: retrieve the value via the public getter
        String actual = model.getEnvEntryName();

        // Assert: the getter returns exactly the value we injected
        assertEquals("Getter should return the value set via reflection", expected, actual);
        // Additional Hamcrest style assertion for completeness
        assertThat(actual, Matchers.is(expected));
    }
}
