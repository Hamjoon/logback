package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NamedModel_setName_4_STest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh instance of NamedModel
        NamedModel model = new NamedModel();

        // Act & Assert: set a non‑null name and verify it is stored correctly
        String firstName = "myLogger";
        model.setName(firstName);
        assertThat("Name should be set to the provided non‑null value", model.getName(),
                Matchers.equalTo(firstName));

        // Act & Assert: set the name to null and verify the getter returns null
        model.setName(null);
        assertThat("Name should be null after setting null", model.getName(),
                Matchers.nullValue());
    }
}
