package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LayoutBase_getContentType_Test {

    /**
     * Instance of a concrete {@code LayoutBase} used in the tests.
     */
    private LayoutBase<Object> layout;

    /**
     * Mocked {@link Context} used for the {@code setContext} test case.
     */
    @Mock
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of LayoutBase.
        layout = new LayoutBase<Object>() {

            @Override
            public String doLayout(Object event) {
                // The concrete implementation is irrelevant for the getContentType test.
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the instance for GC and guard against accidental reuse.
        layout = null;
    }

    @Test
    void getContentType_returnsTextPlain() {
        // given – layout instance is already created in @BeforeEach
        // when
        String contentType = layout.getContentType();
        // then
        assertEquals("text/plain", contentType, "LayoutBase#getContentType() should always return \"text/plain\"");
    }

    /**
     * Baseline verification that a freshly instantiated LayoutBase subclass returns the
     * default content type.
     */
    @Test
    void getContentType_returnsTextPlain_byDefault() {
        // when
        String contentType = layout.getContentType();
        // then
        assertEquals("text/plain", contentType, "LayoutBase#getContentType() should always return \"text/plain\"");
    }

    /**
     * Verify that setting file/presentation headers and footers does not change the
     * content type.
     */
    @Test
    void getContentType_unchangedAfterSettingHeadersAndFooters() {
        // given – mutate the layout state
        layout.setFileHeader("FILE_HEADER");
        layout.setFileFooter("FILE_FOOTER");
        layout.setPresentationHeader("PRESENTATION_HEADER");
        layout.setPresentationFooter("PRESENTATION_FOOTER");
        // when
        String contentType = layout.getContentType();
        // then
        assertEquals("text/plain", contentType, "Content type must remain \"text/plain\" after setting headers/footers");
    }

    /**
     * Verify that invoking {@code start()} does not affect the content type.
     */
    @Test
    void getContentType_unchangedAfterStart() {
        // given – start the layout
        layout.start();
        // when
        String contentType = layout.getContentType();
        // then
        assertEquals("text/plain", contentType, "Content type must remain \"text/plain\" after calling start()");
    }

    /**
     * Verify that invoking {@code stop()} does not affect the content type.
     */
    @Test
    void getContentType_unchangedAfterStop() {
        // given – stop the layout (even if it was never started)
        layout.stop();
        // when
        String contentType = layout.getContentType();
        // then
        assertEquals("text/plain", contentType, "Content type must remain \"text/plain\" after calling stop()");
    }

    /**
     * Verify that assigning a {@link Context} via {@code setContext} does not change the
     * content type.
     */
    @Test
    void getContentType_unchangedAfterSetContext() {
        // given – inject a mocked Context
        layout.setContext(mockContext);
        // ensure we don't accidentally use the mock
        verifyNoInteractions(mockContext);
        // when
        String contentType = layout.getContentType();
        // then
        assertEquals("text/plain", contentType, "Content type must remain \"text/plain\" after setting a Context");
    }

    /**
     * Verify that repeated invocations of {@code getContentType()} consistently return
     * the same value.
     */
    @Test
    void getContentType_consistentAcrossMultipleCalls() {
        // when – call the method several times
        String firstCall = layout.getContentType();
        String secondCall = layout.getContentType();
        String thirdCall = layout.getContentType();
        // then – all results must be identical
        assertAll(() -> assertEquals("text/plain", firstCall, "First call should return \"text/plain\""), () -> assertEquals("text/plain", secondCall, "Second call should return \"text/plain\""), () -> assertEquals("text/plain", thirdCall, "Third call should return \"text/plain\""));
    }
}
