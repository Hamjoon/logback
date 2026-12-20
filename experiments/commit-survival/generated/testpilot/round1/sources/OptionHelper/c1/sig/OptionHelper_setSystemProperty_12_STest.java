package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#setSystemProperty(ContextAware, String, String)}.
 */
public class OptionHelper_setSystemProperty_12_STest {

    @Test
    public void testSetSystemProperty() {
        // ---------- normal case ----------
        ContextAware normalCtx = Mockito.mock(ContextAware.class);
        String normalKey = "optHelper.test.normal.key";
        String normalValue = "normalValue";

        // make sure the property is not present before the call
        System.clearProperty(normalKey);
        OptionHelper.setSystemProperty(normalCtx, normalKey, normalValue);

        // property should be set
        assertEquals(normalValue, System.getProperty(normalKey));
        // no error should have been reported
        Mockito.verify(normalCtx, Mockito.never()).addError(Mockito.anyString());

        // ---------- null key ----------
        ContextAware nullKeyCtx = Mockito.mock(ContextAware.class);
        String someValue = "someValue";

        // clear any previous property that might interfere
        System.clearProperty("optHelper.test.nullKey");
        OptionHelper.setSystemProperty(nullKeyCtx, null, someValue);

        // verify that an appropriate error was added
        Mockito.verify(nullKeyCtx).addError("null key");
        // property must not be set
        assertNull(System.getProperty("optHelper.test.nullKey"));

        // ---------- null value ----------
        ContextAware nullValueCtx = Mockito.mock(ContextAware.class);
        String nullValueKey = "optHelper.test.nullValue.key";

        // ensure the key is not present before the call
        System.clearProperty(nullValueKey);
        OptionHelper.setSystemProperty(nullValueCtx, nullValueKey, null);

        // verify that an appropriate error was added (message contains the key)
        Mockito.verify(nullValueCtx).addError(Mockito.matches("null value for key .*"));
        // property must not be set
        assertNull(System.getProperty(nullValueKey));
    }
}
