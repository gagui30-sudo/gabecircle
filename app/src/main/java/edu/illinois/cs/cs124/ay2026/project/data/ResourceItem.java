package edu.illinois.cs.cs124.ay2026.project.data;

/** A single mental health resource — either a phone number or a web link. */
public class ResourceItem {

    public enum Type { PHONE, URL }

    public final String title;
    public final String description;
    /** Phone digits (no formatting) or full URL. */
    public final String contact;
    public final Type type;

    public ResourceItem(String title, String description, String contact, Type type) {
        this.title = title;
        this.description = description;
        this.contact = contact;
        this.type = type;
    }
}
