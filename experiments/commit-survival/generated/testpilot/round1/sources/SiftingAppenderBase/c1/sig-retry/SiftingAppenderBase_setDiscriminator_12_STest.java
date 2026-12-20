package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SiftingAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SiftingAppenderBase_setDiscriminator_12_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that can be instantiated
     * for testing purposes. The {@code buildAppender} method simply returns a no‑op appender.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        @Override
        protected Appender<String> buildAppender(String discriminatingValue) {
            // Return a dummy appender that does nothing.
            return new AppenderBase<String>() {
                @Override
                protected void append(String eventObject) {
                    // no‑op
                }
            };
        }

        /**
         * Required abstract method from {@link SiftingAppenderBase}. For the purpose of this test
         * we simply return {@code false} indicating that the event does not mark the end of life.
         */
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }
    }

    @Test
    public void testSetDiscriminator() {
        // Arrange: create the sifting appender and two mock discriminators.
        TestSiftingAppender appender = new TestSiftingAppender();

        @SuppressWarnings("unchecked")
        Discriminator<String> firstDiscriminator = Mockito.mock(Discriminator.class);
        @SuppressWarnings("unchecked")
        Discriminator<String> secondDiscriminator = Mockito.mock(Discriminator.class);

        // Act & Assert: initially the discriminator should be null.
        assertThat(appender.getDiscriminator(), is(nullValue()));

        // Set the first discriminator and verify it is stored.
        appender.setDiscriminator(firstDiscriminator);
        assertThat(appender.getDiscriminator(), is(sameInstance(firstDiscriminator)));

        // Replace it with a second discriminator and verify the change.
        appender.setDiscriminator(secondDiscriminator);
        assertThat(appender.getDiscriminator(), is(sameInstance(secondDiscriminator)));

        // Finally, set it to null and verify that the getter reflects the null assignment.
        appender.setDiscriminator(null);
        assertThat(appender.getDiscriminator(), is(nullValue()));
    }
}
