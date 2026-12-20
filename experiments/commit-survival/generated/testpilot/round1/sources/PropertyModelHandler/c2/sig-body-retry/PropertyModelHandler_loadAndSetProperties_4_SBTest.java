package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.assertEquals;

/**
 * Tests {@link PropertyModelHandler#loadAndSetProperties(ModelInterpretationContext, InputStream, Scope)}.
 */
public class PropertyModelHandler_loadAndSetProperties_4_SBTest {

    @Test
    public void testLoadAndSetProperties() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock a Context – required by both the handler and the interpretation
        // context.
        Context context = Mockito.mock(Context.class);

        // Use a real ModelInterpretationContext so we can inspect the stored
        // properties after the handler runs.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Simple in‑memory properties file.
        String props = "firstKey=firstValue\nsecondKey=secondValue";
        InputStream istream = new ByteArrayInputStream(
                props.getBytes(StandardCharsets.UTF_8));

        // Scope used when the properties are added.
        Scope scope = ActionUtil.Scope.LOCAL;

        // The handler requires a Context in its constructor.
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.loadAndSetProperties(mic, istream, scope);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Verify that the properties have been stored with the correct values.
        assertEquals("firstValue", mic.getModelProperty("firstKey"));
        assertEquals("secondValue", mic.getModelProperty("secondKey"));
    }
}
