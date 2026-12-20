package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_isInvalidAttribute_6_STest {

    @Test
    public void testIsInvalidAttribute() {
        // Arrange
        PreconditionValidator validator = new PreconditionValidator();

        // Act & Assert
        // Valid attribute names defined by JoranConstants should be reported as NOT invalid (i.e., false)
        assertThat("Attribute \"if\" should be valid",
                validator.isInvalidAttribute(JoranConstants.IF_ATTRIBUTE), is(false));

        assertThat("Attribute \"unless\" should be valid",
                validator.isInvalidAttribute(JoranConstants.UNLESS_ATTRIBUTE), is(false));

        // Any other attribute name should be reported as invalid (i.e., true)
        assertThat("Attribute \"foo\" should be invalid",
                validator.isInvalidAttribute("foo"), is(true));

        assertThat("Attribute \"condition\" should be invalid",
                validator.isInvalidAttribute("condition"), is(true));

        // Null or empty strings are also considered invalid
        assertThat("Null attribute should be invalid",
                validator.isInvalidAttribute(null), is(true));

        assertThat("Empty attribute should be invalid",
                validator.isInvalidAttribute(""), is(true));
    }
}
