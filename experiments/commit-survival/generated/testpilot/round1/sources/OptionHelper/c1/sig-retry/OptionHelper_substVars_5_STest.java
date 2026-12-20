package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class OptionHelper_substVars_5_STest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: mock a PropertyContainer with selective properties
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("foo")).thenReturn("FOO");
        Mockito.when(pc.getProperty("bar")).thenReturn(null);      // will trigger default
        Mockito.when(pc.getProperty("missing")).thenReturn(null); // no default -> error

        // Act & Assert: successful substitution with a default value
        String input = "value=${foo},default=${bar:-BAR}";
        String expected = "value=FOO,default=BAR";
        String actual = OptionHelper.substVars(input, pc);
        assertEquals(expected, actual);

        // Act & Assert: unresolved variable without a default should raise ScanException
        try {
            // Use strict mode to enforce exception on missing property
            OptionHelper.substVars("missing=${missing}", pc, true);
            fail("Expected ScanException for unresolved variable without default");
        } catch (ScanException e) {
            assertThat(e.getMessage(), Matchers.containsString("missing"));
        }
    }
}
