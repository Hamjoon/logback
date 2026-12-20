package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class AppenderRefActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores attribute values in a map.
     * Only the methods used by {@code AppenderRefAction} are fully implemented;
     * the remaining methods return default values.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void setValue(String qName, String value) {
            map.put(qName, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            return (String) map.keySet().toArray()[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return (String) map.values().toArray()[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String name : map.keySet()) {
                if (name.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName,
                                          Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testBuildCurrentModelSetsRefWhenPresent() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setValue(JoranConstants.REF_ATTRIBUTE, "myAppender");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Model model = (Model) invokeProtected(action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx, "appender-ref", attrs);

        // Assert
        assertTrue("Returned model should be an AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("myAppender", arm.getRef());
    }

    @Test
    public void testBuildCurrentModelHandlesNullRef() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no REF attribute

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Model model = (Model) invokeProtected(action,
                "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx, "appender-ref", attrs);

        // Assert
        assertTrue("Returned model should be an AppenderRefModel", model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("Ref should be null when attribute is missing", arm.getRef());
    }

    @Test
    public void testValidPreconditionsReturnsTrueWhenRefPresent() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setValue(JoranConstants.REF_ATTRIBUTE, "someRef");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Boolean result = (Boolean) invokeProtected(action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx, "appender-ref", attrs);

        // Assert
        assertTrue("Preconditions should be valid when REF attribute is present", result);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenRefMissing() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SimpleAttributes attrs = new SimpleAttributes(); // REF attribute not set

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Boolean result = (Boolean) invokeProtected(action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx, "appender-ref", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when REF attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsHandlesNullAttributesGracefully() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        // Attributes instance that always returns null
        Attributes nullAttrs = new SimpleAttributes();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Act
        Boolean result = (Boolean) invokeProtected(action,
                "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, Attributes.class},
                ctx, "appender-ref", nullAttrs);

        // Assert
        assertFalse("Preconditions should be invalid when REF attribute value is null", result);
    }
}
