package com.khanhchi.gamecube.tools.hooks;
import io.github.libxposed.api.XposedInterface;
public class HookRuntime {
    public void log(String s) {}
    public void error(String s, Throwable t) {}
    public Class<?> type(String s) { return null; }
    public void hook(String c, String m, Class<?> r, XposedInterface.Hooker h, Class<?>... p) {}
}