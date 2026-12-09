package sk.upjs.paz1a.tutoring.exercise11;

/**
 * Exercise 11 (part 2) - one song of a {@link Playlist}.
 * <p>
 * The constructor, the getters and {@code toString} are already done. A song never changes after it is created
 * (there are no setters), just like a String. Your job here is method G of the playlist: {@code equals} and
 * {@code hashCode}.
 */
public class Song {

    private final String title;
    private final String artist;
    private final int seconds;

    /**
     * @throws IllegalArgumentException if title or artist is null or blank, or seconds is not positive
     */
    public Song(String title, String artist, int seconds) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("A song needs a title");
        }
        if (artist == null || artist.isBlank()) {
            throw new IllegalArgumentException("A song needs an artist");
        }
        if (seconds <= 0) {
            throw new IllegalArgumentException("A song must be longer than 0 seconds, got " + seconds);
        }
        this.title = title;
        this.artist = artist;
        this.seconds = seconds;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public int getSeconds() {
        return seconds;
    }

    /**
     * (**) G: Two songs are equal when they have the same title, the same artist and the same length. It does not
     * matter whether they are the same object: {@code new Song("Rain", "Ana", 200)} equals another
     * {@code new Song("Rain", "Ana", 200)}. Titles and artists are compared exactly (upper and lower case differ).
     * <p>
     * A song is never equal to {@code null} or to an object that is not a Song. The lecture (section 7) shows the
     * steps; IntelliJ can generate the method too (Code - Generate - equals() and hashCode()), but write it yourself
     * first.
     */
    @Override
    public boolean equals(Object obj) {
        // TODO: Implement this
        return false;
    }

    /**
     * (**) G: Equal songs (see {@link #equals}) must return the same number. Different songs should usually return
     * different numbers: {@code return 0;} keeps the rule, but makes a HashSet or HashMap of songs very slow.
     * Build the number from the same three fields that {@code equals} compares.
     */
    @Override
    public int hashCode() {
        // TODO: Implement this
        return 0;
    }

    @Override
    public String toString() {
        return "Song{title='" + title + "', artist='" + artist + "', seconds=" + seconds + "}";
    }
}
