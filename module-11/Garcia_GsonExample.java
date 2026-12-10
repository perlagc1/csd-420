/*
 * Name: Perla Garcia Cavazos
 * Date: December 10, 2026
 * Course: CSD 420 - Advanced Java Programming
 * Assignment: Module 11.2 - JSON
 *
 * Description:
 * This program demonstrates JSON serialization and
 * deserialization using the Google Gson library.
 * It also demonstrates how transient fields are
 * excluded from JSON serialization.
 *
 * Source: Google Gson User Guide - Object Examples
 * https://github.com/google/gson/blob/main/UserGuide.md#object-examples
 *
 * Adapted from the original BagOfPrimitives example
 * to create a standalone executable Java program.
 */

import com.google.gson.Gson;

public class Garcia_GsonExample {

    // Class adapted from the official Gson User Guide.
    static class BagOfPrimitives {

        private int value1 = 1;
        private String value2 = "abc";
        private transient int value3 = 3;

        BagOfPrimitives() {
            // No-argument constructor.
        }
    }

    public static void main(String[] args) {

        // Create a Java object and a Gson instance.
        BagOfPrimitives obj = new BagOfPrimitives();
        Gson gson = new Gson();

        // Convert the Java object into JSON.
        String json = gson.toJson(obj);

        System.out.println("Google Gson JSON Example");
        System.out.println("------------------------");

        System.out.println("\nSerialization:");
        System.out.println(json);

        // Convert JSON back into a Java object.
        BagOfPrimitives obj2 =
                gson.fromJson(json, BagOfPrimitives.class);

        System.out.println("\nDeserialization:");
        System.out.println("Value 1: " + obj2.value1);
        System.out.println("Value 2: " + obj2.value2);
        System.out.println("Value 3: " + obj2.value3);

        // Explain why the transient field is excluded.
        System.out.println("\nTransient Field:");
        System.out.println(
                "Value 3 is excluded from JSON serialization.");

        System.out.println("\nProgram completed successfully.");
    }
}