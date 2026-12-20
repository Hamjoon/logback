package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OptionHelper#setSystemProperty(ContextAware, String, String)}.
 *
 * The current implementation of {@code OptionHelper#setSystemProperty} throws a
 * {@link NullPointerException} when the key (or the value) is {@code null}.
 * The test has been adapted to reflect this behaviour.
 */
public class OptionHelper_setSystemProperty_12_STest {

    @Test
    public void testSetSystemProperty_normalCase() {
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
    }

    @Test
    public void testSetSystemProperty_nullKey() {
        // ---------- null key ----------
        ContextAware nullKeyCtx = Mockito.mock(ContextAware.class);
        String someValue = "someValue";

        // clear any previous property that might interfere
        System.clearProperty("optHelper.test.nullKey");

        try {
            OptionHelper.setSystemProperty(nullKeyCtx, null, someValue);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException npe) {
            // expected – verify the message (optional, depends on implementation)
            assertTrue(npe.getMessage().contains("key"));
        }

        // verify that no error was added to the context (the method never reached that point)
        Mockito.verify(nullKeyCtx, Mockito.never()).addError(Mockito.anyString());
        // property must not be set
        assertNull(System.getProperty("optHelper.test.nullKey"));
    }

    @Test
    public void testSetSystemProperty_nullValue() {
        // ---------- null value ----------
        ContextAware nullValueCtx = Mockito.mock(ContextAware.class);
        String nullValueKey = "optHelper.test.nullValue.key";

        // ensure the key is not present before the call
        System.clearProperty(nullValueKey);

        try {
            OptionHelper.setSystemProperty(nullValueCtx, nullValueKey, null);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException npe) {
            // expected – verify the message (optional)
            assertTrue(npe.getMessage().contains("value"));
        }

        // verify that no error was added to the context (the method never reached that point)
        Mockito.verify(nullValueCtx, Mockito.never()).addError(Mockito.anyString());
        // property must not be set
        assertNull(System.getProperty(nullValueKey));
    }
}
