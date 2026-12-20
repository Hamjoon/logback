package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.HashMap;

import static org.mockito.Mockito.*;

public class DefaultDiscriminator_getDiscriminatingValue_1_STest {

    @Test
    public void testGetDiscriminatingValue() {
        // Arrange – create a discriminator and configure it
        DefaultDiscriminator<ILoggingEvent> discriminator = new DefaultDiscriminator<>();
        discriminator.setKey("myKey");
        discriminator.setDefaultValue("defaultVal");
        discriminator.start(); // make it “started” as required by the implementation

        // Mock a logging event that contains the expected MDC entry
        ILoggingEvent eventWithKey = mock(ILoggingEvent.class);
        Map<String, String> mdcWithKey = new HashMap<>();
        mdcWithKey.put("myKey", "value123");
        when(eventWithKey.getMDCPropertyMap()).thenReturn(mdcWithKey);

        // Act – retrieve the discriminating value when the key is present
        String resultWhenPresent = discriminator.getDiscriminatingValue(eventWithKey);

        // Assert – the value from MDC should be returned
        assertThat(resultWhenPresent, is("value123"));

        // Mock a logging event that does NOT contain the key
        ILoggingEvent eventWithoutKey = mock(ILoggingEvent.class);
        Map<String, String> mdcWithoutKey = new HashMap<>(); // empty map
        when(eventWithoutKey.getMDCPropertyMap()).thenReturn(mdcWithoutKey);

        // Act – retrieve the discriminating value when the key is missing
        String resultWhenMissing = discriminator.getDiscriminatingValue(eventWithoutKey);

        // Assert – the configured default value should be returned
        assertThat(resultWhenMissing, is("defaultVal"));
    }
}
