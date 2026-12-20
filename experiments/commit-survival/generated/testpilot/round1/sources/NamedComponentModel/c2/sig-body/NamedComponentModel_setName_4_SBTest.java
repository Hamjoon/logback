package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NamedComponentModel_setName_4_SBTest {

    @Test
    public void testSetName() {
        // Arrange
        NamedComponentModel model = new NamedComponentModel();
        String expectedName = "testComponent";

        // Act
        model.setName(expectedName);

        // Assert
        assertEquals("The name should be set correctly", expectedName, model.getName());
    }
}
