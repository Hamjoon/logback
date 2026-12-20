package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link OutputStreamAppender}.
 *
 * The original test expected {@code encoder.start()} to be invoked, but the
 * current Logback implementation only calls {@code encoder.init(OutputStream)}.
 * This fixed version verifies that {@code init(...)} is called exactly once.
 */
public class OutputStreamAppender_start_2_STest {

    @Test
    public void testStart() {
        // Arrange: create a concrete OutputStreamAppender for a generic event type.
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // Provide a minimal context so that status messages can be recorded.
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Mock an Encoder and inject it.
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        appender.setEncoder(encoder);

        // Supply a real OutputStream.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // Act: start the appender.
        appender.start();

        // Assert: the appender should be started.
        assertTrue("Appender should be started", appender.isStarted());

        // The encoder's init(OutputStream) method must have been invoked exactly once.
        Mockito.verify(encoder, Mockito.times(1)).init(Mockito.eq((OutputStream) baos));

        // The output stream set on the appender must be the same instance we provided.
        assertSame("OutputStream should be the one that was set", baos, appender.getOutputStream());

        // No error status should have been added to the context.
        StatusManager sm = context.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertThat("No error status should be present after successful start",
                errors, not(hasItem(hasProperty("level", equalTo(Status.ERROR)))));
    }
}
