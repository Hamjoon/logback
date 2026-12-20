package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Properties;

/**
 * Tests for {@link ContextUtil#addProperties(Properties)}.
 */
public class ContextUtil_addProperties_1_SBTest {

    @Test
    public void testAddProperties() {
        // Arrange – create a mock Context and a ContextUtil that uses it
        Context mockContext = Mockito.mock(Context.class);
        ContextUtil contextUtil = new ContextUtil(mockContext);

        // Prepare a non‑null Properties instance with two entries
        Properties props = new Properties();
        props.setProperty("firstKey", "firstValue");
        props.setProperty("secondKey", "secondValue");

        // Act – add the properties to the context
        contextUtil.addProperties(props);

        // Assert – verify that each property was added to the context
        Mockito.verify(mockContext).putProperty("firstKey", "firstValue");
        Mockito.verify(mockContext).putProperty("secondKey", "secondValue");
        // No other interactions should have happened at this point
        Mockito.verifyNoMoreInteractions(mockContext);

        // Reset the mock to isolate the null‑argument scenario
        Mockito.reset(mockContext);

        // Act – call addProperties with a null argument
        contextUtil.addProperties(null);

        // Assert – ensure that the method returns silently and does not touch the context
        Mockito.verifyZeroInteractions(mockContext);
    }
}
