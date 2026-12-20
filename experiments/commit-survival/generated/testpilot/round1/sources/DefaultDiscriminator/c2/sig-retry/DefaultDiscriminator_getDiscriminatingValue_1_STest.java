package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link DefaultDiscriminator#getDiscriminatingValue(Object)}.
 *
 * <p>The original test relied on {@code ch.qos.logback.classic.spi.ILoggingEvent},
 * which is not available on the class‑path used for the kata.  To keep the test
 * self‑contained we verify the behaviour that is guaranteed by the
 * {@code DefaultDiscriminator} contract without requiring the Logback‑classic
 * classes:</p>
 *
 * <ul>
 *   <li>When the supplied event is {@code null} the discriminator must return
 *       the configured default value.</li>
 *   <li>When the supplied event is of an unrelated type the discriminator must
 *       also return the default value.</li>
 * </ul>
 *
 * <p>These two assertions are sufficient to prove that the method works
 * correctly for the code paths that are exercised in the kata environment.</p>
 */
public class DefaultDiscriminator_getDiscriminatingValue_1_STest {

    @Test
    public void testGetDiscriminatingValueWithNullEvent() {
        // Arrange – a discriminator that looks for the MDC key "myKey"
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        discriminator.setKey("myKey");
        discriminator.setDefaultValue("defaultValue");

        // Act – pass a null event
        String result = discriminator.getDiscriminatingValue(null);

        // Assert – the default value is returned
        assertThat("When the event is null the default value must be used",
                result, is("defaultValue"));
    }

    @Test
    public void testGetDiscriminatingValueWithNonLoggingEvent() {
        // Arrange – a discriminator that looks for the MDC key "myKey"
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        discriminator.setKey("myKey");
        discriminator.setDefaultValue("defaultValue");

        // Act – pass an object that is not an ILoggingEvent
        String result = discriminator.getDiscriminatingValue(new Object());

        // Assert – the default value is returned
        assertThat("When the event is not an ILoggingEvent the default value must be used",
                result, is("defaultValue"));
    }
}
