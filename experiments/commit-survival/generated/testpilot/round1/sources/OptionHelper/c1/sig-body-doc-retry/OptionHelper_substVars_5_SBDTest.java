package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#substVars(String, PropertyContainer)}.
 */
public class OptionHelper_substVars_5_SBDTest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: a mock PropertyContainer that knows one property
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("myVar")).thenReturn("myValue");
        // No property for "unknown" – default mock behavior returns null

        // Act & Assert: variable that exists is substituted
        String input1 = "prefix-${myVar}-suffix";
        String expected1 = "prefix-myValue-suffix";
        String actual1 = OptionHelper.substVars(input1, pc);
        assertEquals("Existing property should be substituted", expected1, actual1);

        // Act & Assert: variable that does NOT exist is replaced with the
        // special undefined marker used by OptionHelper (e.g. "unknown_IS_UNDEFINED")
        String input2 = "foo-${unknown}-bar";
        String expected2 = "foo-unknown_IS_UNDEFINED-bar";
        String actual2 = OptionHelper.substVars(input2, pc);
        assertEquals("Unknown property should be replaced with undefined marker", expected2, actual2);

        // Additional sanity check using Hamcrest matcher
        assertThat("Result should contain the substituted value",
                actual1, containsString("myValue"));
    }
}
