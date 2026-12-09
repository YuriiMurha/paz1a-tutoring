package sk.upjs.paz1a.tutoring.exercise11;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class PlaylistTest {

    private static final Song RAIN = new Song("Rain", "Ana", 200);
    private static final Song SUN = new Song("Sun", "Bo", 150);
    private static final Song WIND = new Song("Wind", "Ana", 95);
    private static final Song SNOW = new Song("Snow", "Cy", 240);
    private static final Song FOG = new Song("Fog", "Ana", 240);

    private static Playlist playlistOf(Song... songs) {
        Playlist playlist = new Playlist();
        for (Song song : songs) {
            playlist.add(song);
        }
        return playlist;
    }

    /** The titles in playlist order. (Comparing titles works before Song.equals is written.) */
    private static List<String> titles(Playlist playlist) {
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < playlist.size(); i++) {
            titles.add(playlist.get(i).getTitle());
        }
        return titles;
    }

    private static List<String> titles(List<Song> songs) {
        assertNotNull(songs, "Return a list, not null");
        List<String> titles = new ArrayList<>();
        for (Song song : songs) {
            titles.add(song.getTitle());
        }
        return titles;
    }

    // ---------- (*) A: totalSeconds ----------

    @Test
    void totalOfThreeSongs() {
        assertEquals(445, playlistOf(RAIN, SUN, WIND).totalSeconds());
    }

    @Test
    void songAddedTwiceCountsTwice() {
        assertEquals(400, playlistOf(RAIN, RAIN).totalSeconds());
    }

    @Test
    void emptyPlaylistPlaysZeroSeconds() {
        assertEquals(0, new Playlist().totalSeconds());
    }

    // ---------- (*) B: longest ----------

    @Test
    void longestInTheMiddle() {
        assertSame(RAIN, playlistOf(SUN, RAIN, WIND).longest());
    }

    @Test
    void longestAtTheEnd() {
        assertSame(SNOW, playlistOf(WIND, SUN, SNOW).longest(), "Does your loop reach the last song?");
    }

    @Test
    void tieGivesTheFirstSong() {
        assertSame(SNOW, playlistOf(WIND, SNOW, FOG).longest(), "Snow and Fog are equally long: return the FIRST one");
        assertSame(FOG, playlistOf(FOG, SNOW).longest());
    }

    @Test
    void longestOfOneSong() {
        assertSame(WIND, playlistOf(WIND).longest());
    }

    @Test
    void emptyPlaylistHasNoLongestSong() {
        assertNull(new Playlist().longest());
    }

    // ---------- (*) C: byArtist ----------

    @Test
    void byArtistKeepsPlaylistOrder() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND, SNOW, FOG);
        assertEquals(List.of("Rain", "Wind", "Fog"), titles(playlist.byArtist("Ana")));
        assertEquals(List.of("Sun"), titles(playlist.byArtist("Bo")));
    }

    @Test
    void unknownArtistGivesEmptyList() {
        List<Song> songs = playlistOf(RAIN, SUN).byArtist("Zed");
        assertNotNull(songs, "Return an empty list, not null");
        assertTrue(songs.isEmpty());
    }

    @Test
    void byArtistIsCaseSensitive() {
        assertTrue(titles(playlistOf(RAIN, SUN).byArtist("ana")).isEmpty(), "\"ana\" is not \"Ana\"");
    }

    @Test
    void byArtistComparesTheCharacters() {
        String typed = new String("Ana");
        assertEquals(List.of("Rain", "Wind"), titles(playlistOf(RAIN, SUN, WIND).byArtist(typed)),
                "Compare Strings with equals, not ==");
    }

    @Test
    void byArtistLeavesThePlaylistAlone() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND);
        List<Song> anas = playlist.byArtist("Ana");
        assertNotNull(anas);
        anas.clear();
        assertEquals(List.of("Rain", "Sun", "Wind"), titles(playlist), "Return a NEW list");
    }

    @Test
    void byArtistRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> playlistOf(RAIN).byArtist(null));
    }

    // ---------- (**) D: moveUp ----------

    @Test
    void moveTheLastSongUp() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND);
        playlist.moveUp(2);
        assertEquals(List.of("Rain", "Wind", "Sun"), titles(playlist));
    }

    @Test
    void moveTheSecondSongUp() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND);
        playlist.moveUp(1);
        assertEquals(List.of("Sun", "Rain", "Wind"), titles(playlist));
    }

    @Test
    void moveUpTwice() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND);
        playlist.moveUp(2);
        playlist.moveUp(1);
        assertEquals(List.of("Wind", "Rain", "Sun"), titles(playlist));
    }

    @Test
    void firstSongCannotGoHigher() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND);
        playlist.moveUp(0);
        assertEquals(List.of("Rain", "Sun", "Wind"), titles(playlist));
    }

    @Test
    void moveUpRejectsMissingIndexes() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND);
        assertThrows(IndexOutOfBoundsException.class, () -> playlist.moveUp(3));
        assertThrows(IndexOutOfBoundsException.class, () -> playlist.moveUp(-1));
        assertEquals(List.of("Rain", "Sun", "Wind"), titles(playlist));
    }

    @Test
    void moveUpInAnEmptyPlaylist() {
        assertThrows(IndexOutOfBoundsException.class, () -> new Playlist().moveUp(0),
                "An empty playlist has no song at index 0: check the index BEFORE the 'first song' case");
    }

    // ---------- (**) E: getSongs ----------

    @Test
    void getSongsInPlaylistOrder() {
        assertEquals(List.of("Sun", "Rain", "Wind"), titles(playlistOf(SUN, RAIN, WIND).getSongs()));
    }

    @Test
    void getSongsReturnsACopy() {
        Playlist playlist = playlistOf(RAIN, SUN);
        List<Song> songs = playlist.getSongs();
        assertNotNull(songs);
        songs.add(WIND);
        songs.remove(0);
        assertEquals(List.of("Rain", "Sun"), titles(playlist),
                "The caller changed the returned list and the playlist changed too: return a COPY of the list");
    }

    @Test
    void everyCallGivesANewList() {
        Playlist playlist = playlistOf(RAIN);
        assertNotSame(playlist.getSongs(), playlist.getSongs());
    }

    @Test
    void getSongsOfEmptyPlaylist() {
        List<Song> songs = new Playlist().getSongs();
        assertNotNull(songs, "Return an empty list, not null");
        assertTrue(songs.isEmpty());
    }

    // ---------- (**) F: removeArtist ----------

    @Test
    void removesEverySongOfTheArtist() {
        Playlist playlist = playlistOf(RAIN, WIND, SUN, FOG, SNOW);
        int[] removed = new int[1];
        assertDoesNotThrow(() -> removed[0] = playlist.removeArtist("Ana"),
                "Removing inside a for-each loop throws ConcurrentModificationException (lecture, section 5)");
        assertEquals(List.of("Sun", "Snow"), titles(playlist),
                "Rain and Wind are neighbours: a loop from the front skips the song after each removed one");
        assertEquals(3, removed[0], "Return how many songs were removed");
    }

    @Test
    void removeUnknownArtist() {
        Playlist playlist = playlistOf(RAIN, SUN);
        assertEquals(0, playlist.removeArtist("Zed"));
        assertEquals(List.of("Rain", "Sun"), titles(playlist));
    }

    @Test
    void removeTheOnlyArtist() {
        Playlist playlist = playlistOf(RAIN, WIND, FOG);
        assertEquals(3, playlist.removeArtist("Ana"));
        assertEquals(0, playlist.size());
    }

    @Test
    void removeArtistIsCaseSensitive() {
        Playlist playlist = playlistOf(RAIN, SUN);
        assertEquals(0, playlist.removeArtist("ana"));
        assertEquals(2, playlist.size());
    }

    @Test
    void removeArtistComparesTheCharacters() {
        Playlist playlist = playlistOf(RAIN, SUN, WIND);
        assertEquals(1, playlist.removeArtist(new String("Bo")), "Compare Strings with equals, not ==");
        assertEquals(List.of("Rain", "Wind"), titles(playlist));
    }

    @Test
    void removeFromEmptyPlaylist() {
        assertEquals(0, new Playlist().removeArtist("Ana"));
    }

    @Test
    void removeArtistRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> playlistOf(RAIN).removeArtist(null));
    }

    // ---------- (**) G: Song.equals and Song.hashCode ----------

    @Test
    void songEqualsItself() {
        assertTrue(RAIN.equals(RAIN));
    }

    @Test
    void songsWithTheSameDataAreEqual() {
        Song a = new Song("Rain", "Ana", 200);
        Song b = new Song("Rain", "Ana", 200);
        assertTrue(a.equals(b), "Two different objects with the same title, artist and length are equal");
        assertTrue(b.equals(a));
    }

    @Test
    void equalsComparesTheCharactersOfTheTitle() {
        Song typed = new Song(new String("Rain"), new String("Ana"), 200);
        assertTrue(RAIN.equals(typed), "Compare the String fields with equals, not ==");
    }

    @Test
    void differentTitleArtistOrLengthIsNotEqual() {
        assertFalse(RAIN.equals(new Song("Rain!", "Ana", 200)), "different title");
        assertFalse(RAIN.equals(new Song("Rain", "Bo", 200)), "different artist");
        assertFalse(RAIN.equals(new Song("Rain", "Ana", 201)), "different length");
    }

    @Test
    void equalsIsCaseSensitive() {
        assertFalse(RAIN.equals(new Song("rain", "Ana", 200)));
    }

    @Test
    void songIsNotEqualToNull() {
        assertFalse(assertDoesNotThrow(() -> RAIN.equals(null), "equals(null) must return false, not crash"));
    }

    @Test
    void songIsNotEqualToAnotherType() {
        assertFalse(assertDoesNotThrow(() -> RAIN.equals("Rain"), "Check the type before you cast"));
    }

    @Test
    void equalSongsHaveEqualHashCodes() {
        assertEquals(new Song("Rain", "Ana", 200).hashCode(), new Song("Rain", "Ana", 200).hashCode(),
                "Equal objects must return the same hashCode");
        assertEquals(RAIN.hashCode(), new Song(new String("Rain"), new String("Ana"), 200).hashCode());
    }

    @Test
    void differentSongsUsuallyHaveDifferentHashCodes() {
        Set<Integer> codes = new HashSet<>();
        for (int i = 1; i <= 20; i++) {
            codes.add(new Song("Track " + i, "Ana", 100 + i).hashCode());
        }
        assertTrue(codes.size() >= 15,
                "20 different songs gave only " + codes.size() + " different hash codes: build it from the fields");
    }

    @Test
    void hashSetFindsAnEqualSong() {
        Set<Song> set = new HashSet<>();
        set.add(new Song("Rain", "Ana", 200));
        assertTrue(set.contains(new Song("Rain", "Ana", 200)), "A HashSet needs BOTH equals and hashCode");
        set.add(new Song("Rain", "Ana", 200));
        assertEquals(1, set.size(), "Equal songs are stored only once in a set");
    }

    // ---------- (**) H: addUnique ----------

    @Test
    void addUniqueAddsANewSong() {
        Playlist playlist = playlistOf(RAIN);
        assertTrue(playlist.addUnique(SUN));
        assertEquals(List.of("Rain", "Sun"), titles(playlist), "Add the new song at the end");
    }

    @Test
    void addUniqueRefusesAnEqualSong() {
        Playlist playlist = playlistOf(RAIN, SUN);
        assertFalse(playlist.addUnique(new Song("Rain", "Ana", 200)),
                "An EQUAL song is already there (contains uses Song.equals - write method G first)");
        assertEquals(2, playlist.size());
    }

    @Test
    void addUniqueRefusesTheSameObject() {
        Playlist playlist = playlistOf(RAIN);
        assertFalse(playlist.addUnique(RAIN));
        assertEquals(1, playlist.size());
    }

    @Test
    void sameTitleByAnotherArtistIsNew() {
        Playlist playlist = playlistOf(RAIN);
        assertTrue(playlist.addUnique(new Song("Rain", "Bo", 200)));
        assertEquals(2, playlist.size());
    }

    @Test
    void addUniqueToEmptyPlaylist() {
        Playlist playlist = new Playlist();
        assertTrue(playlist.addUnique(WIND));
        assertSame(WIND, playlist.get(0));
    }

    @Test
    void addUniqueRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Playlist().addUnique(null));
    }

    // ---------- (***) I: songsPerArtist ----------

    @Test
    void countsSongsPerArtist() {
        assertEquals(Map.of("Ana", 2, "Bo", 1), playlistOf(RAIN, SUN, WIND).songsPerArtist());
    }

    @Test
    void countsEveryArtist() {
        assertEquals(Map.of("Ana", 3, "Bo", 1, "Cy", 1), playlistOf(RAIN, SUN, WIND, SNOW, FOG).songsPerArtist());
    }

    @Test
    void artistsDifferInCase() {
        Song quiet = new Song("Hush", "ana", 120);
        assertEquals(Map.of("Ana", 1, "ana", 1), playlistOf(RAIN, quiet).songsPerArtist());
    }

    @Test
    void songAddedTwiceIsCountedTwice() {
        assertEquals(Map.of("Ana", 2), playlistOf(RAIN, RAIN).songsPerArtist());
    }

    @Test
    void emptyPlaylistGivesEmptyMap() {
        Map<String, Integer> counts = new Playlist().songsPerArtist();
        assertNotNull(counts, "Return an empty map, not null");
        assertTrue(counts.isEmpty());
    }

    @Test
    void countsAThousandSongs() {
        Playlist playlist = new Playlist();
        String[] artists = {"Ana", "Bo", "Cy"};
        for (int i = 0; i < 1000; i++) {
            playlist.add(new Song("Track " + i, artists[i % 3], 60 + i));
        }
        assertEquals(Map.of("Ana", 334, "Bo", 333, "Cy", 333), playlist.songsPerArtist());
    }

    @Test
    void changingTheMapDoesNotChangeThePlaylist() {
        Playlist playlist = playlistOf(RAIN, SUN);
        Map<String, Integer> counts = playlist.songsPerArtist();
        assertNotNull(counts);
        counts.put("Zed", 9);
        assertEquals(Map.of("Ana", 1, "Bo", 1), playlist.songsPerArtist());
        assertEquals(2, playlist.size());
    }

    // ---------- your own loops ----------

    @Test
    void solvedWithYourOwnLoops() throws IOException {
        for (String name : List.of("Playlist", "Song")) {
            Path source = Path.of("src/main/java/sk/upjs/paz1a/tutoring/exercise11/" + name + ".java");
            assertTrue(Files.exists(source),
                    "Cannot find " + source.toAbsolutePath() + " - run the tests from the project folder");

            String code = Files.readString(source)
                    .replaceAll("(?s)/\\*.*?\\*/", "")             // block and Javadoc comments
                    .replaceAll("//[^\\n]*", "")                   // line comments
                    .replaceAll("\"(\\\\.|[^\"\\\\])*\"", "\"\""); // string literals

            Matcher forbidden = Pattern.compile("->|::|\\bstream\\(|removeIf|forEach\\(|\\bmerge\\(").matcher(code);
            if (forbidden.find()) {
                fail(name + ": write the loops yourself, no streams, lambdas, removeIf or merge - found '"
                        + forbidden.group() + "' in the code");
            }
        }
    }
}
