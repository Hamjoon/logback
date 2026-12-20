package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_append_10_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that uses a simple
     * {@link Discriminator} returning the event string itself as the discriminating value.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final Discriminator<String> discriminator;
        private final Map<String, Appender<String>> createdAppenders = new HashMap<>();

        TestSiftingAppender(Discriminator<String> discriminator) {
            this.discriminator = discriminator;
        }

        @Override
        public Discriminator<String> getDiscriminator() {
            return discriminator;
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Create a mock appender for each distinct discriminating value.
            @SuppressWarnings("unchecked")
            Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);
            // The mock must be started so that SiftingAppenderBase does not reject it.
            when(mockAppender.isStarted()).thenReturn(true);
            createdAppenders.put(discriminatingValue, mockAppender);
            return mockAppender;
        }

        /**
         * The base class asks whether a particular event marks the end of the life‑cycle of the
         * associated appender. For the purpose of this test we never want an appender to be
         * removed, so we simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        /** Helper to retrieve the mock appender created for a given key. */
        Appender<String> getMockAppender(String key) {
            return createdAppenders.get(key);
        }
    }

    @Test
    public void testAppend() {
        // Discriminator that simply returns the event string itself.
        Discriminator<String> discriminator = new Discriminator<String>() {
            @Override
            public String getDiscriminatingValue(String event) {
                return event;
            }

            @Override
            public void start() { }

            @Override
            public void stop() { }

            @Override
            public boolean isStarted() { return true; }

            @Override
            public String getKey() { return "testKey"; }
        };

        // Instantiate the concrete sifting appender and give it a context.
        TestSiftingAppender siftingAppender = new TestSiftingAppender(discriminator);
        siftingAppender.setContext(new ContextBase());
        siftingAppender.start();

        // First event – should cause creation of a mock appender for key "A".
        String eventA = "A";
        siftingAppender.append(eventA);
        Appender<String> mockA = siftingAppender.getMockAppender(eventA);
        assertNotNull("Appender for key 'A' should have been created", mockA);
        verify(mockA, times(1)).doAppend(eventA);

        // Second event with the same discriminating value – should reuse the same mock.
        siftingAppender.append(eventA);
        verify(mockA, times(2)).doAppend(eventA); // total two invocations now.

        // Third event with a different discriminating value – new mock should be created.
        String eventB = "B";
        siftingAppender.append(eventB);
        Appender<String> mockB = siftingAppender.getMockAppender(eventB);
        assertNotNull("Appender for key 'B' should have been created", mockB);
        verify(mockB, times(1)).doAppend(eventB);

        // Ensure the mock for 'A' was not invoked again when processing 'B'.
        verify(mockA, times(2)).doAppend(eventA);
    }
}
