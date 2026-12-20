package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IncludeModel_setUrl_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly necessary but keeps the pattern consistent.
        includeModel = null;
    }

    @Test
    @DisplayName("setUrl should store the supplied URL and be retrievable via getUrl")
    void testSetUrlStoresValue() {
        // given
        String expectedUrl = "http://example.com/config.xml";
        // when
        includeModel.setUrl(expectedUrl);
        // then
        assertEquals(expectedUrl, includeModel.getUrl(), "The URL set via setUrl should be returned unchanged by getUrl");
    }

    @Test
    @DisplayName("setUrl should allow null values")
    void testSetUrlAcceptsNull() {
        // given
        String expectedUrl = null;
        // when
        includeModel.setUrl(expectedUrl);
        // then
        assertNull(includeModel.getUrl(), "When null is passed to setUrl, getUrl should return null");
    }

    @Test
    @DisplayName("setUrl should not affect other properties")
    void testSetUrlDoesNotAlterOtherFields() {
        // given – initialise other properties with distinct values
        includeModel.setFile("someFile.xml");
        includeModel.setOptional("true");
        includeModel.setResource("someResource");
        String originalFile = includeModel.getFile();
        String originalOptional = includeModel.getOptional();
        String originalResource = includeModel.getResource();
        // when – change only the URL
        includeModel.setUrl("http://example.org/other.xml");
        // then – verify the other properties are untouched
        assertEquals(originalFile, includeModel.getFile(), "Calling setUrl must not change the file property");
        assertEquals(originalOptional, includeModel.getOptional(), "Calling setUrl must not change the optional property");
        assertEquals(originalResource, includeModel.getResource(), "Calling setUrl must not change the resource property");
    }
}
