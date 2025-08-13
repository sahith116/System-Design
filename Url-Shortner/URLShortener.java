import java.util.HashMap;
import java.util.Map;

/**
 * A low-level URL shortener implementation suitable for a coding interview.
 * This class handles the core logic of shortening and expanding URLs.
 * It uses in-memory HashMaps for storage, making it self-contained and
 * easy to understand.
 */
public class URLShortener {

    // A map to store the mapping from a short key to a long URL.
    // In a real-world application, this would be a persistent database.
    private final Map<String, String> shortToLongMap;

    // A map to store the mapping from a long URL to a short key.
    // This is to prevent creating multiple short keys for the same long URL.
    private final Map<String, String> longToShortMap;

    // The base characters for our Base62 encoding.
    private static final String BASE62_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    // A counter to generate unique IDs for each URL. This would be a
    // distributed counter or a database sequence in a production system.
    private long counter;

    // The domain for the shortened URLs.
    private final String domain;

    /**
     * Constructor for the URLShortener.
     * @param domain The domain to be used for the shortened URLs (e.g., "http://short.url").
     */
    public URLShortener(String domain) {
        this.shortToLongMap = new HashMap<>();
        this.longToShortMap = new HashMap<>();
        this.counter = 1L;
        this.domain = domain;
    }

    /**
     * Encodes a number into a Base62 string.
     * @param n The number to encode.
     * @return The Base62 encoded string.
     */
    private String base62Encode(long n) {
        StringBuilder sb = new StringBuilder();
        while (n > 0) {
            sb.append(BASE62_CHARS.charAt((int) (n % 62)));
            n /= 62;
        }
        // The result is reversed to get the correct Base62 representation.
        return sb.reverse().toString();
    }

    /**
     * Shortens a given long URL.
     * If the URL has been shortened before, it returns the existing short URL.
     * Otherwise, it generates a new short key, stores the mapping, and returns
     * the new short URL.
     *
     * @param longURL The original, long URL to be shortened.
     * @return The shortened URL.
     */
    public String shortenURL(String longURL) {
        // If we have already shortened this URL, return the existing short URL.
        if (longToShortMap.containsKey(longURL)) {
            return domain + "/" + longToShortMap.get(longURL);
        }

        // Generate a new short key from the counter.
        String shortKey = base62Encode(counter);

        // In a real system, you'd need to handle collisions if you weren't using
        // a simple counter, but for this interview example, the counter guarantees uniqueness.

        // Store the mappings.
        shortToLongMap.put(shortKey, longURL);
        longToShortMap.put(longURL, shortKey);

        // Increment the counter for the next URL.
        counter++;

        return domain + "/" + shortKey;
    }

    /**
     * Expands a given short URL to its original long URL.
     *
     * @param shortURL The shortened URL to be expanded.
     * @return The original long URL, or null if the short URL is not found.
     */
    public String expandURL(String shortURL) {
        // Extract the short key from the full short URL.
        String shortKey = shortURL.substring(domain.length() + 1);
        return shortToLongMap.get(shortKey);
    }

    /**
     * Main method to demonstrate the URLShortener functionality.
     */
    public static void main(String[] args) {
        URLShortener shortener = new URLShortener("http://short.ly");

        String longUrl1 = "https://www.google.com/search?q=java+url+shortener";
        String shortUrl1 = shortener.shortenURL(longUrl1);
        String expandedUrl1 = shortener.expandURL(shortUrl1);

        System.out.println("Original URL: " + longUrl1);
        System.out.println("Shortened URL: " + shortUrl1);
        System.out.println("Expanded URL: " + expandedUrl1);
        System.out.println();

        String longUrl2 = "https://en.wikipedia.org/wiki/URL_shortening";
        String shortUrl2 = shortener.shortenURL(longUrl2);
        String expandedUrl2 = shortener.expandURL(shortUrl2);

        System.out.println("Original URL: " + longUrl2);
        System.out.println("Shortened URL: " + shortUrl2);
        System.out.println("Expanded URL: " + expandedUrl2);
        System.out.println();

        // Demonstrate that shortening the same URL again returns the same short URL.
        String shortUrl1Again = shortener.shortenURL(longUrl1);
        System.out.println("Shortening the first URL again: " + shortUrl1Again);
    }
}
