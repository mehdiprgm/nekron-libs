package com.emperor.nekron.libs.preferences.codec;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * A codec that encodes objects to JSON strings and decodes JSON strings back
 * into objects using Gson.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 25
 */
public final class GsonCodec {

    private final Gson gson;

    /**
     * Creates a new codec backed by a default Gson instance.
     */
    public GsonCodec() {
        this.gson = new GsonBuilder().create();
    }

    /**
     * Encodes the given object into its JSON string representation.
     *
     * @param object the object to encode
     * @return the JSON string representation of the object
     */
    public String encode(Object object) {
        return gson.toJson(object);
    }

    /**
     * Decodes the given JSON string into an object of the requested type.
     *
     * @param json the JSON string to decode
     * @param type the class representing the desired object type
     * @param <T>  the object type
     * @return the decoded object
     */
    public <T> T decode(String json, Class<T> type) {
        return gson.fromJson(json, type);
    }
}