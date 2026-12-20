package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link ParamModel#getValue()}.
 *
 * This test verifies the default state of a newly created {@code ParamModel}
 * (the value should be {@code null}) and that the value returned by {@code getValue()}
 * matches the value previously set via {@code setValue(String)}.
 */
public class ParamModel_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a fresh instance
        ParamModel param = new ParamModel();

        // Assert default value is null
        assertThat("Default value should be null", param.getValue(), Matchers.nullValue());

        // Act: set a concrete value
        String expected = "sampleValue";
        param.setValue(expected);

        // Assert: getValue returns the value that was set
        assertThat("getValue should return the value set via setValue", param.getValue(),
                Matchers.is(expected));

        // Additional sanity check using JUnit's assertEquals
        assertEquals("Returned value should equal the expected string", expected, param.getValue());
    }
}
