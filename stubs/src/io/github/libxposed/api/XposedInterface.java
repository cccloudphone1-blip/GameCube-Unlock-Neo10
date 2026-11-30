package io.github.libxposed.api;
public interface XposedInterface {
    public interface Hooker {
        Object intercept(Chain chain) throws Throwable;
    }
    public interface Chain {
        Object proceed() throws Throwable;
        Object proceed(Object[] args) throws Throwable;
        Object getArg(int index);
        Object getThisObject();
    }
}