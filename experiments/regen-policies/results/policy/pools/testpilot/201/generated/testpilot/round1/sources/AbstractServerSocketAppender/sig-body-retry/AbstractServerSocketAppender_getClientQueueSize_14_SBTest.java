package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected Object buildEvent(Object raw) {
            // For the purpose of this test the actual event conversion is irrelevant.
            return raw;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Return a mock because the real factory is not needed for this test.
            return Mockito.mock(ServerSocketFactory.class);
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Simple identity transformer – sufficient for the test.
            return new PreSerializationTransformer<Object>() {
                @Override
                public Object transform(Object event) {
                    return event;
                }
            };
        }
    }

    @Test
    public void testGetClientQueueSize() {
        // Arrange: create a concrete appender and set a known queue size.
        TestAppender appender = new TestAppender();
        int expectedSize = 57;
        appender.setClientQueueSize(expectedSize);

        // Act: retrieve the queue size via the method under test.
        int actualSize = appender.getClientQueueSize();

        // Assert: the returned size must match the value that was set.
        assertEquals(
                "The client queue size returned by getClientQueueSize() should match the value set via setClientQueueSize().",
                expectedSize,
                actualSize);
    }
}
