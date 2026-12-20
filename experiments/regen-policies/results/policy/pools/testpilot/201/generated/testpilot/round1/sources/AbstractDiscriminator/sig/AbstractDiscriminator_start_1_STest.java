package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentMatchers;

/**
 * Tests for {@link AbstractDiscriminator#start()}.
 */
public class AbstractDiscriminator_start_1_STest {

    // Minimal concrete implementation required for testing the abstract class.
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object event) {
            return null;
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // Scenario 1: a proper key is supplied – start should succeed.
        // -------------------------------------------------
        TestDiscriminator discWithKey = new TestDiscriminator();
        TestDiscriminator spyWithKey = spy(discWithKey);
        spyWithKey.setKey("myKey");               // set a valid key
        spyWithKey.start();                       // invoke the method under test

        assertTrue("Discriminator should be started when key is set", spyWithKey.isStarted());
        // No error should have been logged.
        verify(spyWithKey, never()).addError(ArgumentMatchers.anyString());

        // -------------------------------------------------
        // Scenario 2: no key is supplied – start should fail and log an error.
        // -------------------------------------------------
        TestDiscriminator discWithoutKey = new TestDiscriminator();
        TestDiscriminator spyWithoutKey = spy(discWithoutKey);
        // Do NOT set a key.
        spyWithoutKey.start();

        assertFalse("Discriminator should NOT be started when key is missing", spyWithoutKey.isStarted());
        // An error containing the word 'key' must have been added.
        verify(spyWithoutKey, times(1)).addError(ArgumentMatchers.contains("key"));
    }
}
