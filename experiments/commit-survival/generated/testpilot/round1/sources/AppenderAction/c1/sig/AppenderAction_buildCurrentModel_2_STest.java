package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange
        AppenderAction action = new AppenderAction(); // protected method, we will call via reflection
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("class")).thenReturn("com.example.MyAppender");
        // any other attribute queries return null
        Mockito.when(attrs.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            return "class".equals(arg) ? "com.example.MyAppender" : null;
        });

        String appenderName = "TEST_APPENDER";

        // Act
        Method buildMethod = AppenderAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        buildMethod.setAccessible(true);
        Model result = (Model) buildMethod.invoke(action, ctx, appenderName, attrs);

        // Assert
        assertNotNull("Resulting model should not be null", result);
        assertTrue("Result should be an instance of AppenderModel", result instanceof AppenderModel);
        AppenderModel am = (AppenderModel) result;
        assertEquals("Appender name should be set correctly", appenderName, am.getName());
        assertEquals("Appender class name should be set from attributes",
                "com.example.MyAppender", am.getClassName());
    }
}
