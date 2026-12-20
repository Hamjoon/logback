package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class OptionHelper_substVars_5_SBTest {

    @Test
    public void testSubstVars() throws ScanException {
        // Arrange: mock a PropertyContainer that supplies a few properties
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("foo")).thenReturn("bar");
        Mockito.when(pc.getProperty("missing")).thenReturn(null);
        Mockito.when(pc.getProperty("empty")).thenReturn(null);

        // Input string containing:
        //  - a defined variable ${foo}
        //  - an undefined variable ${missing} with a default value
        //  - an undefined variable ${empty} without a default (should become the placeholder string)
        String input = "prefix-${foo}-mid-${missing:-default}-tail-${empty}-end";

        // Act: perform substitution
        String result = OptionHelper.substVars(input, pc);

        // Assert: verify that all substitutions behaved as expected
        // OptionHelper substitutes undefined variables without a default with the literal
        // "empty_IS_UNDEFINED", so we expect that value in the result.
        assertEquals("prefix-bar-mid-default-tail-empty_IS_UNDEFINED-end", result);
    }
}
