import ch.qos.logback.core.Context;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_setContext_Test {

//     class ToStringContext implements Context {

        @Override
        public String toString() {
            return "SpecialContext";
        }
    }

//     class BadEqualsContext implements Context {

        @Override
        public boolean equals(Object obj) {
            return false;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    /**
     * Minimal concrete implementation of the abstract {@link DynamicConverter}.
     */
//     private static class TestDynamicConverter extends DynamicConverter<Object> {

//         @Override
//         public String convert(Object event) {
//             // Conversion logic is irrelevant for setContext tests.
//             return null;
//         }
    }

//     class ToStringContext implements Context {

        @Override
        public String toString() {
            return "SpecialContext";
        }
    }

//     class BadEqualsContext implements Context {

        @Override
        public boolean equals(Object obj) {
            return false;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    /**
     * Context implementation whose {@code equals()} always returns {@code false}.
     */
//     @Test
//     void setContext_delegatesToContextAwareBase_andUpdatesContext() {
//         // given: a mock Context and a fresh converter instance
//         Context mockContext = mock(Context.class);
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when: setContext is invoked
//         converter.setContext(mockContext);
//         // then: the converter's ContextAwareBase should hold the same context
//         assertSame(mockContext, converter.getContext(), "DynamicConverter should return the Context that was set via setContext");
//     }

//     @Test
//     void setContext_canBeCalledMultipleTimes_andKeepsLatestContext() {
//         // given
//         Context firstContext = mock(Context.class);
//         Context secondContext = mock(Context.class);
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when
//         converter.setContext(firstContext);
//         assertSame(firstContext, converter.getContext(), "First context should be stored after first call");
//         converter.setContext(secondContext);
//         // then
//         assertSame(secondContext, converter.getContext(), "Second context should replace the first one after a subsequent call");
//     }

//     @Test
//     void setContext_withNull_clearsStoredContext() {
//         // given
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when: set a non‑null context first, then null
//         Context nonNull = mock(Context.class);
//         converter.setContext(nonNull);
//         assertNotNull(converter.getContext(), "Pre‑condition: context should be set");
//         converter.setContext(null);
//         // then
//         assertNull(converter.getContext(), "After calling setContext(null) the stored context must be null");
//     }

//     @Test
//     void setContext_storesExactInstance_withCustomToString() {
//         // given: a Context implementation that overrides toString()
//         class ToStringContext implements Context {
// 
//             @Override
//             public String toString() {
//                 return "SpecialContext";
//             }
//         }
//         Context custom = new ToStringContext();
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when
//         converter.setContext(custom);
//         // then
//         assertSame(custom, converter.getContext(), "The exact Context instance must be stored");
//         assertEquals("SpecialContext", converter.getContext().toString(), "toString() of the stored context should reflect the overridden implementation");
//     }

//     @Test
//     void setContext_idempotentWhenSameInstanceProvidedTwice() {
//         // given
//         Context ctx = mock(Context.class);
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when: set the same instance twice
//         converter.setContext(ctx);
//         Context firstRetrieval = converter.getContext();
//         converter.setContext(ctx);
//         Context secondRetrieval = converter.getContext();
//         // then
//         assertSame(ctx, firstRetrieval, "First retrieval should be the original instance");
//         assertSame(ctx, secondRetrieval, "Second retrieval should still be the same instance");
//         assertSame(firstRetrieval, secondRetrieval, "Reference should not change when the same Context is set again");
//     }

//     @Test
//     void setContext_afterStart_keepsStartedFlagAndUpdatesContext() {
//         // given
//         Context ctxBefore = mock(Context.class);
//         Context ctxAfter = mock(Context.class);
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when: set initial context, start, then set a new context
//         converter.setContext(ctxBefore);
//         // LifeCycle.start() sets started = true
//         converter.start();
//         assertTrue(converter.isStarted(), "Converter must be started after invoking start()");
//         converter.setContext(ctxAfter);
//         // then
//         assertTrue(converter.isStarted(), "Calling setContext after start() must not change the started state");
//         assertSame(ctxAfter, converter.getContext(), "The context after start() must be replaced by the new one");
//     }

//     @Test
//     void setContext_acceptsDynamicProxyImplementingContext() {
//         // given: a java.lang.reflect.Proxy that implements Context
//         InvocationHandler handler = new InvocationHandler() {
// 
//             @Override
//             public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
//                 // Return default values for any method; we only care about reference equality.
//                 if (method.getReturnType().isPrimitive()) {
//                     return 0;
//                 }
//                 return null;
//             }
//         };
//         Context proxyContext = (Context) Proxy.newProxyInstance(Context.class.getClassLoader(), new Class<?>[] { Context.class }, handler);
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when
//         converter.setContext(proxyContext);
//         // then
//         assertSame(proxyContext, converter.getContext(), "Proxy Context instance must be stored unchanged");
//     }

//     @Test
//     void setContext_storesInstanceEvenWhenEqualsIsOverriddenToAlwaysReturnFalse() {
//         // given: a Context implementation whose equals() always returns false
//         class BadEqualsContext implements Context {
// 
//             @Override
//             public boolean equals(Object obj) {
//                 return false;
//             }
// 
//             @Override
//             public int hashCode() {
//                 return System.identityHashCode(this);
//             }
//         }
//         Context weird = new BadEqualsContext();
//         TestDynamicConverter converter = new TestDynamicConverter();
//         // when
//         converter.setContext(weird);
//         // then
//         assertSame(weird, converter.getContext(), "The exact instance must be stored regardless of its equals() implementation");
//         // Verify that equals() is indeed broken (sanity check)
//         assertFalse(weird.equals(weird), "equals() should return false for the same instance");
//     }
}