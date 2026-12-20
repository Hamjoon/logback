package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class PropertyModel_hashCode_Test {

    private PropertyModel baseModel;

    @BeforeEach
    void setupBeforeEach() {
        // Baseline instance used by many tests
        baseModel = new PropertyModel();
        baseModel.setFile("config.xml");
        baseModel.setResource("classpath:logback.xml");
        baseModel.setScopeStr("context");
        baseModel.setValue("someValue");
        setName(baseModel, "baseName");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC – not strictly necessary but keeps the pattern consistent
        baseModel = null;
    }

    /**
     * Sets the {@code name} field defined in {@link NamedModel} via reflection.
     */
    private static void setName(PropertyModel model, String name) {
        try {
            Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set name via reflection", e);
        }
    }

    private static Stream<Arguments> differentFieldProvider() {
        PropertyModel changeFile = new PropertyModel();
        changeFile.setFile("different.xml");
        changeFile.setResource("classpath:logback.xml");
        changeFile.setScopeStr("context");
        changeFile.setValue("someValue");
        setName(changeFile, "baseName");
        PropertyModel changeResource = new PropertyModel();
        changeResource.setFile("config.xml");
        changeResource.setResource("differentResource");
        changeResource.setScopeStr("context");
        changeResource.setValue("someValue");
        setName(changeResource, "baseName");
        PropertyModel changeScope = new PropertyModel();
        changeScope.setFile("config.xml");
        changeScope.setResource("classpath:logback.xml");
        changeScope.setScopeStr("differentScope");
        changeScope.setValue("someValue");
        setName(changeScope, "baseName");
        PropertyModel changeValue = new PropertyModel();
        changeValue.setFile("config.xml");
        changeValue.setResource("classpath:logback.xml");
        changeValue.setScopeStr("context");
        changeValue.setValue("differentValue");
        setName(changeValue, "baseName");
        return Stream.of(Arguments.of(changeFile, "file"), Arguments.of(changeResource, "resource"), Arguments.of(changeScope, "scopeStr"), Arguments.of(changeValue, "value"));
    }

    /**
     * Two PropertyModel instances that have identical state must produce the same hash code.
     */
    @Test
    void hashCode_sameState_producesEqualHashCodes() {
        PropertyModel other = new PropertyModel();
        other.setFile(baseModel.getFile());
        other.setResource(baseModel.getResource());
        other.setScopeStr(baseModel.getScopeStr());
        other.setValue(baseModel.getValue());
        // same name as baseModel
        setName(other, "baseName");
        assertEquals(baseModel.hashCode(), other.hashCode(), "hashCode should be equal for objects with identical field values");
    }

    /**
     * Changing any of the fields that participate in hashCode calculation must affect the result.
     */
    @Test
    void hashCode_differentField_changesHashCode() {
        // Change 'file'
        PropertyModel altered = new PropertyModel();
        // different
        altered.setFile("different.xml");
        altered.setResource(baseModel.getResource());
        altered.setScopeStr(baseModel.getScopeStr());
        altered.setValue(baseModel.getValue());
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "hashCode should differ when the 'file' field is changed");
        // Change 'resource'
        altered.setFile(baseModel.getFile());
        altered.setResource("differentResource");
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "hashCode should differ when the 'resource' field is changed");
        // Change 'scopeStr'
        altered.setResource(baseModel.getResource());
        altered.setScopeStr("differentScope");
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "hashCode should differ when the 'scopeStr' field is changed");
        // Change 'value'
        altered.setScopeStr(baseModel.getScopeStr());
        altered.setValue("differentValue");
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "hashCode should differ when the 'value' field is changed");
    }

    /**
     * hashCode must be stable – repeated invocations on the same instance should return the same value.
     */
    @Test
    void hashCode_isDeterministic() {
        int first = baseModel.hashCode();
        int second = baseModel.hashCode();
        int third = baseModel.hashCode();
        assertEquals(first, second, "hashCode should be deterministic across calls");
        assertEquals(second, third, "hashCode should be deterministic across calls");
    }

    /**
     * Verify that null values for the fields are handled without throwing exceptions
     * and still produce a consistent hash code.
     */
    @Test
    void hashCode_handlesNullFields() {
        // all custom fields stay null
        PropertyModel nullFields = new PropertyModel();
        // name is non‑null to isolate custom fields
        setName(nullFields, "nullName");
        // Should not throw NPE
        int hash = nullFields.hashCode();
        // Consistency check
        assertEquals(hash, nullFields.hashCode(), "hashCode should be consistent even when custom fields are null");
    }

    @Test
    void hashCode_allNullIncludingName() {
        // everything stays null, including name
        PropertyModel allNull = new PropertyModel();
        int first = allNull.hashCode();
        int second = allNull.hashCode();
        assertEquals(first, second, "hashCode should be deterministic when all fields (including name) are null");
    }

    @Test
    void hashCode_mixedNullAndValues_equalWhenStateIsIdentical() {
        PropertyModel a = new PropertyModel();
        a.setFile(null);
        a.setResource("res.xml");
        a.setScopeStr(null);
        a.setValue("val");
        setName(a, "prop");
        PropertyModel b = new PropertyModel();
        b.setFile(null);
        b.setResource("res.xml");
        b.setScopeStr(null);
        b.setValue("val");
        setName(b, "prop");
        assertEquals(a.hashCode(), b.hashCode(), "Two objects with the same mixture of null and non‑null fields must have identical hash codes");
    }

    @Test
    void hashCode_mixedNullAndValues_changeOneFieldAltersHash() {
        PropertyModel a = new PropertyModel();
        a.setFile(null);
        a.setResource("res.xml");
        a.setScopeStr(null);
        a.setValue("val");
        setName(a, "prop");
        PropertyModel b = new PropertyModel();
        b.setFile(null);
        b.setResource("res.xml");
        b.setScopeStr(null);
        // changed value
        b.setValue("different");
        setName(b, "prop");
        assertNotEquals(a.hashCode(), b.hashCode(), "Changing a single field in a mixed null/value object must change its hash code");
    }

    @Test
    void hashCode_includesSuperHashCode() {
        // Two objects that differ only in the inherited name must have different hash codes
        PropertyModel first = new PropertyModel();
        first.setFile("file");
        first.setResource("res");
        first.setScopeStr("scope");
        first.setValue("val");
        setName(first, "nameA");
        PropertyModel second = new PropertyModel();
        second.setFile("file");
        second.setResource("res");
        second.setScopeStr("scope");
        second.setValue("val");
        // different name
        setName(second, "nameB");
        assertNotEquals(first.hashCode(), second.hashCode(), "Objects with different inherited 'name' values must produce different hash codes");
    }
}