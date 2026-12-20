package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class PreconditionValidator_getLocationSuffix_9_STest {

    @Test
    public void testGetLocationSuffix() throws Exception {
        // Create the validator instance
        PreconditionValidator validator = new PreconditionValidator();

        // -----------------------------------------------------------------
        // 1) When the internal 'location' field is null the suffix must be empty
        // -----------------------------------------------------------------
        // Ensure the private field 'location' is null (it is by default, but we set it explicitly)
        Field locationField = PreconditionValidator.class.getDeclaredField("location");
        locationField.setAccessible(true);
        locationField.set(validator, null);

        String suffixWhenNull = validator.getLocationSuffix();
        assertEquals("When location is null the suffix should be an empty string", "", suffixWhenNull);

        // -----------------------------------------------------------------
        // 2) When the internal 'location' field has a value the suffix must be
        //    prefixed with a single space and the word \"at\" followed by the value
        // -----------------------------------------------------------------
        String testLocation = "my-config.xml:23";
        locationField.set(validator, testLocation);

        String suffixWhenSet = validator.getLocationSuffix();
        assertEquals("When location is set the suffix should be prefixed with \" at \"",
                " at " + testLocation, suffixWhenSet);
    }
}
