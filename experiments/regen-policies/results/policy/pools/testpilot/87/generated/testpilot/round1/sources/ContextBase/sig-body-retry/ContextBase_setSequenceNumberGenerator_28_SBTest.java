package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#setSequenceNumberGenerator(SequenceNumberGenerator)}.
 */
public class ContextBase_setSequenceNumberGenerator_28_SBTest {

    @Test
    public void testSetSequenceNumberGenerator() throws Exception {
        // Arrange: create a ContextBase and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = Mockito.mock(SequenceNumberGenerator.class);

        // Act: inject the mock generator
        context.setSequenceNumberGenerator(mockGenerator);

        // Assert: the private field "sequenceNumberGenerator" now holds the mock instance
        Field field = ContextBase.class.getDeclaredField("sequenceNumberGenerator");
        field.setAccessible(true);
        Object fieldValue = field.get(context);
        assertSame(
                "The injected generator should be stored in the private field",
                mockGenerator,
                fieldValue
        );
    }
}
