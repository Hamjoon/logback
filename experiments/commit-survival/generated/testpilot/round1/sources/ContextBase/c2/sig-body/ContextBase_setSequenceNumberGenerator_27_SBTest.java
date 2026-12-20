package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#setSequenceNumberGenerator(SequenceNumberGenerator)}.
 */
public class ContextBase_setSequenceNumberGenerator_27_SBTest {

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase and a mock SequenceNumberGenerator
        ContextBase context = new ContextBase();
        SequenceNumberGenerator mockGenerator = Mockito.mock(SequenceNumberGenerator.class);

        // Act: set the mock generator on the context
        context.setSequenceNumberGenerator(mockGenerator);

        // Assert: the getter should return the same instance that was set
        assertSame("The sequence number generator should be the one that was set",
                mockGenerator, context.getSequenceNumberGenerator());
    }
}
