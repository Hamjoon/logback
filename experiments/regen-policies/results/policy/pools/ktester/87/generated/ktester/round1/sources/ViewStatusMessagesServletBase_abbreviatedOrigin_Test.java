package ch.qos.logback.core.status;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_abbreviatedOrigin_Test {

    private TestServlet servlet;

    /**
     * Concrete implementation of the abstract servlet so we can invoke the package‑private method.
     */
    private static class TestServlet extends ViewStatusMessagesServletBase {

        @Override
        protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
            return "Test Page";
        }

        @Override
        protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
            // not needed for these tests
            return null;
        }
    }

    class CustomOrigin {
    }

    @BeforeEach
    void setupBeforeEach() {
        servlet = new TestServlet();
    }

    @Test
    void abbreviatedOrigin_returnsNullWhenOriginIsNull(@Mock Status status) {
        // GIVEN
        when(status.getOrigin()).thenReturn(null);
        // WHEN
        String result = servlet.abbreviatedOrigin(status);
        // THEN
        assertNull(result, "When the origin is null the method should return null");
    }

    @Test
    void abbreviatedOrigin_returnsSimpleClassNameForStringOrigin(@Mock Status status) {
        // GIVEN
        String origin = "some string";
        when(status.getOrigin()).thenReturn(origin);
        // WHEN
        String result = servlet.abbreviatedOrigin(status);
        // THEN
        assertEquals("String", result, "The method should return the simple class name (without package) of the origin object");
    }

    @Test
    void abbreviatedOrigin_returnsSimpleClassNameForCustomOrigin(@Mock Status status) {
        // GIVEN
        class CustomOrigin {
        }
        CustomOrigin origin = new CustomOrigin();
        when(status.getOrigin()).thenReturn(origin);
        // WHEN
        String result = servlet.abbreviatedOrigin(status);
        // THEN
        assertEquals("CustomOrigin", result, "The method should correctly strip the package prefix and return only the class name");
    }

    /**
     * Passing a {@code null} {@link Status} reference should result in a {@link NullPointerException}
     * because the implementation invokes {@code status.getOrigin()} without a null‑check.
     */
    @Test
    void abbreviatedOrigin_throwsNPEWhenStatusIsNull() {
        // GIVEN
        Status nullStatus = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servlet.abbreviatedOrigin(nullStatus), "Calling abbreviatedOrigin with a null Status should throw NullPointerException");
    }
}
