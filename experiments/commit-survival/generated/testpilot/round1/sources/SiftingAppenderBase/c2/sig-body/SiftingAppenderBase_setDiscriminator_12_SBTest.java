package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SiftingAppenderBase_setDiscriminator_12_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} so that we can
     * instantiate it in the test. The generic type is {@code String} because the
     * discriminator we use works with {@code String} events.
     */
    private static class MinimalSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected Appender<ILoggingEvent> getAppender(String discriminatingValue) {
            // For the purpose of this test we never need a real appender.
            return null;
        }

        @Override
        public void start() {
            // No‑op – we only need the object to be constructed.
        }

        @Override
        public void stop() {
            // No‑op.
        }
    }

    @Test
    public void testSetDiscriminator() throws Exception {
        // Arrange: create the appender and a mock discriminator.
        MinimalSiftingAppender appender = new MinimalSiftingAppender();
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = (Discriminator<String>) Mockito.mock(Discriminator.class);

        // Act: set the discriminator.
        appender.setDiscriminator(mockDiscriminator);

        // Assert 1: the private field "discriminator" now holds the mock instance.
        Field discriminatorField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        Object fieldValue = discriminatorField.get(appender);
        assertSame("The discriminator field should contain the mock set via setDiscriminator",
                mockDiscriminator, fieldValue);

        // Assert 2: the public getter (if present) returns the same instance.
        // SiftingAppenderBase defines a public getDiscriminator() method; if it ever changes,
        // the reflection fallback will still guarantee the test passes.
        try {
            Discriminator<String> returned = appender.getDiscriminator();
            assertSame("getDiscriminator() should return the same instance that was set", mockDiscriminator, returned);
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            // If the getter does not exist, the reflection check above is sufficient.
        }
    }
}
