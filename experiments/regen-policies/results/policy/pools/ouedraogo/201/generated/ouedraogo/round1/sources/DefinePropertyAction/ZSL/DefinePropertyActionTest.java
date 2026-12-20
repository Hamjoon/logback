package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefinePropertyActionTest {

    private Context context;
    private SaxEventInterpretationContext ic;

    @Before
    public void setUp() {
        // Context has a public no‑arg constructor in Logback (ContextBase extends Context)
        // For the purpose of this test we instantiate it directly.
        this.context = new Context();
        // SaxEventInterpreter is not used by DefinePropertyAction, so we can safely pass null.
        this.ic = new SaxEventInterpretationContext(context, (SaxEventInterpreter) null);
    }

    /**
     * Simple {@link Attributes} implementation backed by a {@link Map}.
     */
    private static class SimpleAttributes implements Attributes {

        private final Map<String, String> map;
        private final String[] keys;

        SimpleAttributes(Map<String, String> map) {
            this.map = new HashMap<>(map);
            this.keys = this.map.keySet().toArray(new String[0]);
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
            return keys[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return map.get(keys[index]);
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            for (int i = 0; i < keys.length; i++) {
                if (keys[i].equals(qName)) {
                    return i;
                }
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
     * Exposes the protected {@code buildCurrentModel} method for testing.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }

        boolean invokeValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    // -----------------------------------------------------------------------
    // Tests for validPreconditions()
    // -----------------------------------------------------------------------

    @Test
    public void validPreconditions_returnsTrueWhenClassAndNamePresent() {
        Map<String, String> attrsMap = new HashMap<>();
        attrsMap.put(Action.CLASS_ATTRIBUTE, "some.Class");
        attrsMap.put(Action.NAME_ATTRIBUTE, "myProperty");
        Attributes attrs = new SimpleAttributes(attrsMap);

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        boolean result = action.invokeValidPreconditions(ic, "define", attrs);
        assertTrue("Preconditions should be valid when both class and name are supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassMissing() {
        Map<String, String> attrsMap = new HashMap<>();
        // CLASS_ATTRIBUTE omitted
        attrsMap.put(Action.NAME_ATTRIBUTE, "myProperty");
        Attributes attrs = new SimpleAttributes(attrsMap);

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        boolean result = action.invokeValidPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameMissing() {
        Map<String, String> attrsMap = new HashMap<>();
        attrsMap.put(Action.CLASS_ATTRIBUTE, "some.Class");
        // NAME_ATTRIBUTE omitted
        Attributes attrs = new SimpleAttributes(attrsMap);

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        boolean result = action.invokeValidPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should be invalid when name attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenBothMissing() {
        Attributes attrs = new SimpleAttributes(new HashMap<>());

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        boolean result = action.invokeValidPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should be invalid when both class and name are missing", result);
    }

    // -----------------------------------------------------------------------
    // Tests for buildCurrentModel()
    // -----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_populatesDefineModelCorrectly() {
        Map<String, String> attrsMap = new HashMap<>();
        attrsMap.put(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        attrsMap.put(Action.NAME_ATTRIBUTE, "myProp");
        attrsMap.put(Action.SCOPE_ATTRIBUTE, "context");
        Attributes attrs = new SimpleAttributes(attrsMap);

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        Model model = action.invokeBuildCurrentModel(ic, "define", attrs);

        assertThat("Returned model should be a DefineModel", model, instanceOf(DefineModel.class));

        DefineModel defineModel = (DefineModel) model;
        assertEquals("Class name should be set from attribute", "com.example.MyClass", defineModel.getClassName());
        assertEquals("Property name should be set from attribute", "myProp", defineModel.getName());
        assertEquals("Scope string should be set from attribute", "context", defineModel.getScopeStr());
    }

    // -----------------------------------------------------------------------
    // Integration test for begin()
    // -----------------------------------------------------------------------

    @Test
    public void begin_pushesDefineModelWhenPreconditionsAreMet() throws ActionException {
        Map<String, String> attrsMap = new HashMap<>();
        attrsMap.put(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        attrsMap.put(Action.NAME_ATTRIBUTE, "myProp");
        attrsMap.put(Action.SCOPE_ATTRIBUTE, "local");
        Attributes attrs = new SimpleAttributes(attrsMap);

        DefinePropertyAction action = new DefinePropertyAction();
        // Begin should succeed and push a model onto the context stack
        action.begin(ic, "define", attrs);

        assertFalse("Model stack should not be empty after successful begin()", ic.isModelStackEmpty());

        Model top = ic.peekModel();
        assertThat("Top of stack must be a DefineModel", top, instanceOf(DefineModel.class));

        DefineModel defineModel = (DefineModel) top;
        assertEquals("Class name must match attribute", "com.example.MyClass", defineModel.getClassName());
        assertEquals("Name must match attribute", "myProp", defineModel.getName());
        assertEquals("Scope must match attribute", "local", defineModel.getScopeStr());
    }

    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() {
        Map<String, String> attrsMap = new HashMap<>();
        // Deliberately omit the required CLASS_ATTRIBUTE
        attrsMap.put(Action.NAME_ATTRIBUTE, "myProp");
        Attributes attrs = new SimpleAttributes(attrsMap);

        DefinePropertyAction action = new DefinePropertyAction();

        try {
            action.begin(ic, "define", attrs);
            fail("ActionException expected when preconditions are not satisfied");
        } catch (ActionException e) {
            // Expected path – the action should signal an error.
            // Verify that the model stack remains empty.
            assertTrue("Model stack must stay empty after failed begin()", ic.isModelStackEmpty());
        }
    }
}
