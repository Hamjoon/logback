package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftingAppenderBase_setDiscriminator_12_SBTest {

    @Test
    public void testSetDiscriminator() throws Exception {
        // Create a concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<String> appender = new SiftingAppenderBase<String>() {
            @Override
            protected AppenderBase<String> getAppender(String discriminatingValue) {
                // For this test we don't need a real appender, return null
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(String discriminatingValue) {
                // The test does not depend on this logic; simply return false.
                return false;
            }
        };

        // Mock a Discriminator
        @SuppressWarnings("unchecked")
        Discriminator<String> mockDiscriminator = Mockito.mock(Discriminator.class);

        // Invoke the method under test
        appender.setDiscriminator(mockDiscriminator);

        // Use reflection to read the protected 'discriminator' field
        Field discriminatorField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discriminatorField.setAccessible(true);
        Object fieldValue = discriminatorField.get(appender);

        // Verify that the field was set to the mock instance
        assertSame(
                "The discriminator field should reference the mock passed to setDiscriminator",
                mockDiscriminator,
                fieldValue);
    }
}
