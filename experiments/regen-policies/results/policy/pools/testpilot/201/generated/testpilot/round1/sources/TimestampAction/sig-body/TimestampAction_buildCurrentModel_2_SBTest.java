package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class TimestampAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        Mockito.when(attrs.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn("CURRENT");
        Mockito.when(attrs.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn("context");

        // Act
        Model model = action.buildCurrentModel(ctx, "timestamp", attrs);

        // Assert
        assertTrue("Returned model should be a TimestampModel", model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;

        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd", tsModel.getDatePattern());
        assertEquals("CURRENT", tsModel.getTimeReference());
        assertEquals("context", tsModel.getScopeStr());
    }
}
