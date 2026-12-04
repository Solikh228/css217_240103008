interface AudioPlayer {
    void play(String fileName);
}

class AdvancedCodecLibrary {
    public void decodeFlac(String path) {
        System.out.println("Playing FLAC file: " + path);
    }

    public void decodeOgg(String path) {
        System.out.println("Playing OGG file: " + path);
    }
}

class MediaFormatAdapter implements AudioPlayer {
    private AdvancedCodecLibrary codecLib = new AdvancedCodecLibrary();

    public void play(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".mp3")) {
            System.out.println("Playing MP3 natively: " + fileName);
        } else if (lower.endsWith(".flac")) {
            codecLib.decodeFlac(fileName);
        } else if (lower.endsWith(".ogg")) {
            codecLib.decodeOgg(fileName);
        } else {
            System.out.println("Unsupported format: " + fileName);
        }
    }
}

public class Task09 {
    public static void main(String[] args) {
        AudioPlayer player = new MediaFormatAdapter();
        player.play("track1.mp3");
        player.play("album.flac");
        player.play("voice.ogg");
    }
}