package com.bschoolland.services;

import com.bschoolland.models.Armor;
import com.bschoolland.models.Health;
import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides JSON file read/write operations for the store inventory.
 * Handles polymorphic serialization and deserialization of {@link SalableProduct}
 * subtypes (Weapon, Armor, Health) using a "type" discriminator field.
 *
 * @author Benjamin Schoolland
 * @version 1.0
 */
public class FileService {

    /** The default file path for storing inventory data. */
    private static final String DEFAULT_FILE_PATH = "inventory.json";

    /** The Gson instance configured for polymorphic SalableProduct handling. */
    private final Gson gson;

    /**
     * Constructs a new FileService with a Gson instance configured
     * for polymorphic SalableProduct serialization.
     */
    public FileService() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(SalableProduct.class, new SalableProductSerializer())
                .registerTypeAdapter(SalableProduct.class, new SalableProductDeserializer())
                .setPrettyPrinting()
                .create();
    }

    /**
     * Serializes a list of salable products to a JSON string.
     *
     * @param products the list of products to serialize
     * @return the JSON string representation
     */
    public String toJson(List<SalableProduct> products) {
        Type listType = new TypeToken<List<SalableProduct>>() {}.getType();
        return gson.toJson(products, listType);
    }

    /**
     * Deserializes a JSON string into a list of salable products.
     *
     * @param json the JSON string to deserialize
     * @return the list of deserialized products
     */
    public List<SalableProduct> fromJson(String json) {
        Type listType = new TypeToken<List<SalableProduct>>() {}.getType();
        List<SalableProduct> result = gson.fromJson(json, listType);
        return result != null ? result : new ArrayList<>();
    }

    /**
     * Writes a list of salable products to the default inventory file.
     *
     * @param products the list of products to save
     * @throws IOException if an I/O error occurs
     */
    public void saveToFile(List<SalableProduct> products) throws IOException {
        saveToFile(products, DEFAULT_FILE_PATH);
    }

    /**
     * Writes a list of salable products to the specified file.
     *
     * @param products the list of products to save
     * @param filePath the path of the file to write to
     * @throws IOException if an I/O error occurs
     */
    public void saveToFile(List<SalableProduct> products, String filePath) throws IOException {
        try (Writer writer = new FileWriter(filePath)) {
            writer.write(toJson(products));
        }
    }

    /**
     * Reads a list of salable products from the default inventory file.
     *
     * @return the list of products loaded from the file
     * @throws IOException if an I/O error occurs
     */
    public List<SalableProduct> loadFromFile() throws IOException {
        return loadFromFile(DEFAULT_FILE_PATH);
    }

    /**
     * Reads a list of salable products from the specified file.
     *
     * @param filePath the path of the file to read from
     * @return the list of products loaded from the file
     * @throws IOException if an I/O error occurs
     */
    public List<SalableProduct> loadFromFile(String filePath) throws IOException {
        try (Reader reader = new FileReader(filePath)) {
            StringBuilder sb = new StringBuilder();
            char[] buffer = new char[1024];
            int charsRead;
            while ((charsRead = reader.read(buffer)) != -1) {
                sb.append(buffer, 0, charsRead);
            }
            return fromJson(sb.toString());
        }
    }

    /**
     * Custom serializer that adds a "type" field to each SalableProduct
     * so the correct subclass can be reconstructed during deserialization.
     */
    private static class SalableProductSerializer implements JsonSerializer<SalableProduct> {
        @Override
        public JsonElement serialize(SalableProduct src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            if (src instanceof Weapon) {
                obj.addProperty("type", "Weapon");
                Weapon w = (Weapon) src;
                obj.addProperty("damage", w.getDamage());
            } else if (src instanceof Armor) {
                obj.addProperty("type", "Armor");
                Armor a = (Armor) src;
                obj.addProperty("defense", a.getDefense());
            } else if (src instanceof Health) {
                obj.addProperty("type", "Health");
                Health h = (Health) src;
                obj.addProperty("healAmount", h.getHealAmount());
            } else {
                obj.addProperty("type", "SalableProduct");
            }
            obj.addProperty("id", src.getId());
            obj.addProperty("name", src.getName());
            obj.addProperty("description", src.getDescription());
            obj.addProperty("price", src.getPrice());
            obj.addProperty("quantity", src.getQuantity());
            return obj;
        }
    }

    /**
     * Custom deserializer that reads the "type" field and constructs
     * the appropriate SalableProduct subclass.
     */
    private static class SalableProductDeserializer implements JsonDeserializer<SalableProduct> {
        @Override
        public SalableProduct deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            String type = obj.has("type") ? obj.get("type").getAsString() : "SalableProduct";
            String name = obj.get("name").getAsString();
            String description = obj.get("description").getAsString();
            double price = obj.get("price").getAsDouble();
            int quantity = obj.get("quantity").getAsInt();
            int id = obj.has("id") ? obj.get("id").getAsInt() : 0;

            SalableProduct product;
            switch (type) {
                case "Weapon":
                    int damage = obj.get("damage").getAsInt();
                    product = new Weapon(name, description, price, quantity, damage);
                    break;
                case "Armor":
                    int defense = obj.get("defense").getAsInt();
                    product = new Armor(name, description, price, quantity, defense);
                    break;
                case "Health":
                    int healAmount = obj.get("healAmount").getAsInt();
                    product = new Health(name, description, price, quantity, healAmount);
                    break;
                default:
                    product = new SalableProduct(name, description, price, quantity);
                    break;
            }
            product.setId(id);
            return product;
        }
    }
}
