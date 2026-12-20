package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class OptionHelper_setSystemProperty_12_STest {

    @Test
    public void testSetSystemProperty() {
        // -------------------------------------------------
        // 1. Normal case – property should be set and no error reported
        // -------------------------------------------------
        ContextAware normalAware = mock(ContextAware.class);
        String normalKey = "optHelper.test.key";
        String normalValue = "optHelperTestValue";

        // make sure the property is not present before the call
        System.clearProperty(normalKey);
        assertNull(System.getProperty(normalKey));

        OptionHelper.setSystemProperty(normalAware, normalKey, normalValue);

        // property must be set
        assertEquals(normalValue, System.getProperty(normalKey));
        // no error should have been added to the ContextAware
        verify(normalAware, never()).addError(anyString());

        // clean up
        System.clearProperty(normalKey);

        // -------------------------------------------------
        // 2. Null key – an error must be reported and no property set
        // -------------------------------------------------
        ContextAware nullKeyAware = mock(ContextAware.class);
        String someValue = "someValue";

        OptionHelper.setSystemProperty(nullKeyAware, null, someValue);

        // verify that an error containing the word "key" was added
        verify(nullKeyAware, times(1)).addError(argThat(containsString("key")));
        // ensure that no property was inadvertently created
        // (there is no sensible property name when key is null, just check that nothing threw)
        // nothing to assert here beyond the error verification

        // -------------------------------------------------
        // 3. Null value – an error must be reported and property not set
        // -------------------------------------------------
        ContextAware nullValueAware = mock(ContextAware.class);
        String nullValueKey = "optHelper.nullValue.key";

        // make sure the property is not present before the call
        System.clearProperty(nullValueKey);
        assertNull(System.getProperty(nullValueKey));

        OptionHelper.setSystemProperty(nullValueAware, nullValueKey, null);

        // verify that an error containing the word "value" was added
        verify(nullValueAware, times(1)).addError(argThat(containsString("value")));
        // property must remain unset
        assertNull(System.getProperty(nullValueKey));

        // clean up any leftover property (should be none)
        System.clearProperty(nullValueKey);
    }
}
