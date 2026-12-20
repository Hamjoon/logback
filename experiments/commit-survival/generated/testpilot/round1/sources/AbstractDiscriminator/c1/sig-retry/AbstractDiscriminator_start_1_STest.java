package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractDiscriminator#start()}.
 */
public class AbstractDiscriminator_start_1_STest {

    /**
     * A minimal concrete implementation of {@link AbstractDiscriminator}
     * required for testing the {@code start()} method.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {

        private String key;   // store the discriminator key

        @Override
        public String getDiscriminatingValue(Object event) {
            return "dummy";
        }

        // -----------------------------------------------------------------
        // The Discriminator interface declares getKey()/setKey().  They are
        // not implemented by AbstractDiscriminator, so we provide simple
        // implementations here.
        // -----------------------------------------------------------------
        @Override
        public String getKey() {
            return key;
        }

        @Override
        public void setKey(String key) {
            this.key = key;
        }
    }

    @Test
    public void testStart() {
        // ------------------------------------------------------------
        // 1. When a key is supplied, start() should mark the discriminator
        //    as started and must not log an error.
        // ------------------------------------------------------------
        TestDiscriminator withKey = new TestDiscriminator();
        withKey.setKey("myKey");
        withKey.start();
        assertTrue("Discriminator should be started when a key is set", withKey.isStarted());

        // ------------------------------------------------------------
        // 2. When no key is supplied, start() must NOT mark the discriminator
        //    as started and must log an error about the missing key.
        // ------------------------------------------------------------
        // 2a. Verify the started flag is false.
        TestDiscriminator withoutKey = new TestDiscriminator();
        withoutKey.start();
        assertFalse("Discriminator must not be started when key is null", withoutKey.isStarted());

        // 2b. Verify that an error message containing the word 'key' is added.
        //     We use a spy to capture the protected addError call.
        TestDiscriminator spy = Mockito.spy(new TestDiscriminator());
        spy.start(); // key is still null
        Mockito.verify(spy, Mockito.times(1))
               .addError(Mockito.matches(".*key.*"));
    }
}
