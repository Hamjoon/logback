package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SiftingAppenderBase_append_10_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase}
     * that returns a pre‑configured mock {@link Appender} from {@code buildAppender}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private final Appender<String> mockAppender;

        TestSiftingAppender(Appender<String> mockAppender) {
            this.mockAppender = mockAppender;
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue) throws Exception {
            // In a real implementation a new appender would be built based on the key.
            // For the test we simply return the supplied mock.
            return mockAppender;
        }

        /**
         * The current version of {@link SiftingAppenderBase} declares this method as abstract.
         * For the purpose of the test we can safely return {@code false} – the test does not
         * depend on the end‑of‑life semantics.
         */
        @Override
        protected boolean eventMarksEndOfLife(String discriminatingValue) {
            return false;
        }
    }

    @Test
    public void testAppend() {
        // ----- arrange -------------------------------------------------------
        // a dummy logging event
        String event = "dummy-event";

        // mock discriminator that always returns the same key
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = Mockito.mock(Discriminator.class);
        Mockito.when(discriminator.getDiscriminatingValue(event)).thenReturn("myKey");

        // mock child appender that we expect to receive the event
        @SuppressWarnings("unchecked")
        Appender<String> childAppender = Mockito.mock(Appender.class);
        // doAppend is a void method; we just need it to be callable
        Mockito.doNothing().when(childAppender).doAppend(event);

        // concrete sifting appender that will hand out the mock child appender
        TestSiftingAppender siftingAppender = new TestSiftingAppender(childAppender);
        siftingAppender.setDiscriminator(discriminator);
        // a short timeout is enough for the test; it does not affect the happy path
        siftingAppender.setTimeout(Duration.buildBySeconds(1));
        siftingAppender.start();

        // sanity check that the appender is started
        assertTrue(siftingAppender.isStarted());

        // ----- act -----------------------------------------------------------
        // AppenderBase exposes doAppend which internally calls the protected append()
        siftingAppender.doAppend(event);

        // ----- assert ---------------------------------------------------------
        // verify that the child appender received exactly one call with the same event
        Mockito.verify(childAppender, Mockito.times(1)).doAppend(event);

        // also verify that the internal map now contains the key we used
        // (the map is protected, so we use reflection to inspect it)
        try {
            java.lang.reflect.Field mapField = SiftingAppenderBase.class.getDeclaredField("appenderMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<String, Appender<String>> map =
                    (java.util.Map<String, Appender<String>>) mapField.get(siftingAppender);
            assertThat(map, hasKey("myKey"));
            assertSame(childAppender, map.get("myKey"));
        } catch (Exception e) {
            fail("Reflection on appenderMap failed: " + e);
        }
    }
}
