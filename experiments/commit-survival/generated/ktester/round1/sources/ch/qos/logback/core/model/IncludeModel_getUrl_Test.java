package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class IncludeModel_getUrl_Test {

    /**
     * Instance under test, created before each test method.
     */
    private IncludeModel includeModel;

    /**
     * Executed before each test – creates a fresh IncludeModel instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        includeModel = new IncludeModel();
    }

    /**
     * Executed after each test – clears the reference (helps GC, not strictly necessary).
     */
    @AfterEach
    void teardownAfterEach() {
        includeModel = null;
    }

    /**
     * Verify that a newly created IncludeModel returns {@code null} for {@code getUrl()}.
     */
    @Test
    void getUrl_ShouldReturnNull_WhenNotSet() {
        // given – includeModel is already instantiated in @BeforeEach
        // when
        String result = includeModel.getUrl();
        // then
        assertNull(result, "Expected getUrl() to return null when no URL has been set");
    }

    /**
     * Verify that {@code getUrl()} returns the value previously supplied via {@code setUrl()}.
     */
    @Test
    void getUrl_ShouldReturnSetValue() {
        // given
        String expectedUrl = "http://example.com/config.xml";
        includeModel.setUrl(expectedUrl);
        // when
        String actualUrl = includeModel.getUrl();
        // then
        assertEquals(expectedUrl, actualUrl, "getUrl() should return the exact URL that was set via setUrl()");
    }
}
