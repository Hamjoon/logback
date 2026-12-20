package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractDiscriminator#start()}.
 */
public class AbstractDiscriminator_start_1_STest {

    /**
     * Minimal concrete implementation needed for testing the abstract class.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<Object> {

        private String key;

        @Override
        public String getDiscriminatingValue(Object event) {
            return null;
        }

        // -----------------------------------------------------------------
        // The Discriminator interface (implemented by AbstractDiscriminator)
        // declares getKey()/setKey().  AbstractDiscriminator does not provide
        // an implementation, so we supply it here.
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
        // -----------------------------------------------------------------
        // Scenario 1: key is set – start() should mark the discriminator as started.
        // -----------------------------------------------------------------
        TestDiscriminator discWithKey = new TestDiscriminator();

        // mock a Context to avoid NPEs inside ContextAwareBase when it tries to log.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        discWithKey.setContext(mockContext);

        discWithKey.setKey("myKey");
        discWithKey.start();

        assertTrue("Discriminator should be started when a key is provided", discWithKey.isStarted());
        // No error should have been logged.
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.<Status>any());

        // -----------------------------------------------------------------
        // Scenario 2: key is NOT set – start() should NOT mark the discriminator as started
        // and should log an error.
        // -----------------------------------------------------------------
        TestDiscriminator discWithoutKey = Mockito.spy(new TestDiscriminator());
        discWithoutKey.setContext(mockContext); // reuse the same mocked context

        discWithoutKey.start();

        assertFalse("Discriminator should NOT be started when key is missing", discWithoutKey.isStarted());
        // Verify that an error was added via the protected addError method.
        Mockito.verify(discWithoutKey).addError(Mockito.matches(".*key.*"));
        // Also verify that the status manager received a status entry.
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).add(Mockito.<Status>any());
    }
}
