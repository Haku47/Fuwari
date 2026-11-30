# Fuwari R8 Full Mode Rules
-keepattributes *Annotation*
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keep,includedescriptorclasses class io.github.haku47.fuwari.data.model.** { *; }
-dontwarn kotlinx.serialization.**
