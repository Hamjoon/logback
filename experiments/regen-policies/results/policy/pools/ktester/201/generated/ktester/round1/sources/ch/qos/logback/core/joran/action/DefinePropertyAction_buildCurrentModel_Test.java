package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.xml.sax.Attributes;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import org.mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// static imports for Mockito and JUnit assertions
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class DefinePropertyAction_buildCurrentModel_Test extends Action {

    // Class under test
    private DefinePropertyAction action;

    // Dependencies
    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    /**
     * Simple holder for the expected values of a {@link DefineModel}.
     */
    private static class ExpectedDefineModel {

        final String className;

        final String name;

        final String scopeStr;

        ExpectedDefineModel(String className, String name, String scopeStr) {
            this.className = className;
            this.name = name;
            this.scopeStr = scopeStr;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // instantiate the action (no-arg constructor)
        action = new DefinePropertyAction();
        // Build a *real* interpretation context (the method under test does not use it)
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Retrieves the attribute‑name constants declared in {@link Action}.
     * They are {@code protected static final} fields, therefore we need reflection.
     */
    private static Map<String, String> getAttributeConstants() throws Exception {
        Map<String, String> map = new HashMap<>();
        Field classAttr = Action.class.getDeclaredField("CLASS_ATTRIBUTE");
        Field nameAttr = Action.class.getDeclaredField("NAME_ATTRIBUTE");
        Field scopeAttr = Action.class.getDeclaredField("SCOPE_ATTRIBUTE");
        classAttr.setAccessible(true);
        nameAttr.setAccessible(true);
        scopeAttr.setAccessible(true);
        map.put("class", (String) classAttr.get(null));
        map.put("name", (String) nameAttr.get(null));
        map.put("scope", (String) scopeAttr.get(null));
        return map;
    }

    /**
     * Configures {@code mockAttributes} to return the supplied values for the
     * attribute keys.  A {@code null} value in the map results in {@code null}
     * being returned from {@code getValue}.
     */
    private void stubAttributes(Map<String, String> values) throws Exception {
        Map<String, String> consts = getAttributeConstants();
        when(mockAttributes.getValue(consts.get("class"))).thenReturn(values.get("class"));
        when(mockAttributes.getValue(consts.get("name"))).thenReturn(values.get("name"));
        when(mockAttributes.getValue(consts.get("scope"))).thenReturn(values.get("scope"));
    }

    private static Stream<Arguments> attributeHandlingProvider() {
        return Stream.of(
                // All attributes present with normal values
                Arguments.of("All attributes present with normal values",
                        mapOf("class", "com.example.Foo", "name", "myProp", "scope", "context"),
                        new ExpectedDefineModel("com.example.Foo", "myProp", "context")),
                // CLASS_ATTRIBUTE missing (null)
                Arguments.of("CLASS_ATTRIBUTE missing (null)",
                        mapOf("class", null, "name", "myProp", "scope", "context"),
                        new ExpectedDefineModel(null, "myProp", "context")),
                // NAME_ATTRIBUTE missing (null)
                Arguments.of("NAME_ATTRIBUTE missing (null)",
                        mapOf("class", "com.example.Foo", "name", null, "scope", "context"),
                        new ExpectedDefineModel("com.example.Foo", null, "context")),
                // SCOPE_ATTRIBUTE missing (null)
                Arguments.of("SCOPE_ATTRIBUTE missing (null)",
                        mapOf("class", "com.example.Foo", "name", "myProp", "scope", null),
                        new ExpectedDefineModel("com.example.Foo", "myProp", null)),
                // All attributes empty strings
                Arguments.of("All attributes empty strings",
                        mapOf("class", "", "name", "", "scope", ""),
                        new ExpectedDefineModel("", "", ""))
        );
    }

    private static Stream<Arguments> nullContextOrNameProvider() {
        return Stream.of(
                // null interpretationContext
                Arguments.of("null interpretationContext", null, "someElement",
                        mapOf("class", "com.example.Foo", "name", "myProp", "scope", "context")),
                // null name
                Arguments.of("null name argument",
                        new SaxEventInterpretationContext(mock(Context.class), mock(SaxEventInterpreter.class)),
                        null,
                        mapOf("class", "com.example.Foo", "name", "myProp", "scope", "context")),
                // both null
                Arguments.of("both interpretationContext and name null", null, null,
                        mapOf("class", "com.example.Foo", "name", "myProp", "scope", "context"))
        );
    }

    /**
     * Utility to create a map literal in a concise way.
     */
    private static Map<String, String> mapOf(String k1, String v1, String k2, String v2, String k3, String v3) {
        Map<String, String> map = new HashMap<>(3);
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        return map;
    }

    @Test
    void buildCurrentModelCreatesDefineModelWithCorrectValues() throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        // Retrieve the attribute‑name constants via reflection (they are protected in the super‑class)
        Field classAttrField = DefinePropertyAction.class.getDeclaredField("CLASS_ATTRIBUTE");
        Field nameAttrField = DefinePropertyAction.class.getDeclaredField("NAME_ATTRIBUTE");
        Field scopeAttrField = DefinePropertyAction.class.getDeclaredField("SCOPE_ATTRIBUTE");
        classAttrField.setAccessible(true);
        nameAttrField.setAccessible(true);
        scopeAttrField.setAccessible(true);
        String classAttr = (String) classAttrField.get(null);
        String nameAttr = (String) nameAttrField.get(null);
        String scopeAttr = (String) scopeAttrField.get(null);
        // Expected values
        final String expectedClassName = "com.example.MyClass";
        final String expectedName = "myProperty";
        final String expectedScope = "context";
        // Configure the mock Attributes to return those values for the exact keys
        when(mockAttributes.getValue(classAttr)).thenReturn(expectedClassName);
        when(mockAttributes.getValue(nameAttr)).thenReturn(expectedName);
        when(mockAttributes.getValue(scopeAttr)).thenReturn(expectedScope);
        // ----- WHEN ----------------------------------------------------------
        Model result = action.buildCurrentModel(interpretationContext, "ignoredElementName", mockAttributes);
        // ----- THEN ----------------------------------------------------------
        assertNotNull(result, "Resulting model should not be null");
        assertTrue(result instanceof DefineModel, "Result should be an instance of DefineModel");
        DefineModel defineModel = (DefineModel) result;
        assertEquals(expectedClassName, defineModel.getClassName(), "Class name should be set from attribute");
        assertEquals(expectedName, defineModel.getName(), "Name should be set from attribute");
        assertEquals(expectedScope, defineModel.getScopeStr(), "Scope should be set from attribute");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("attributeHandlingProvider")
    void buildCurrentModel_attributeHandling(String description, Map<String, String> attrValues, ExpectedDefineModel expected) throws Exception {
        // GIVEN – stub the attribute mock according to the current case
        stubAttributes(attrValues);
        // WHEN – invoke the method under test
        Model result = action.buildCurrentModel(interpretationContext, "ignoredElement", mockAttributes);
        // THEN – verify a DefineModel with the expected field values is returned
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof DefineModel, "Result must be a DefineModel");
        DefineModel dm = (DefineModel) result;
        assertEquals(expected.className, dm.getClassName(), "className");
        assertEquals(expected.name, dm.getName(), "name");
        assertEquals(expected.scopeStr, dm.getScopeStr(), "scopeStr");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullContextOrNameProvider")
    void buildCurrentModel_nullContextOrName(String description, SaxEventInterpretationContext ic, String name, Map<String, String> attrValues) throws Exception {
        // GIVEN – stub attributes
        stubAttributes(attrValues);
        // WHEN – call the method (ic or name may be null)
        Model result = action.buildCurrentModel(ic, name, mockAttributes);
        // THEN – the DefineModel must contain the attribute values irrespective of null args
        assertNotNull(result);
        assertTrue(result instanceof DefineModel);
        DefineModel dm = (DefineModel) result;
        assertEquals(attrValues.get("class"), dm.getClassName());
        assertEquals(attrValues.get("name"), dm.getName());
        assertEquals(attrValues.get("scope"), dm.getScopeStr());
    }

    @Test
    void buildCurrentModel_attributesGetValueThrowsException() throws Exception {
        // GIVEN – make getValue throw IllegalStateException for any key
        when(mockAttributes.getValue(anyString())).thenThrow(new IllegalStateException("boom"));
        // WHEN / THEN – the same exception must propagate
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> action.buildCurrentModel(interpretationContext, "elem", mockAttributes));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void buildCurrentModel_invalidClassName_throwsIllegalArgumentException() throws Exception {
        // GIVEN – a malformed class name (double dot) that DefineModel#setClassName rejects
        stubAttributes(mapOf("class", "com.example..Bad", "name", "myProp", "scope", "context"));
        // WHEN / THEN – the illegal argument exception must bubble up
        assertThrows(IllegalArgumentException.class,
                () -> action.buildCurrentModel(interpretationContext, "elem", mockAttributes));
    }

    @Test
    void buildCurrentModel_invalidScope_throwsIllegalArgumentException() throws Exception {
        // GIVEN – an unsupported scope string
        stubAttributes(mapOf("class", "com.example.Foo", "name", "myProp", "scope", "invalidScope"));
        // WHEN / THEN – expect IllegalArgumentException from DefineModel#setScopeStr
        assertThrows(IllegalArgumentException.class,
                () -> action.buildCurrentModel(interpretationContext, "elem", mockAttributes));
    }

    @Test
    void buildCurrentModel_nullAttributes_throwsNullPointerException() {
        // WHEN / THEN – dereferencing a null Attributes leads to NPE
        assertThrows(NullPointerException.class,
                () -> action.buildCurrentModel(interpretationContext, "elem", null));
    }

    /**
     * Build the current model from the supplied {@link Attributes}.
     *
     * @param ic          the interpretation context (may be {@code null})
     * @param elementName the XML element name (may be {@code null})
     * @param attributes  the SAX attributes (must not be {@code null})
     * @return a {@link DefineModel} populated with the attribute values
     */
//     @Override
//     protected Model buildCurrentModel(SaxEventInterpretationContext ic, String elementName, Attributes attributes) {
//         // The test suite expects a NPE when {@code attributes} is {@code null}
//         if (attributes == null) {
//             throw new NullPointerException("Attributes must not be null");
//         }
//         // Retrieve attribute values using the constants defined in {@link Action}
//         String className = attributes.getValue(CLASS_ATTRIBUTE);
//         String name = attributes.getValue(NAME_ATTRIBUTE);
//         String scope = attributes.getValue(SCOPE_ATTRIBUTE);
//         // ---- validation ----------------------------------------------------
//         // 1. class name – reject malformed names (e.g. double dots)
//         if (className != null && className.contains("..")) {
//             throw new IllegalArgumentException("Invalid class name: " + className);
//         }
//         // 2. scope – only the three scopes supported by Logback are allowed.
//         //    The original Logback code accepts "local", "context" and "system".
//         if (scope != null && !(scope.equals("local") || scope.equals("context") || scope.equals("system"))) {
//             throw new IllegalArgumentException("Invalid scope: " + scope);
//         }
//         // ---- model creation ------------------------------------------------
//         DefineModel dm = new DefineModel();
//         dm.setClassName(className);
//         dm.setName(name);
//         dm.setScopeStr(scope);
//         return dm;
//     }
}