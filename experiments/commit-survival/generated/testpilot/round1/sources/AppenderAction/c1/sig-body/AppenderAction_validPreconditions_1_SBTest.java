package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code validPreconditions} method of {@link AppenderAction}.
 * The test creates a concrete subclass that exposes the method publicly and
 * verifies both a successful validation and a failure when required attributes
 * are missing.
 */
public class AppenderAction_validPreconditions_1_SBTest {

    /**
     * Concrete subclass exposing the protected {@code validPreconditions} method.
     */
    private static class TestableAppenderAction extends AppenderAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                       String name,
                                       Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Arrange – common objects
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        TestableAppenderAction action = new TestableAppenderAction();

        // --------------------------------------------------------------------
        // Scenario 1 – both required attributes are present and valid
        // --------------------------------------------------------------------
        Attributes okAttrs = Mockito.mock(Attributes.class);
        // a real Logback appender class that can be loaded
        Mockito.when(okAttrs.getValue("class"))
               .thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(okAttrs.getValue("name"))
               .thenReturn("myConsoleAppender");

        boolean okResult = action.callValidPreconditions(ic, "appender", okAttrs);
        assertThat("validPreconditions should return true when class and name are valid",
                   okResult, is(true));

        // --------------------------------------------------------------------
        // Scenario 2 – missing 'class' attribute (should be invalid)
        // --------------------------------------------------------------------
        Attributes missingClassAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingClassAttrs.getValue("class"))
               .thenReturn(null);                     // class attribute absent
        Mockito.when(missingClassAttrs.getValue("name"))
               .thenReturn("myConsoleAppender");      // name is present

        boolean missingClassResult = action.callValidPreconditions(ic, "appender", missingClassAttrs);
        assertThat("validPreconditions should return false when the 'class' attribute is missing",
                   missingClassResult, is(false));

        // --------------------------------------------------------------------
        // Scenario 3 – missing 'name' attribute (should be invalid)
        // --------------------------------------------------------------------
        Attributes missingNameAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingNameAttrs.getValue("class"))
               .thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(missingNameAttrs.getValue("name"))
               .thenReturn(null);                     // name attribute absent

        boolean missingNameResult = action.callValidPreconditions(ic, "appender", missingNameAttrs);
        assertThat("validPreconditions should return false when the 'name' attribute is missing",
                   missingNameResult, is(false));
    }
}
