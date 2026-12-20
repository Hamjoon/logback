package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertyModel#getValue()}.
 */
public class PropertyModel_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Arrange: create a PropertyModel and assign a known value.
        PropertyModel model = new PropertyModel();
        String expected = "expectedValue";
        model.setValue(expected);   // assumes a public setter exists

        // Act: retrieve the value via the method under test.
        String actual = model.getValue();

        // Assert: the returned value matches what was set.
        assertThat(actual, Matchers.is(expected));
    }
}
