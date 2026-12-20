package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_append_2_SBTest {

    /**
     * Verify the core logic of {@link SMTPAppenderBase#append(Object)} when
     * <ul>
     *   <li>entry conditions are satisfied,</li>
     *   <li>the discriminator returns a key,</li>
     *   <li>the event evaluator evaluates to {@code true}, and</li>
     *   <li>synchronous sending is configured.</li>
     * </ul>
     * The test checks that:
     * <ol>
     *   <li>the event is added to the cyclic buffer,</li>
     *   <li>the buffer is cloned and passed to {@code sendBuffer},</li>
     *   <li>the original buffer is cleared after sending, and</li>
     *   <li>no asynchronous work is scheduled.</li>
     * </ol>
     */
    @Test
    public void testAppend() {
        // -----------------------------------------------------------------
        // 1. Build a concrete SMTPAppenderBase instance that records calls.
        // -----------------------------------------------------------------
        class TestAppender extends SMTPAppenderBase<String> {
            boolean sendBufferCalled = false;
            CyclicBuffer<String> sentBuffer = null;
            String sentEvent = null;

            @Override
            protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
                // Default behaviour: add the event to the cyclic buffer.
                cb.add(eventObject);
            }

            @Override
            protected void sendBuffer(CyclicBuffer<String> cb, String eventObject) {
                sendBufferCalled = true;
                sentBuffer = cb;
                sentEvent = eventObject;
            }

            // SMTPAppenderBase requires a concrete PatternLayoutEncoder factory.
            @Override
            protected PatternLayoutEncoder makeNewToPatternLayout(String pattern) {
                // For the purpose of this test the encoder is never used,
                // so we can safely return null.
                return null;
            }
        }

        // -----------------------------------------------------------------
        // 2. Prepare the supporting infrastructure (context, discriminator,
        //    evaluator, tracker, etc.).
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Context (required for internal logging and executor service)
        appender.setContext(new ContextBase());

        // Name (used only for informational messages)
        appender.setName("TEST");

        // Discriminator – simple implementation that always returns the same key.
        class ConstantDiscriminator implements Discriminator<String> {
            @Override public String getDiscriminatingValue(String event) { return "default"; }
            @Override public String getKey() { return "testKey"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        }
        ConstantDiscriminator discriminator = new ConstantDiscriminator();
        appender.setDiscriminator(discriminator);

        // Event evaluator – mock that always returns true.
        @SuppressWarnings("unchecked")
        EventEvaluator<String> evaluator = (EventEvaluator<String>) Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.anyString())).thenReturn(true);
        // In the current Logback API the method is called setEvaluator().
        appender.setEvaluator(evaluator);

        // Use the default (synchronous) sending mode.
        appender.setAsynchronousSending(false);

        // Initialise the internal tracker.
        appender.start(); // triggers internal initialisation

        // -----------------------------------------------------------------
        // 3. Execute the method under test.
        // -----------------------------------------------------------------
        String testEvent = "TEST-EVENT";
        appender.append(testEvent);

        // -----------------------------------------------------------------
        // 4. Verify the expected interactions and state.
        // -----------------------------------------------------------------
        // a) sendBuffer must have been called and must contain the event.
        assertTrue("sendBuffer must have been called", appender.sendBufferCalled);
        assertNotNull("sent buffer must not be null", appender.sentBuffer);
        assertEquals("sent buffer must contain exactly one event", 1, appender.sentBuffer.length());
        assertEquals("sent buffer must contain the original event", testEvent, appender.sentBuffer.get(0));

        // b) The original buffer must have been cleared after cloning.
        CyclicBufferTracker<String> tracker = appender.getCyclicBufferTracker();
        String key = discriminator.getDiscriminatingValue(testEvent);
        CyclicBuffer<String> original = tracker.getOrCreate(key, System.currentTimeMillis());
        assertEquals("original buffer must be empty after append", 0, original.length());

        // c) No asynchronous future should have been created.
        // The future field is protected; we access it via reflection.
        try {
            java.lang.reflect.Field f = SMTPAppenderBase.class.getDeclaredField("asynchronousSendingFuture");
            f.setAccessible(true);
            Object future = f.get(appender);
            assertNull("asynchronousSendingFuture must be null for synchronous mode", future);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking asynchronousSendingFuture: " + e);
        }

        // d) The evaluator was indeed consulted.
        Mockito.verify(evaluator, Mockito.times(1)).evaluate(testEvent);
    }
}
