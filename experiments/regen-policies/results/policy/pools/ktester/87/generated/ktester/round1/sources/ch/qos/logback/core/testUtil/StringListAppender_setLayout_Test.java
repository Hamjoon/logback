package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class StringListAppender_setLayout_Test {

    private StringListAppender<Object> appender;

    @Mock
    private Layout<Object> mockLayout;

    /**
     * Minimal stub implementation of {@link Layout}. All methods are no‑ops because
     * the tests focus solely on the storage behaviour of {@code setLayout}/{@code getLayout}.
     */
    private static class SimpleLayout<E> implements Layout<E> {

        // ---------------------------------------------------------------------
        // Layout<E> contract
        // ---------------------------------------------------------------------
        @Override
        public String doLayout(E event) {
            return null;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }

        // ---------------------------------------------------------------------
        // LifeCycle contract (inherited via Layout)
        // ---------------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // ---------------------------------------------------------------------
        // ContextAware contract (required by Layout)
        // ---------------------------------------------------------------------
        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }
    }

    /**
     * Another concrete Layout used to verify that a later {@code setLayout}
     * call overwrites a previously stored layout.
     */
    private static class AnotherSimpleLayout<E> extends SimpleLayout<E> {
        // No additional behaviour needed for the test
    }

    /**
     * Layout implementation that holds a mutable piece of state. This allows
     * us to assert that {@code setLayout} does not modify the instance.
     */
    private static class StatefulLayout<E> implements Layout<E> {

        private final String state;

        StatefulLayout(String state) {
            this.state = state;
        }

        String getState() {
            return state;
        }

        // ---------------------------------------------------------------------
        // Layout<E> contract
        // ---------------------------------------------------------------------
        @Override
        public String doLayout(E event) {
            return null;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }

        // ---------------------------------------------------------------------
        // LifeCycle contract
        // ---------------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // ---------------------------------------------------------------------
        // ContextAware contract
        // ---------------------------------------------------------------------
        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and the appender under test
        MockitoAnnotations.openMocks(this);
        appender = new StringListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid interference between tests
        appender = null;
        mockLayout = null;
    }

    static Stream<Layout<?>> genericLayoutProvider() {
        return Stream.of(new SimpleLayout<String>(), new SimpleLayout<Integer>());
    }

    @Test
    void setLayout_assignsProvidedLayout() {
        // given: a mock Layout (already prepared by @Mock)
        // when
        appender.setLayout(mockLayout);
        // then
        assertSame(mockLayout, appender.getLayout(), "The layout set via setLayout should be returned by getLayout");
    }

    @Test
    void setLayout_allowsNullLayout() {
        // given: a previously set non‑null layout
        appender.setLayout(mockLayout);
        assertNotNull(appender.getLayout());
        // when
        appender.setLayout(null);
        // then
        assertNull(appender.getLayout(), "Setting a null layout should result in getLayout returning null");
    }

    /**
     * Verify that a concrete Layout implementation (SimpleLayout) is stored
     * and returned unchanged.
     */
    @Test
    void setLayout_withSimpleLayout_returnsSameInstance() {
        SimpleLayout<Object> simple = new SimpleLayout<>();
        appender.setLayout(simple);
        assertSame(simple, appender.getLayout(), "getLayout should return the exact SimpleLayout instance that was set");
    }

    /**
     * Setting a layout to null after a non‑null layout must clear the reference.
     */
    @Test
    void setLayout_nullAfterNonNull_clearsReference() {
        SimpleLayout<Object> simple = new SimpleLayout<>();
        appender.setLayout(simple);
        assertNotNull(appender.getLayout());
        appender.setLayout(null);
        assertNull(appender.getLayout(), "After setting a null layout the internal reference must be cleared");
    }

    /**
     * The second call to setLayout must replace the previously stored layout.
     */
    @Test
    void setLayout_overridePreviousLayout_returnsSecondInstance() {
        SimpleLayout<Object> first = new SimpleLayout<>();
        AnotherSimpleLayout<Object> second = new AnotherSimpleLayout<>();
        appender.setLayout(first);
        assertSame(first, appender.getLayout(), "First layout should be stored correctly");
        appender.setLayout(second);
        assertSame(second, appender.getLayout(), "Second layout should overwrite the first one");
    }

    /**
     * Ensure that setLayout works with different generic type arguments.
     */
    @ParameterizedTest
    @MethodSource("genericLayoutProvider")
    <T> void setLayout_withVariousGenericTypes_returnsSameInstance(Layout<T> layout) {
        // Use a StringListAppender that matches the generic type of the layout
        StringListAppender<T> genericAppender = new StringListAppender<>();
        genericAppender.setLayout(layout);
        assertSame(layout, genericAppender.getLayout(), "Layout instance should be stored unchanged for generic type " + layout.getClass());
    }

    @Test
    void setLayout_withStatefulLayout_preservesInternalState() {
        StatefulLayout<Object> stateful = new StatefulLayout<>("initial");
        appender.setLayout(stateful);
        Layout<Object> retrieved = appender.getLayout();
        assertSame(stateful, retrieved, "The stored layout must be the exact StatefulLayout instance passed in");
        assertEquals("initial", ((StatefulLayout<?>) retrieved).getState(), "StatefulLayout's internal state must remain unchanged after setLayout");
    }

    @Test
    void setLayout_statefulLayoutOverride_secondInstanceReturned() {
        StatefulLayout<Object> first = new StatefulLayout<>("first");
        StatefulLayout<Object> second = new StatefulLayout<>("second");
        // first assignment
        appender.setLayout(first);
        assertSame(first, appender.getLayout(), "First StatefulLayout should be stored");
        // second assignment – should replace the first
        appender.setLayout(second);
        Layout<Object> retrieved = appender.getLayout();
        assertSame(second, retrieved, "Second StatefulLayout should replace the first one");
        assertEquals("second", ((StatefulLayout<?>) retrieved).getState(), "The retained StatefulLayout must have the state of the second instance");
    }
}
