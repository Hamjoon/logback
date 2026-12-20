package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NamedComponentModel#toString()}.
 */
public class NamedComponentModel_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a NamedComponentModel with a name and a mocked component
        NamedComponentModel model = new NamedComponentModel();
        model.setName("testName");

        ComponentModel mockedComponent = Mockito.mock(ComponentModel.class);
        Mockito.when(mockedComponent.toString()).thenReturn("MockComponent");
        // The current Logback API uses setComponentModel to assign the component
        model.setComponentModel(mockedComponent);

        // Act: invoke toString()
        String result = model.toString();

        // Assert: result is non‑null and contains both the name and the component's string representation
        assertNotNull("toString() should not return null", result);
        assertThat("toString() should contain the component name", result,
                Matchers.containsString("testName"));
        assertThat("toString() should contain the component's toString()", result,
                Matchers.containsString("MockComponent"));
    }
}
