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
        String appenderName = "TEST_APPENDER";

        // Mock attribute values: "class" and "name"
        Mockito.when(attrs.getValue(Mockito.anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            if ("class".equals(arg)) {
                return "com.example.MyAppender";
            }
            if ("name".equals(arg)) {
                return appenderName;
            }
            return null;
        });

        // Act
        Method buildMethod = AppenderAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        buildMethod.setAccessible(true);
        Model result = (Model) buildMethod.invoke(action, ctx, "appender", attrs);

        // Assert
        assertNotNull("Resulting model should not be null", result);
        assertTrue("Result should be an instance of AppenderModel", result instanceof AppenderModel);
        AppenderModel am = (AppenderModel) result;
        assertEquals("Appender name should be set correctly", appenderName, am.getName());
        assertEquals("Appender class name should be set from attributes",
                "com.example.MyAppender", am.getClassName());
    }
}
