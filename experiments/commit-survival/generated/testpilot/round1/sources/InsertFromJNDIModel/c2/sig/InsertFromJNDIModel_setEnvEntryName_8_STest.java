package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link InsertFromJNDIModel#setEnvEntryName(String)}.
 */
public class InsertFromJNDIModel_setEnvEntryName_8_STest {

    @Test
    public void testSetEnvEntryName() {
        // Arrange: create a fresh model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act & Assert: set a non‑null value and verify it is stored correctly
        String firstValue = "java:comp/env/jdbc/MyDataSource";
        model.setEnvEntryName(firstValue);
        // The model should expose the same value via its getter
        assertThat("envEntryName should match the value just set", 
                   model.getEnvEntryName(), 
                   Matchers.is(firstValue));

        // Act & Assert: set a null value and verify the getter reflects the change
        model.setEnvEntryName(null);
        assertThat("envEntryName should become null after setting null", 
                   model.getEnvEntryName(), 
                   Matchers.nullValue());
    }
}
