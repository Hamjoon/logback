package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class PropertyModel_setResource_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        propertyModel = new PropertyModel();
        // Initialise other fields to known values so we can verify they stay unchanged.
        propertyModel.setName("testName");
        propertyModel.setValue("initialValue");
        propertyModel.setFile("initialFile");
        propertyModel.setScopeStr("initialScope");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed; nullify reference for clarity.
        propertyModel = null;
    }

    private static Stream<Arguments> basicResourceProvider() {
        return Stream.of(// normal non‑empty string
        Arguments.of("myResource"));
    }

    @Test
    void setResource_assignsValue_andGetterReturnsIt() {
        // given
        String expectedResource = "classpath:my-config.xml";
        // when
        propertyModel.setResource(expectedResource);
        // then
        assertEquals(expectedResource, propertyModel.getResource(), "The resource getter should return the value set via setResource()");
        // Verify other fields remain unchanged
        assertEquals("testName", propertyModel.getName());
        assertEquals("initialValue", propertyModel.getValue());
        assertEquals("initialFile", propertyModel.getFile());
        assertEquals("initialScope", propertyModel.getScopeStr());
    }

    @Test
    void setResource_withNull_clearsResource() {
        // given
        // set an initial non‑null value
        propertyModel.setResource("someResource");
        // when
        propertyModel.setResource(null);
        // then
        assertNull(propertyModel.getResource(), "Setting resource to null should result in a null value from the getter");
        // Ensure other properties are still intact
        assertEquals("testName", propertyModel.getName());
        assertEquals("initialValue", propertyModel.getValue());
        assertEquals("initialFile", propertyModel.getFile());
        assertEquals("initialScope", propertyModel.getScopeStr());
    }

    @ParameterizedTest(name = "{index} => resource=''{0}''")
    @MethodSource("basicResourceProvider")
    void testSetResourceBasic(String resource) {
        // when
        propertyModel.setResource(resource);
        // then
        assertEquals(resource, propertyModel.getResource(), "Getter should return the same string that was set");
        // other fields must stay untouched
        assertEquals("testName", propertyModel.getName());
        assertEquals("initialValue", propertyModel.getValue());
        assertEquals("initialFile", propertyModel.getFile());
        assertEquals("initialScope", propertyModel.getScopeStr());
    }

    @ParameterizedTest(name = "{index} => resource=''{0}'' (empty)")
    @ValueSource(strings = { "" })
    void testSetResourceEmptyString(String resource) {
        propertyModel.setResource(resource);
        assertEquals(resource, propertyModel.getResource(), "Empty string should be stored unchanged");
        // verify other fields unchanged
        assertEquals("testName", propertyModel.getName());
        assertEquals("initialValue", propertyModel.getValue());
        assertEquals("initialFile", propertyModel.getFile());
        assertEquals("initialScope", propertyModel.getScopeStr());
    }

    @Test
    void testSetResourceNull() {
        propertyModel.setResource(null);
        assertNull(propertyModel.getResource(), "Getter should return null after setting resource to null");
        // other fields unchanged
        assertEquals("testName", propertyModel.getName());
        assertEquals("initialValue", propertyModel.getValue());
        assertEquals("initialFile", propertyModel.getFile());
        assertEquals("initialScope", propertyModel.getScopeStr());
    }

    @Test
    void testSetResourceOverwrite() {
        // first assignment
        propertyModel.setResource("firstValue");
        assertEquals("firstValue", propertyModel.getResource(), "First setResource call should be reflected by getter");
        // second assignment – should overwrite the first one
        propertyModel.setResource("secondValue");
        assertEquals("secondValue", propertyModel.getResource(), "Second setResource call must overwrite the previous value");
        // other fields unchanged
        assertEquals("testName", propertyModel.getName());
        assertEquals("initialValue", propertyModel.getValue());
        assertEquals("initialFile", propertyModel.getFile());
        assertEquals("initialScope", propertyModel.getScopeStr());
    }

    @Test
    void testSetResourceSpecialCharacters() {
        String special = "path/to/resource?query=1&name=äöü";
        propertyModel.setResource(special);
        assertEquals(special, propertyModel.getResource(), "Resource containing URL‑like pattern and Unicode must be stored unchanged");
    }

    @Test
    void testSetResourceLongString() {
        // Build a long string (~300 characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 300; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        propertyModel.setResource(longString);
        assertEquals(longString, propertyModel.getResource(), "Long resource strings should be stored without truncation");
    }

    @Test
    void testSetResourceEqualityImpact() {
        // Arrange first model
        PropertyModel modelA = new PropertyModel();
        modelA.setName("sharedName");
        modelA.setValue("sharedValue");
        modelA.setFile("sharedFile");
        modelA.setScopeStr("sharedScope");
        modelA.setResource("sharedResource");
        // Arrange second model with identical state
        PropertyModel modelB = new PropertyModel();
        modelB.setName("sharedName");
        modelB.setValue("sharedValue");
        modelB.setFile("sharedFile");
        modelB.setScopeStr("sharedScope");
        modelB.setResource("sharedResource");
        // Act & Assert
        assertEquals(modelA, modelB, "Two PropertyModel instances with identical fields (including resource) must be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal objects must have the same hashCode");
    }
}
