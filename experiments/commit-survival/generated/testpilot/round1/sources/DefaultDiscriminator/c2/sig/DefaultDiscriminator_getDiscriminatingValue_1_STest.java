package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultDiscriminator#getDiscriminatingValue(Object)}.
 */
public class DefaultDiscriminator_getDiscriminatingValue_1_STest {

    @Test
    public void testGetDiscriminatingValue() {
        // Arrange – create a discriminator that looks for the MDC key "myKey"
        DefaultDiscriminator<ILoggingEvent> discriminator = new DefaultDiscriminator<>();
        discriminator.setKey("myKey");
        discriminator.setDefaultValue("defaultValue");

        // 1) Event whose MDC contains the key – should return the associated value
        ILoggingEvent eventWithKey = Mockito.mock(ILoggingEvent.class);
        Map<String, String> mdcWithKey = new HashMap<>();
        mdcWithKey.put("myKey", "foundValue");
        Mockito.when(eventWithKey.getMDCPropertyMap()).thenReturn(mdcWithKey);

        String valueWhenPresent = discriminator.getDiscriminatingValue(eventWithKey);
        assertThat("Discriminating value should be the MDC entry when present", valueWhenPresent, is("foundValue"));

        // 2) Event whose MDC does NOT contain the key – should fall back to the default value
        ILoggingEvent eventWithoutKey = Mockito.mock(ILoggingEvent.class);
        Mockito.when(eventWithoutKey.getMDCPropertyMap()).thenReturn(Collections.emptyMap());

        String valueWhenAbsent = discriminator.getDiscriminatingValue(eventWithoutKey);
        assertThat("Discriminating value should be the default when MDC entry is missing", valueWhenAbsent, is("defaultValue"));
    }
}
