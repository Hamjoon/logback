package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests {@link PropertyModelHandler#loadAndSetProperties(ModelInterpretationContext, InputStream, Scope)}.
 */
public class PropertyModelHandler_loadAndSetProperties_4_SBTest {

    @Test
    public void testLoadAndSetProperties() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the ModelInterpretationContext – we only need to verify that the
        // handler forwards each property to the context with the supplied scope.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Prepare a simple properties file in memory.
        String props = "firstKey=firstValue\nsecondKey=secondValue";
        InputStream istream = new ByteArrayInputStream(props.getBytes(StandardCharsets.UTF_8));

        // Choose a scope – any value works; we use LOCAL for clarity.
        Scope scope = ActionUtil.Scope.LOCAL;

        PropertyModelHandler handler = new PropertyModelHandler();

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.loadAndSetProperties(mic, istream, scope);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Verify that the context received exactly the two properties with the
        // correct scope.
        Mockito.verify(mic).addModelProperty("firstKey", "firstValue", scope);
        Mockito.verify(mic).addModelProperty("secondKey", "secondValue", scope);
        // No other interactions should have taken place.
        Mockito.verifyNoMoreInteractions(mic);
    }
}
