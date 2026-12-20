package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class OptionHelper_substVars_5_SBTest {

    @Test
    public void testSubstVars() throws Exception {
        // Arrange: mock a PropertyContainer that knows about "myVar"
        PropertyContainer pc = Mockito.mock(PropertyContainer.class);
        Mockito.when(pc.getProperty("myVar")).thenReturn("myValue");

        // 1. Simple substitution
        String input1 = "prefix-${myVar}-suffix";
        String expected1 = "prefix-myValue-suffix";
        String actual1 = OptionHelper.substVars(input1, pc);
        assertEquals(expected1, actual1);

        // 2. Substitution with default value when the property is missing
        String input2 = "${missingVar:-defaultValue}";
        String expected2 = "defaultValue";
        String actual2 = OptionHelper.substVars(input2, pc);
        assertEquals(expected2, actual2);

        // 3. Missing property without a default should raise IllegalArgumentException
        String input3 = "${missingVar}";
        try {
            OptionHelper.substVars(input3, pc);
            fail("Expected IllegalArgumentException to be thrown for missing property without default");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing property name
            assertThat(e.getMessage(), containsString("missingVar"));
        }
    }
}
