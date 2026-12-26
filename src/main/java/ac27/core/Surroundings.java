package ac27.core;

import java.util.Set;

/** What the server's world looks like around a player. */
public record Surroundings(Set<Contact> contacts) {

    public Surroundings {
        contacts = Set.copyOf(contacts);
    }

    public static Surroundings of(Contact... contacts) {
        return new Surroundings(Set.of(contacts));
    }

    /** True if at least one of these is present. */
    public boolean hasAny(Contact... wanted) {
        for (Contact contact : wanted) {
            if (contacts.contains(contact)) {
                return true;
            }
        }
        return false;
    }
}
