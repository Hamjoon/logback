package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TimestampAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Define expected attribute values
        String expectedKey = "myKey";
        String expectedPattern = "yyyy-MM-dd HH:mm:ss";
        String expectedTimeRef = "2023-01-01 00:00:00";
        String expectedScope = "context";

        // Stub attribute look‑ups
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(expectedKey);
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(expectedPattern);
        Mockito.when(attrs.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn(expectedTimeRef);
        Mockito.when(attrs.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn(expectedScope);

        // Act
        Model model = action.buildCurrentModel(ctx, "timestamp", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be a TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("Key should be set from attribute", expectedKey, tsModel.getKey());
        assertEquals("Date pattern should be set from attribute", expectedPattern, tsModel.getDatePattern());
        assertEquals("Time reference should be set from attribute", expectedTimeRef, tsModel.getTimeReference());
        assertEquals("Scope should be set from attribute", expectedScope, tsModel.getScopeStr());
    }
}
