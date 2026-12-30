package dev.aura;

public class Module {
    public final String name;
    public int key;
    public boolean on;
    boolean wasDown;
    float anim; // 0..1, появление в списке HUD

    Module(String name, int key) {
        this.name = name;
        this.key = key;
    }
}
