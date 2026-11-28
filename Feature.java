package dev.venom.client.module;

public final class Feature {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;

    public Feature(String id, String name, String description, Category category, boolean enabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabled;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public boolean enabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { this.enabled = !this.enabled; }

    public enum Category {
        HUD("HUD"), VISUALS("VISUALS"), INTERFACE("INTERFACE");
        private final String title;
        Category(String title) { this.title = title; }
        public String title() { return title; }
    }
}
