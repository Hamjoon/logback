package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_substVars_5_SDTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange – a mock PropertyContainer
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        // property "name" is defined, "path" is not
        Mockito.when(pc.getProperty("name")).thenReturn("World");
        Mockito.when(pc.getProperty("path")).thenReturn(null);
        Mockito.when(pc.getProperty("missing")).thenReturn(null);

        // 1. Simple substitution
        String simple = OptionHelper.substVars("Hello ${name}!", pc);
        assertEquals("Hello World!", simple);

        // 2. Default value when property is missing
        String withDefault = OptionHelper.substVars("Path ${path:-/default}", pc);
        assertEquals("Path /default", withDefault);

        // 3. Missing property without a default should raise ScanException
        try {
            OptionHelper.substVars("Missing ${missing}", pc);
            fail("Expected ScanException for unresolved variable without default");
        } catch (ScanException e) {
            // expected – verify the message contains the unresolved key
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("missing"));
        }
    }
}
