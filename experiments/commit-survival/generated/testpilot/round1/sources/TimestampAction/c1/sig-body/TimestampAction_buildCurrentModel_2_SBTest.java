package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimestampAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // Stub attribute values
        when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        when(attrs.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("CURRENT_TIME");
        when(attrs.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("context");

        TimestampAction action = new TimestampAction();

        // Act
        Model model = action.buildCurrentModel(ctx, "timestamp", attrs);

        // Assert
        assertTrue("Returned model should be a TimestampModel", model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;

        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd", tsModel.getDatePattern());
        assertEquals("CURRENT_TIME", tsModel.getTimeReference());
        assertEquals("context", tsModel.getScopeStr());
    }
}
