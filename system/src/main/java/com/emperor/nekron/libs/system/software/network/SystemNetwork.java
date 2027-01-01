package com.emperor.nekron.libs.system.software.network;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Provides utilities for checking network connectivity on the host system.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 25
 */
public class SystemNetwork {
    /**
     * Checks whether internet connectivity is available by probing a default
     * well-known address.
     *
     * @return {@code true} if the internet is reachable, {@code false} otherwise
     */
    public static boolean isInternetAvailable() {
        return isInternetAvailable("https://www.google.com");
    }

    /**
     * Checks whether internet connectivity is available by sending a request to
     * the given address.
     *
     * @param linkAddress the URL to probe for connectivity
     * @return {@code true} if the address responds with a successful status code,
     * {@code false} otherwise
     */
    public static boolean isInternetAvailable(String linkAddress) {
        try {
            URL url = new URL(linkAddress);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);

            int responseCode = connection.getResponseCode();

            connection.disconnect();

            return responseCode >= 200 && responseCode < 400;

        } catch (IOException ex) {
            return false;
        }
    }
}