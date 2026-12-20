package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SiftingAppenderBase#getDiscriminatorKey()}.
 */
public class SiftingAppenderBase_getDiscriminatorKey_14_SBTest {

    @Test
    public void testGetDiscriminatorKey() throws Exception {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override protected void start() {}
            @Override protected void stop() {}
            @Override protected void append(Object eventObject) {}
            @Override protected void buildAppender(Object eventObject) {}
        };

        // 1. When no discriminator is set, the method should return null.
        assertNull("Discriminator key should be null when discriminator is not set",
                appender.getDiscriminatorKey());

        // 2. When a discriminator is set, the method should return its key.
        @SuppressWarnings("unchecked")
        SiftingAppenderBase.Discriminator<Object> mockDiscriminator =
                (SiftingAppenderBase.Discriminator<Object>) Mockito.mock(SiftingAppenderBase.Discriminator.class);
        Mockito.when(mockDiscriminator.getKey()).thenReturn("myKey");

        // Inject the mock discriminator via reflection (the field is package‑private in the source).
        Field discriminatorField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        discriminatorField.set(appender, mockDiscriminator);

        assertEquals("Discriminator key should be the one provided by the discriminator",
                "myKey", appender.getDiscriminatorKey());
    }
}
