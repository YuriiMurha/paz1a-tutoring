package sk.upjs.paz1a.tutoring.exercise11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Exercise 11 (part 2) - a playlist: a class that HAS a list of songs (a HAS-A relationship).
 * <p>
 * The songs are kept in the private field {@code songs}, in the order they were added. {@code add}, {@code size}
 * and {@code get} are already done; the methods A-I are yours, ordered from easier (*) to harder (***).
 * Method G ({@code equals} and {@code hashCode}) lives in {@link Song}.
 * <p>
 * Write the loops yourself: no streams, no lambdas ({@code ->}) and no {@code removeIf}. A test checks for that.
 * The lecture is in {@code lectures/topic-11-arraylist.md}.
 */
public class Playlist {

    private final List<Song> songs = new ArrayList<>();

    /**
     * Adds song at the end of the playlist. The same song may be added more than once.
     *
     * @throws IllegalArgumentException if song is null
     */
    public void add(Song song) {
        if (song == null) {
            throw new IllegalArgumentException("Cannot add a null song");
        }
        songs.add(song);
    }

    /** Returns the number of songs in the playlist. */
    public int size() {
        return songs.size();
    }

    /**
     * Returns the song at position index (0 is the first song).
     *
     * @throws IndexOutOfBoundsException if there is no song at index
     */
    public Song get(int index) {
        return songs.get(index);
    }

    /**
     * (*) A: Returns how long the whole playlist plays, in seconds: the sum of the lengths of all songs.
     * An empty playlist plays 0 seconds.
     */
    public int totalSeconds() {
        // TODO: Implement this
        return 0;
    }

    /**
     * (*) B: Returns the longest song. If several songs are equally long, the one that comes FIRST in the playlist.
     * An empty playlist has no longest song: return {@code null}.
     */
    public Song longest() {
        // TODO: Implement this
        return null;
    }

    /**
     * (*) C: Returns a NEW list with the songs of the given artist, in playlist order. Artists are compared
     * exactly (upper and lower case differ). No song by that artist: an empty list. The playlist does not change.
     *
     * @throws IllegalArgumentException if artist is null
     */
    public List<Song> byArtist(String artist) {
        // TODO: Implement this
        return null;
    }

    /**
     * (**) D: Moves the song at position index one place up (towards the start): it swaps places with the song
     * before it. [A, B, C] after {@code moveUp(2)} is [A, C, B]. {@code moveUp(0)} changes nothing: the first
     * song cannot go higher.
     *
     * @throws IndexOutOfBoundsException if there is no song at index (index &lt; 0 or index &gt;= size())
     */
    public void moveUp(int index) {
        // TODO: Implement this
    }

    /**
     * (**) E: Returns the songs as a list, in playlist order. The caller gets a COPY: adding to or removing from
     * the returned list must not change the playlist. (The songs themselves can be shared, because a Song never
     * changes.)
     * <p>
     * Why not just {@code return songs;}? Then the caller would hold an arrow to our private list and could change
     * it behind the playlist's back: the private field would be private only on paper.
     */
    public List<Song> getSongs() {
        // TODO: Implement this
        return null;
    }

    /**
     * (**) F: Removes every song of the given artist from the playlist and returns how many songs were removed.
     * The other songs keep their order. Artists are compared exactly.
     * <p>
     * Careful: removing inside a for-each loop throws a ConcurrentModificationException, and a loop from the front
     * skips the song right after each removed one (lecture, section 5).
     *
     * @throws IllegalArgumentException if artist is null
     */
    public int removeArtist(String artist) {
        // TODO: Implement this
        return 0;
    }

    /**
     * (**) H: Adds song at the end, but only if the playlist does not contain an EQUAL song yet (equal in the sense
     * of {@link Song#equals}). Returns true if the song was added, false if it was already there.
     * <p>
     * Needs {@code Song.equals} (method G) first: {@code contains} and {@code indexOf} ask {@code equals}.
     *
     * @throws IllegalArgumentException if song is null
     */
    public boolean addUnique(Song song) {
        // TODO: Implement this
        return false;
    }

    /**
     * (***) I: Returns a map from every artist in the playlist to the number of songs by that artist.
     * [("Rain", "Ana"), ("Sun", "Bo"), ("Wind", "Ana")] -> {Ana=2, Bo=1}. An empty playlist gives an empty map.
     * Changing the returned map must not change the playlist.
     * <p>
     * Hint: a {@code HashMap<String, Integer>} is a "frequency table": for every song, look up the artist's count
     * so far ({@code get} returns {@code null} for an artist that is not in the map yet) and put back count + 1.
     */
    public Map<String, Integer> songsPerArtist() {
        // TODO: Implement this
        return null;
    }
}
