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
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // initial state should be null
        assertNull("Initial envEntryName should be null", model.getEnvEntryName());

        // set a non‑null value and verify
        String firstName = "java:comp/env/firstEntry";
        model.setEnvEntryName(firstName);
        assertThat("envEntryName should be set to firstName", model.getEnvEntryName(),
                Matchers.is(firstName));

        // change the value and verify the update
        String secondName = "java:comp/env/secondEntry";
        model.setEnvEntryName(secondName);
        assertThat("envEntryName should be updated to secondName", model.getEnvEntryName(),
                Matchers.is(secondName));

        // set to null and verify that the field can hold null
        model.setEnvEntryName(null);
        assertNull("envEntryName should be null after setting null", model.getEnvEntryName());
    }
}
