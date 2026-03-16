package com.example.Testing;
import java.util.Set;
import java.util.HashSet;

public class LargeValueCheck {
    public static void main(String[] args) {
        // Suppose these are the large lists you want to check against
        Set<String> validStores = new HashSet<>();
        Set<String> validItems = new HashSet<>();

        // Fill the sets - this can be done programmatically or loaded from a file/db
        validStores.add("A");
        validStores.add("B");
        // add up to 1000+ stores here...

        validItems.add("apple");
        validItems.add("app");
        // add up to 1000+ items here...

        // Example JSON parsed values
        String store = "A";
        String item = "banana";

        if (validStores.contains(store) || validItems.contains(item)) {
            System.out.println("Found matching store or item!");
        }
    }
}
