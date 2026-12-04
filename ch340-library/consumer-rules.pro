# Rules applied when an app consumes this library with R8/ProGuard enabled.

# The WCH driver is a closed-source binary and is used through public methods;
# keep it intact.
-keep class cn.wch.ch34xuartdriver.** { *; }

# Keep the public API of the library.
-keep public class com.xpf.ch340_library.** { public *; }
-keep interface com.xpf.ch340_library.** { *; }
